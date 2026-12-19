from __future__ import annotations

import os
import re
import shutil
import subprocess
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path
from typing import Any

import cv2
import numpy as np

_HOST_PORT_RE = re.compile(
    r"^(localhost|\d{1,3}(?:\.\d{1,3}){3}|[a-zA-Z0-9.-]+\.[a-zA-Z]{2,})(?::(\d{1,5}))?(/.*)?$"
)


def parse_video_source(source: str) -> tuple[int | str, bool]:
    cleaned = source.strip()
    if cleaned.isdigit():
        return int(cleaned), False

    low = cleaned.lower()
    if low.startswith(("http://", "https://", "rtsp://", "rtsps://")):
        return cleaned, False

    # Support bare IP:port or IP:port/video copied straight from DroidCam app
    if not Path(cleaned).exists() and _HOST_PORT_RE.match(cleaned):
        return f"http://{cleaned}", False

    is_file = Path(cleaned).is_file()
    return cleaned, is_file


def expand_http_candidate_urls(url: str) -> list[str]:
    parsed = urllib.parse.urlsplit(url)
    path = parsed.path or ""
    query = f"?{parsed.query}" if parsed.query else ""
    base = f"{parsed.scheme}://{parsed.netloc}"

    candidates: list[str] = []

    def _add(u: str) -> None:
        if u not in candidates:
            candidates.append(u)

    is_droidcam_port = parsed.port == 4747
    if path in ("", "/"):
        if is_droidcam_port:
            _add(f"{base}/video")
            _add(f"{base}/mjpegfeed?640x480")
            _add(f"{base}/mjpegfeed")
            _add(url)
        else:
            _add(url)
            _add(f"{base}/video")
            _add(f"{base}/mjpegfeed")
    else:
        _add(url)
        if is_droidcam_port:
            if path.rstrip("/") == "/video":
                _add(f"{base}/mjpegfeed?640x480")
                _add(f"{base}/mjpegfeed")
            elif path.rstrip("/").startswith("/mjpegfeed"):
                _add(f"{base}/video")
            else:
                _add(f"{base}/video{query}")

    return candidates


class HttpMjpegCapture:
    """
    Lightweight OpenCV-compatible HTTP MJPEG / Snapshot reader.
    Bypasses OpenCV FFMPEG hangs on DroidCam ('/video', '/mjpegfeed') and IP Webcam streams.
    """

    def __init__(self, url: str, timeout_sec: float = 4.5) -> None:
        self.url = url
        self.timeout_sec = timeout_sec
        self._resp: Any = None
        self._opened = False
        self._buffer = bytearray()
        self._first_frame: np.ndarray | None = None
        self._width = 0.0
        self._height = 0.0
        self._is_single_jpeg = False
        self._open_and_verify()

    def _build_request(self) -> urllib.request.Request:
        return urllib.request.Request(
            self.url,
            headers={
                "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) PilgrimCCTV/1.0",
                "Accept": "multipart/x-mixed-replace,image/jpeg,*/*;q=0.8",
                "Connection": "keep-alive",
            },
        )

    def _open_and_verify(self) -> None:
        resp = urllib.request.urlopen(self._build_request(), timeout=self.timeout_sec)
        content_type = str(resp.headers.get("Content-Type", "")).lower()

        if "text/html" in content_type:
            resp.close()
            raise ValueError(f"URL returned HTML web page instead of video stream: {self.url}")

        if "image/jpeg" in content_type and "multipart" not in content_type:
            self._is_single_jpeg = True
            raw = resp.read(2 * 1024 * 1024)
            resp.close()
            arr = np.frombuffer(raw, dtype=np.uint8)
            frame = cv2.imdecode(arr, cv2.IMREAD_COLOR)
            if frame is None or frame.size == 0:
                raise ValueError(f"Could not decode JPEG snapshot from {self.url}")
            self._first_frame = frame
            self._height, self._width = float(frame.shape[0]), float(frame.shape[1])
            self._opened = True
            return

        self._resp = resp
        deadline = time.monotonic() + self.timeout_sec
        frame = self._read_next_mjpeg_frame(deadline=deadline)
        if frame is None or frame.size == 0:
            self.release()
            raise ValueError(f"No valid JPEG frames received from MJPEG stream: {self.url}")
        self._first_frame = frame
        self._height, self._width = float(frame.shape[0]), float(frame.shape[1])
        self._opened = True

    def _read_next_mjpeg_frame(self, deadline: float | None = None) -> np.ndarray | None:
        if self._resp is None:
            return None

        while True:
            soi = self._buffer.find(b"\xff\xd8")
            if soi != -1:
                if soi > 0:
                    del self._buffer[:soi]
                eoi = self._buffer.find(b"\xff\xd9", 2)
                if eoi != -1:
                    jpg_bytes = bytes(self._buffer[: eoi + 2])
                    del self._buffer[: eoi + 2]
                    arr = np.frombuffer(jpg_bytes, dtype=np.uint8)
                    frame = cv2.imdecode(arr, cv2.IMREAD_COLOR)
                    if frame is not None and frame.size > 0:
                        return frame
                    continue

            if deadline is not None and time.monotonic() > deadline:
                return None

            chunk = self._resp.read(16384)
            if not chunk:
                return None
            self._buffer.extend(chunk)
            if len(self._buffer) > 4 * 1024 * 1024:
                del self._buffer[: len(self._buffer) - 512 * 1024]

    def isOpened(self) -> bool:
        return self._opened

    def read(self) -> tuple[bool, np.ndarray | None]:
        if not self._opened:
            return False, None

        if self._first_frame is not None:
            frame = self._first_frame
            self._first_frame = None
            return True, frame

        if self._is_single_jpeg:
            try:
                with urllib.request.urlopen(self._build_request(), timeout=self.timeout_sec) as resp:
                    raw = resp.read(2 * 1024 * 1024)
                arr = np.frombuffer(raw, dtype=np.uint8)
                frame = cv2.imdecode(arr, cv2.IMREAD_COLOR)
                if frame is not None and frame.size > 0:
                    return True, frame
            except Exception:
                pass
            return False, None

        try:
            frame = self._read_next_mjpeg_frame(deadline=time.monotonic() + self.timeout_sec)
            if frame is None or frame.size == 0:
                self._opened = False
                return False, None
            return True, frame
        except Exception:
            self._opened = False
            return False, None

    def set(self, _prop_id: int, _value: float) -> bool:
        return True

    def get(self, prop_id: int) -> float:
        if prop_id == cv2.CAP_PROP_FRAME_WIDTH:
            return self._width
        if prop_id == cv2.CAP_PROP_FRAME_HEIGHT:
            return self._height
        if prop_id == cv2.CAP_PROP_FPS:
            return 25.0
        return 0.0

    def release(self) -> None:
        self._opened = False
        self._first_frame = None
        resp = self._resp
        self._resp = None
        if resp is not None:
            try:
                resp.close()
            except Exception:
                pass


