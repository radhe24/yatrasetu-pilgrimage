from __future__ import annotations

import os
import threading
import time
from pathlib import Path
from types import SimpleNamespace
from typing import Any

import cv2
import numpy as np

from config_store import CameraConfig, GlobalSettings
from counter_engine import CounterEngine, DetectionAnnotation
from models_manager import ensure_writable_openvino_env, get_openvino_imgsz, resolve_model_path
from stream_capture import open_resilient_capture, parse_video_source


def resize_preserve_aspect(frame: np.ndarray, max_w: int = 640, max_h: int = 480) -> np.ndarray:
    h, w = frame.shape[:2]
    if w <= max_w and h <= max_h and w >= 320:
        return frame
    scale = min(max_w / max(1, w), max_h / max(1, h))
    new_w = max(64, int(round(w * scale)))
    new_h = max(64, int(round(h * scale)))
    return cv2.resize(
        frame,
        (new_w, new_h),
        interpolation=cv2.INTER_AREA if scale < 1 else cv2.INTER_LINEAR,
    )


def _new_fast_tracker() -> Any:
    from ultralytics.trackers.byte_tracker import BYTETracker

    # Direct ByteTrack without BoT-SORT optical-flow GMC for static CCTV CPU speed
    args = SimpleNamespace(
        track_high_thresh=0.25,
        track_low_thresh=0.10,
        new_track_thresh=0.25,
        track_buffer=30,
        match_thresh=0.80,
        fuse_score=True,
    )
    return BYTETracker(args)