class _WarmupFirstFrameCapture:
    """Delivers the already-verified warmup frame on the first read(), then delegates."""

    def __init__(self, inner: cv2.VideoCapture, first_frame: np.ndarray) -> None:
        self._inner = inner
        self._first_frame: np.ndarray | None = first_frame

    def isOpened(self) -> bool:
        return self._inner.isOpened()

    def read(self) -> tuple[bool, np.ndarray | None]:
        if self._first_frame is not None:
            frame = self._first_frame
            self._first_frame = None
            return True, frame
        return self._inner.read()

    def set(self, prop_id: int, value: float) -> bool:
        return bool(self._inner.set(prop_id, value))

    def get(self, prop_id: int) -> float:
        return float(self._inner.get(prop_id))

    def release(self) -> None:
        self._first_frame = None
        self._inner.release()


def _configure_timeouts(cap: cv2.VideoCapture, timeout_ms: int = 4000) -> None:
    try:
        cap.set(cv2.CAP_PROP_BUFFERSIZE, 1)
    except Exception:
        pass
    for prop_name in ("CAP_PROP_OPEN_TIMEOUT_MSEC", "CAP_PROP_READ_TIMEOUT_MSEC"):
        prop = getattr(cv2, prop_name, None)
        if prop is not None:
            try:
                cap.set(prop, timeout_ms)
            except Exception:
                pass


def _try_open_webcam_index(index: int) -> tuple[Any | None, str | None, str]:
    """
    Opens local webcam OR virtual webcam (such as DroidCam Source 2/3) safely.
    Important: NEVER force MJPG / 360p on Windows virtual cameras, because DroidCam's
    DirectShow filter rejects MJPG and produces blank/failed frames.
    """
    if os.name == "nt":
        backends: list[tuple[str, int | None]] = [
            ("DSHOW", getattr(cv2, "CAP_DSHOW", None)),
            ("MSMF", getattr(cv2, "CAP_MSMF", None)),
            ("AUTO", None),
        ]
    else:
        backends = [("AUTO", None)]

    last_err = f"Camera index {index} could not open or returned no frames."
    for bname, bflag in backends:
        cap = cv2.VideoCapture(index, bflag) if bflag is not None else cv2.VideoCapture(index)
        if not cap.isOpened():
            cap.release()
            continue

        try:
            cap.set(cv2.CAP_PROP_BUFFERSIZE, 1)
        except Exception:
            pass

        got_frame: np.ndarray | None = None
        for _ in range(4):
            ok, frame = cap.read()
            if ok and frame is not None and frame.size > 0:
                got_frame = frame
                break
            time.sleep(0.08)

        if got_frame is not None:
            return _WarmupFirstFrameCapture(cap, got_frame), None, bname

        last_err = f"Camera index {index} opened on {bname} but delivered no frames (check DroidCam PC Client or camera permissions)."
        cap.release()

    return None, last_err, ""


def open_resilient_capture(
    source: str,
    timeout_sec: float = 4.5,
) -> tuple[Any | None, bool, str | None]:
    """
    Unified stream opener for:
      - DroidCam HTTP MJPEG ('http://ip:4747/video', 'http://ip:4747/mjpegfeed', bare 'ip:4747')
      - Local & Virtual Webcams ('0', '1', '2' — DroidCam Client, USB cam, built-in cam)
      - RTSP IP Cameras ('rtsp://...')
      - Local Video Files ('.mp4', '.avi', etc.)
    Returns (capture_obj_or_None, is_file, human_readable_error).
    """
    parsed_src, is_file = parse_video_source(source)

    # 1. Local / Virtual Webcam index
    if isinstance(parsed_src, int):
        cap, err, _ = _try_open_webcam_index(parsed_src)
        return cap, False, err

    assert isinstance(parsed_src, str)
    low = parsed_src.lower()

    # 2. HTTP / HTTPS Streams (DroidCam, IP Webcam, HTTP MJPEG, HTTP MP4)
    if low.startswith(("http://", "https://")):
        os.environ.pop("OPENCV_FFMPEG_CAPTURE_OPTIONS", None)
        last_err = f"Could not connect to HTTP stream: {parsed_src}"
        for candidate_url in expand_http_candidate_urls(parsed_src):
            try:
                mjpeg_cap = HttpMjpegCapture(candidate_url, timeout_sec=timeout_sec)
                if mjpeg_cap.isOpened():
                    return mjpeg_cap, False, None
            except urllib.error.URLError as exc:
                last_err = f"DroidCam / HTTP stream unreachable ({candidate_url}): {exc.reason}"
            except Exception as exc:
                last_err = str(exc)

        # Fallback to OpenCV FFMPEG (for non-MJPEG HTTP video files / HLS)
        timeout_ms = int(timeout_sec * 1000)
        for backend in (getattr(cv2, "CAP_FFMPEG", None), None):
            cap = cv2.VideoCapture(parsed_src, backend) if backend is not None else cv2.VideoCapture(parsed_src)
            _configure_timeouts(cap, timeout_ms=timeout_ms)
            if cap.isOpened():
                ok, frame = cap.read()
                if ok and frame is not None and frame.size > 0:
                    return _WarmupFirstFrameCapture(cap, frame), False, None
            cap.release()

        return None, False, last_err

    # 3. RTSP / RTSPS Streams
    if low.startswith(("rtsp://", "rtsps://")):
        os.environ["OPENCV_FFMPEG_CAPTURE_OPTIONS"] = "rtsp_transport;tcp|timeout;4000000|stimeout;4000000"
        ffmpeg_flag = getattr(cv2, "CAP_FFMPEG", None)
        cap = cv2.VideoCapture(parsed_src, ffmpeg_flag) if ffmpeg_flag is not None else cv2.VideoCapture(parsed_src)
        _configure_timeouts(cap, timeout_ms=int(timeout_sec * 1000))
        if cap.isOpened():
            return cap, False, None
        cap.release()
        return None, False, f"RTSP camera unreachable or auth failed: {parsed_src}"

    # 4. Local Video File
    if not Path(parsed_src).exists():
        return None, False, f"Video file or stream URL not found: {parsed_src}"

    cap = cv2.VideoCapture(parsed_src)
    if cap.isOpened():
        return cap, True, None
    cap.release()
    return None, False, f"Could not decode local video file: {parsed_src}"


def scan_available_sources(max_index: int = 4) -> list[dict[str, Any]]:
    """Probes local webcam indices and DroidCam ADB USB forwarding (127.0.0.1:4747)."""
    found: list[dict[str, Any]] = []

    # 1. Try forwarding Android USB DroidCam via adb if adb is available on host
    adb_bin = shutil.which("adb")
    if adb_bin:
        try:
            subprocess.run(
                [adb_bin, "forward", "tcp:4747", "tcp:4747"],
                capture_output=True,
                timeout=1.5,
                check=False,
            )
        except Exception:
            pass

    # 2. Check USB/ADB DroidCam endpoint (127.0.0.1:4747)
    try:
        usb_cap = HttpMjpegCapture("http://127.0.0.1:4747/video", timeout_sec=1.0)
        if usb_cap.isOpened():
            w = int(usb_cap.get(cv2.CAP_PROP_FRAME_WIDTH))
            h = int(usb_cap.get(cv2.CAP_PROP_FRAME_HEIGHT))
            usb_cap.release()
            found.append(
                {
                    "source": "http://127.0.0.1:4747/video",
                    "label": f"DroidCam USB / Local 4747 ({w}x{h})",
                    "kind": "droidcam_http",
                }
            )
    except Exception:
        pass

    # 3. Probe local webcam & virtual webcam indices (0..max_index)
    for idx in range(max_index + 1):
        cap, _err, backend = _try_open_webcam_index(idx)
        if cap is not None:
            w = int(cap.get(cv2.CAP_PROP_FRAME_WIDTH))
            h = int(cap.get(cv2.CAP_PROP_FRAME_HEIGHT))
            cap.release()
            found.append(
                {
                    "source": str(idx),
                    "label": f"Camera {idx} ({w}x{h} · {backend})",
                    "kind": "webcam",
                }
            )

    return found