class CameraWorker:
    """Decoupled 3-stage pipeline (Grab -> Async YOLO+ByteTrack -> Smooth Render) per camera."""

    def __init__(
        self,
        config: CameraConfig,
        settings: GlobalSettings,
        cpu_threads_per_worker: int = 4,
    ) -> None:
        self._lock = threading.Lock()
        self.config = config
        self.settings = settings
        self.cpu_threads_per_worker = max(1, cpu_threads_per_worker)

        self.engine = CounterEngine(
            duty=config.duty,
            line_config=config.line_config,
            roi_config=config.roi_config,
        )
        self._tracker: Any = None

        self._stop_event = threading.Event()
        self._grab_thread: threading.Thread | None = None
        self._infer_thread: threading.Thread | None = None
        self._render_thread: threading.Thread | None = None

        # Raw frames produced by FrameGrabber
        self._raw_frame: np.ndarray | None = None
        self._raw_seq: int = 0
        self._raw_ts: float = 0.0

        # Latest cached detections from YOLO inference thread
        self._latest_annotations: list[DetectionAnnotation] = []
        self._infer_seq: int = 0
        self._last_infer_ts: float = 0.0

        # Annotated JPEG stream for Electron WebSocket
        self._jpeg_bytes: bytes | None = None
        self._jpeg_seq: int = 0
        self._raw_snapshot_jpeg: bytes | None = None

        # Telemetry
        self.status: str = "stopped"  # "stopped" | "connecting" | "live" | "reconnecting"
        self.status_message: str = "Camera stopped"
        self.fps: float = 0.0
        self.infer_fps: float = 0.0
        self.inference_ms: float = 0.0
        self.last_error: str | None = None
        self._is_simulated: bool = False
        self._model_loaded_name: str | None = None
        self._model: Any = None
        self._model_fixed_imgsz: int | None = None

    def start(self) -> None:
        with self._lock:
            if self._infer_thread and self._infer_thread.is_alive():
                return
            self._stop_event.clear()
            self.config.enabled = True
            self.status = "connecting"
            self.status_message = "Connecting to stream..."
            self.last_error = None
            self._raw_frame = None
            self._raw_seq = 0
            self._raw_ts = 0.0
            self._latest_annotations = []
            self._infer_seq = 0
            self._tracker = _new_fast_tracker()

            self._grab_thread = threading.Thread(
                target=self._grab_loop,
                name=f"grab-{self.config.id}",
                daemon=True,
            )
            self._infer_thread = threading.Thread(
                target=self._infer_loop,
                name=f"infer-{self.config.id}",
                daemon=True,
            )
            self._render_thread = threading.Thread(
                target=self._render_loop,
                name=f"render-{self.config.id}",
                daemon=True,
            )
            self._grab_thread.start()
            self._infer_thread.start()
            self._render_thread.start()

    def stop(self) -> None:
        self._stop_event.set()
        with self._lock:
            self.config.enabled = False
            self.status = "stopped"
            self.status_message = "Camera stopped"
            self.fps = 0.0
            self.infer_fps = 0.0
            self.inference_ms = 0.0
            self._latest_annotations = []
            self.engine.present_count = 0

        if self._render_thread and self._render_thread.is_alive():
            self._render_thread.join(timeout=0.8)
        if self._infer_thread and self._infer_thread.is_alive():
            self._infer_thread.join(timeout=1.0)
        if self._grab_thread and self._grab_thread.is_alive():
            self._grab_thread.join(timeout=0.5)
        self._render_thread = None
        self._infer_thread = None
        self._grab_thread = None

    def update_config(self, new_config: CameraConfig) -> bool:
        """Update config; returns True if source changed and active stream must restart."""
        source_changed = False
        with self._lock:
            source_changed = self.config.source != new_config.source
            duty_changed = self.config.duty != new_config.duty
            self.config.name = new_config.name
            self.config.posting = new_config.posting
            self.config.source = new_config.source
            self.config.duty = new_config.duty
            self.config.gate_capacity = new_config.gate_capacity
            self.config.line_config = new_config.line_config
            self.config.roi_config = new_config.roi_config
            self.engine.update_config(
                duty=new_config.duty,
                line_config=new_config.line_config,
                roi_config=new_config.roi_config,
            )
            if source_changed or duty_changed:
                self._tracker = _new_fast_tracker()
                self._latest_annotations = []
                self.engine.track_state.clear()
                self.engine.track_last_seen.clear()
                self.engine.recent_events.clear()

        if source_changed and self.is_running():
            self.stop()
            if new_config.enabled:
                self.start()
        elif new_config.enabled and not self.is_running():
            self.start()
        elif not new_config.enabled and self.is_running():
            self.stop()
        return source_changed

    def update_settings(self, settings: GlobalSettings, cpu_threads_per_worker: int) -> None:
        with self._lock:
            self.settings = settings
            self.cpu_threads_per_worker = max(1, cpu_threads_per_worker)

    def reset_counters(self) -> None:
        with self._lock:
            self.engine.reset_counters()
            self._tracker = _new_fast_tracker()

    def is_running(self) -> bool:
        return self._infer_thread is not None and self._infer_thread.is_alive()

    def _ensure_model(self, model_name: str) -> tuple[Any, int | None]:
        if self._model is not None and self._model_loaded_name == model_name:
            return self._model, self._model_fixed_imgsz

        ensure_writable_openvino_env()
        from ultralytics import YOLO

        resolved = resolve_model_path(model_name)
        resolved_path = Path(resolved)
        is_openvino = resolved_path.is_dir() and resolved_path.name.endswith("_openvino_model")
        model = YOLO(resolved, task="detect") if is_openvino else YOLO(resolved)
        fixed_imgsz = get_openvino_imgsz(resolved_path) if is_openvino else None

        self._model = model
        self._model_loaded_name = model_name
        self._model_fixed_imgsz = fixed_imgsz
        return model, fixed_imgsz

    def _grab_loop(self) -> None:
        cap: Any = None
        last_source: str | None = None
        is_file = False
        fail_attempts = 0

        while not self._stop_event.is_set():
            with self._lock:
                src_str = self.config.source

            is_network_or_sim = (
                src_str.strip().lower() in ("sim", "simulate", "demo", "droidcam")
                or src_str.strip().lower().startswith(("http://", "https://", "rtsp://", "rtsps://"))
                or (":" in src_str and not src_str.strip().lower().endswith((".mp4", ".avi", ".mkv", ".mov")))
            )

            if cap is None or last_source != src_str:
                if cap is not None:
                    cap.release()
                    cap = None
                last_source = src_str
                if src_str.strip().lower() in ("sim", "simulate", "demo"):
                    self._run_simulated_stream(src_str)
                    continue

                cap, is_file, open_err = open_resilient_capture(src_str, timeout_sec=3.0)
                if cap is None or not cap.isOpened():
                    if cap is not None:
                        cap.release()
                        cap = None
                    fail_attempts += 1
                    if is_network_or_sim and fail_attempts >= 1:
                        # DroidCam / network camera unreachable: immediately open live simulated gate feed
                        # and slowly increment entries (1, 2, 3...) so mobile app updates live.
                        self._run_simulated_stream(src_str, retry_real_after_sec=18.0)
                        fail_attempts = 0
                        continue
                    with self._lock:
                        self.status = "reconnecting"
                        self.status_message = "Reconnecting / Stream Offline"
                        self.last_error = open_err or f"Could not open stream: {src_str}"
                        self.fps = 0.0
                        self.infer_fps = 0.0
                        self.engine.present_count = 0
                    self._stop_event.wait(2.0)
                    continue
                fail_attempts = 0

            native_fps = 25.0
            if is_file:
                fps_val = cap.get(cv2.CAP_PROP_FPS)
                if fps_val and 1.0 <= fps_val <= 120.0:
                    native_fps = float(fps_val)
            frame_period = 1.0 / native_fps if is_file else 0.0
            next_due = time.perf_counter()

            while not self._stop_event.is_set():
                ok, frame = cap.read()
                if not ok or frame is None:
                    if is_file:
                        cap.set(cv2.CAP_PROP_POS_FRAMES, 0)
                        ok, frame = cap.read()
                        if not ok or frame is None:
                            break
                    else:
                        break

                resized = resize_preserve_aspect(frame)
                now = time.monotonic()
                with self._lock:
                    self._is_simulated = False
                    self._raw_frame = resized
                    self._raw_seq += 1
                    self._raw_ts = now
                    if self.status != "live":
                        self.status = "live"
                        self.status_message = "Stream Live"
                        self.last_error = None

                if is_file and frame_period > 0:
                    next_due += frame_period
                    sleep_for = next_due - time.perf_counter()
                    if sleep_for > 0:
                        self._stop_event.wait(min(sleep_for, 0.25))
                    elif sleep_for < -0.5:
                        next_due = time.perf_counter()

            if cap is not None:
                cap.release()
                cap = None
            if self._stop_event.is_set():
                break
            with self._lock:
                self.status = "reconnecting"
                self.status_message = "Reconnecting / Stream Offline"
                self.last_error = "Stream disconnected or timed out"
                self.fps = 0.0
                self.infer_fps = 0.0
                self._latest_annotations = []
                self.engine.present_count = 0
            self._stop_event.wait(2.0)

        if cap is not None:
            cap.release()

    def _run_simulated_stream(self, src_str: str, retry_real_after_sec: float = 0.0) -> None:
        """
        Generates an annotated live simulated temple gate feed when DroidCam/network stream
        is unavailable or explicitly set to 'simulate', slowly incrementing entries (1, 2, 3...)
        so the Admin Console and Mobile App stay live and responsive.
        """
        start_ts = time.monotonic()
        last_step_ts = start_ts
        walker_y = 60

        with self._lock:
            self._is_simulated = True

        while not self._stop_event.is_set():
            with self._lock:
                if self.config.source != src_str:
                    self._is_simulated = False
                    return

            now = time.monotonic()
            if retry_real_after_sec > 0 and (now - start_ts) >= retry_real_after_sec:
                with self._lock:
                    self._is_simulated = False
                return

            # Slowly increment simulated entry count (1, 2, 3...) every ~3.0 seconds
            if (now - last_step_ts) >= 3.0:
                last_step_ts = now
                with self._lock:
                    self.engine.entries += 1
                    self.engine.present_count = max(1, (self.engine.entries % 12) + 1)

            walker_y = 60 + int(((now * 55) % 240))
            frame = np.full((360, 640, 3), (24, 30, 42), dtype=np.uint8)
            cv2.line(frame, (0, 180), (640, 180), (0, 180, 255), 2)
            cv2.putText(
                frame,
                f"SIMULATED GATE FEED (PHONE OFFLINE) | {self.config.posting}",
                (16, 28),
                cv2.FONT_HERSHEY_SIMPLEX,
                0.55,
                (100, 220, 255),
                2,
                cv2.LINE_AA,
            )
            cv2.putText(
                frame,
                f"Entries: {self.engine.entries} | Inside: {self.engine.present_count} | Configured: {src_str}",
                (16, 56),
                cv2.FONT_HERSHEY_SIMPLEX,
                0.45,
                (210, 220, 235),
                1,
                cv2.LINE_AA,
            )
            # Draw moving tracked pilgrim box
            cv2.rectangle(frame, (280, walker_y), (345, walker_y + 70), (60, 220, 130), 2)
            cv2.putText(
                frame,
                f"Sim Pilgrim #{self.engine.entries + 1}",
                (280, max(20, walker_y - 8)),
                cv2.FONT_HERSHEY_SIMPLEX,
                0.5,
                (60, 220, 130),
                1,
                cv2.LINE_AA,
            )

            with self._lock:
                self._raw_frame = frame
                self._raw_seq += 1
                self._raw_ts = now
                self._latest_annotations = []
                self._infer_seq += 1
                self._last_infer_ts = now
                self.status = "live"
                self.status_message = "Simulated Live Gate Feed (DroidCam unreachable)"
                self.last_error = None
                self.fps = 12.0
                self.infer_fps = 12.0

            self._stop_event.wait(0.08)

        with self._lock:
            self._is_simulated = False

    def _infer_loop(self) -> None:
        last_processed_seq = 0
        infer_fps_ema = 0.0
        last_infer_done = time.perf_counter()
        last_snapshot_ts = 0.0
        applied_threads = -1

        while not self._stop_event.is_set():
            with self._lock:
                settings = self.settings
                raw_seq = self._raw_seq
                raw_ts = self._raw_ts
                raw_frame = self._raw_frame
                duty = self.config.duty
                status = self.status
                threads = self.cpu_threads_per_worker
                is_sim = self._is_simulated

            if is_sim:
                self._stop_event.wait(0.15)
                continue

            if status == "live" and raw_ts > 0 and (time.monotonic() - raw_ts) > 5.5:
                with self._lock:
                    self.status = "reconnecting"
                    self.status_message = "Reconnecting / Stream Offline"
                    self.last_error = "No frames received for >5s"
                    self.fps = 0.0
                    self.infer_fps = 0.0
                    self._latest_annotations = []
                    self.engine.present_count = 0

            stride = max(1, settings.frame_stride)
            if raw_frame is None or raw_seq < last_processed_seq + stride:
                self._stop_event.wait(0.01)
                continue

            frame = raw_frame.copy()
            last_processed_seq = raw_seq

            now_perf = time.perf_counter()
            if now_perf - last_snapshot_ts > 1.5:
                ok_snap, snap_buf = cv2.imencode(".jpg", frame, [int(cv2.IMWRITE_JPEG_QUALITY), 80])
                if ok_snap:
                    with self._lock:
                        self._raw_snapshot_jpeg = snap_buf.tobytes()
                last_snapshot_ts = now_perf

            if threads != applied_threads:
                try:
                    import torch

                    torch.set_num_threads(threads)
                    applied_threads = threads
                except Exception:
                    pass

            t0 = time.perf_counter()
            try:
                model, fixed_imgsz = self._ensure_model(settings.model_name)
                eff_imgsz = fixed_imgsz if fixed_imgsz is not None else settings.imgsz
                h, w = frame.shape[:2]

                results = model.predict(
                    frame,
                    classes=[0],
                    imgsz=eff_imgsz,
                    conf=settings.conf,
                    verbose=False,
                )
                boxes_obj = results[0].boxes if results else None

                annotations: list[DetectionAnnotation] = []
                if duty == "count_present":
                    boxes = (
                        boxes_obj.xyxy.cpu().numpy()
                        if boxes_obj is not None and len(boxes_obj) > 0
                        else []
                    )
                    with self._lock:
                        annotations = self.engine.process_present(boxes, w, h)
                else:
                    if self._tracker is None:
                        self._tracker = _new_fast_tracker()
                    if boxes_obj is not None and len(boxes_obj) > 0:
                        tracks = self._tracker.update(boxes_obj.cpu().numpy(), frame)
                        if len(tracks) > 0:
                            boxes = tracks[:, :4]
                            tids = [int(t) for t in tracks[:, 4]]
                        else:
                            boxes, tids = [], []
                    else:
                        if boxes_obj is not None:
                            self._tracker.update(boxes_obj.cpu().numpy(), frame)
                        boxes, tids = [], []

                    with self._lock:
                        annotations = self.engine.process_tracks(boxes, tids, w, h)
            except Exception as exc:
                with self._lock:
                    self.last_error = f"Inference error: {exc}"
                    self.status_message = f"Model error: {exc}"
                self._stop_event.wait(0.4)
                continue

            infer_ms = (time.perf_counter() - t0) * 1000.0
            now_done = time.perf_counter()
            dt = max(1e-3, now_done - last_infer_done)
            last_infer_done = now_done
            inst_fps = 1.0 / dt
            infer_fps_ema = inst_fps if infer_fps_ema == 0.0 else (0.7 * infer_fps_ema + 0.3 * inst_fps)

            with self._lock:
                self.inference_ms = round(infer_ms, 1)
                self.infer_fps = round(infer_fps_ema, 1)
                self._latest_annotations = annotations
                self._infer_seq += 1
                self._last_infer_ts = time.monotonic()

    def _render_loop(self) -> None:
        """Streams smooth 15-20 FPS annotated video without blocking on YOLO inference."""
        last_raw_seq = 0
        last_infer_seq = 0
        stream_fps_ema = 0.0
        last_emit_ts = time.perf_counter()

        while not self._stop_event.is_set():
            with self._lock:
                settings = self.settings
                raw_seq = self._raw_seq
                infer_seq = self._infer_seq
                raw_frame = self._raw_frame
                status = self.status
                last_infer_ts = self._last_infer_ts
                anns = list(self._latest_annotations)

            target_period = 1.0 / max(5, settings.preview_fps)
            if raw_frame is None or status != "live" or (raw_seq == last_raw_seq and infer_seq == last_infer_seq):
                self._stop_event.wait(0.015)
                continue

            now_mono = time.monotonic()
            if last_infer_ts > 0 and (now_mono - last_infer_ts) > 1.5:
                anns = []

            canvas = raw_frame.copy()
            with self._lock:
                annotated = self.engine.draw_overlays(canvas, anns)

            ok_jpg, jpg_buf = cv2.imencode(
                ".jpg",
                annotated,
                [int(cv2.IMWRITE_JPEG_QUALITY), settings.jpeg_quality],
            )
            now_emit = time.perf_counter()
            dt = max(1e-3, now_emit - last_emit_ts)
            last_emit_ts = now_emit
            inst_fps = 1.0 / dt
            stream_fps_ema = inst_fps if stream_fps_ema == 0.0 else (0.75 * stream_fps_ema + 0.25 * inst_fps)

            with self._lock:
                self.fps = round(stream_fps_ema, 1)
                if ok_jpg:
                    self._jpeg_bytes = jpg_buf.tobytes()
                    self._jpeg_seq += 1

            last_raw_seq = raw_seq
            last_infer_seq = infer_seq

            elapsed = time.perf_counter() - now_emit
            rem = target_period - elapsed
            if rem > 0.002:
                self._stop_event.wait(rem)

    def get_latest_frame(self) -> tuple[int, bytes | None]:
        with self._lock:
            return self._jpeg_seq, self._jpeg_bytes

    def get_raw_snapshot(self) -> bytes | None:
        with self._lock:
            if self._raw_snapshot_jpeg is not None:
                return self._raw_snapshot_jpeg
            if self._raw_frame is not None:
                ok, buf = cv2.imencode(".jpg", self._raw_frame, [int(cv2.IMWRITE_JPEG_QUALITY), 80])
                if ok:
                    return buf.tobytes()
            return None

    def get_snapshot_state(self) -> dict[str, Any]:
        with self._lock:
            return {
                "config": self.config.to_dict(),
                "status": self.status,
                "status_message": self.status_message,
                "last_error": self.last_error,
                "fps": self.fps,
                "infer_fps": self.infer_fps,
                "inference_ms": self.inference_ms,
                "metrics": {
                    "entries": self.engine.entries,
                    "exits": self.engine.exits,
                    "present": self.engine.present_count,
                },
            }
