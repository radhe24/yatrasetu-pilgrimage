from __future__ import annotations

import argparse
import asyncio
import json
import os
import struct
import threading
import time
import uuid
from contextlib import asynccontextmanager
from pathlib import Path
from typing import Any

import cv2
import uvicorn
from fastapi import FastAPI, HTTPException, Response, WebSocket, WebSocketDisconnect
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

from camera_worker import CameraWorker, parse_video_source, resize_preserve_aspect
from config_store import CameraConfig, ConfigStore, GlobalSettings
from firebase_admin_bridge import FirebaseAdminBridge
from models_manager import (
    ensure_writable_openvino_env,
    export_openvino_model,
    is_openvino_available,
    list_available_models,
)

ROOT_DIR = Path(__file__).resolve().parent.parent
ensure_writable_openvino_env()


class LineConfigPayload(BaseModel):
    orientation: str = "horizontal"
    line_outer: float = 0.38
    line_inner: float = 0.62
    direction: str = "forward"


class RoiConfigPayload(BaseModel):
    enabled: bool = False
    x1: float = 0.1
    y1: float = 0.1
    x2: float = 0.9
    y2: float = 0.9


class CameraCreatePayload(BaseModel):
    id: str | None = None
    name: str
    source: str
    posting: str = "Entry Cam"
    duty: str = "bidirectional"
    enabled: bool = True
    gate_capacity: int = 50
    line_config: LineConfigPayload = Field(default_factory=LineConfigPayload)
    roi_config: RoiConfigPayload = Field(default_factory=RoiConfigPayload)


class CameraUpdatePayload(BaseModel):
    name: str | None = None
    source: str | None = None
    posting: str | None = None
    duty: str | None = None
    enabled: bool | None = None
    gate_capacity: int | None = None
    line_config: LineConfigPayload | None = None
    roi_config: RoiConfigPayload | None = None


class TempleCameraSyncItem(BaseModel):
    id: str
    name: str
    source: str
    posting: str = "Entry Cam"
    duty: str = "bidirectional"
    enabled: bool = False
    gate_capacity: int = 50
    line_config: LineConfigPayload = Field(default_factory=LineConfigPayload)
    roi_config: RoiConfigPayload = Field(default_factory=RoiConfigPayload)


class TempleSyncPayload(BaseModel):
    temple_id: str
    temple_name: str = ""
    max_capacity: int | None = None
    cameras: list[TempleCameraSyncItem] = Field(default_factory=list)


class TempleResetPayload(BaseModel):
    temple_id: str | None = None


class SettingsUpdatePayload(BaseModel):
    model_name: str | None = None
    imgsz: int | None = None
    conf: float | None = None
    frame_stride: int | None = None
    jpeg_quality: int | None = None
    preview_fps: int | None = None
    max_capacity: int | None = None
    warning_pct: int | None = None
    critical_pct: int | None = None
    occupancy_mode: str | None = None


class ProfileSavePayload(BaseModel):
    name: str
    description: str = ""


class ProfileLoadPayload(BaseModel):
    filename: str
    auto_start: bool = False


class ProfileImportPayload(BaseModel):
    profile_data: dict[str, Any]
    auto_start: bool = False


class ProbeSnapshotPayload(BaseModel):
    source: str


class ExportOpenVinoPayload(BaseModel):
    pt_model: str = "yolo26n.pt"
    imgsz: int = 480


class FsLoginPayload(BaseModel):
    temple_id: str
    username: str
    password: str


class FsRegisterTemplePayload(BaseModel):
    id: str | None = None
    name: str
    code: str = ""
    location: str = ""
    max_capacity: int = 500
    username: str
    password: str


class FsUpdateCredentialsPayload(BaseModel):
    temple_id: str
    current_password: str
    new_username: str
    new_password: str


class FsCapacityPayload(BaseModel):
    max_capacity: int


class FsCameraSavePayload(BaseModel):
    camera_id: str | None = None
    data: dict[str, Any]


class FsCameraTogglePayload(BaseModel):
    enabled: bool


class FsSlotSavePayload(BaseModel):
    slot_id: str | None = None
    data: dict[str, Any]


class FsSeedSlotsPayload(BaseModel):
    temple_capacity: int = 500


class FsIssueTicketPayload(BaseModel):
    pilgrim_name: str
    phone: str = ""
    party_size: int = 1
    slot_id: str
    slot_label: str = ""


class FsTransitionTicketPayload(BaseModel):
    slot_id: str
    party_size: int = 1
    next_status: str


class FsAlertDispatchPayload(BaseModel):
    data: dict[str, Any]


class FsAlertStatusPayload(BaseModel):
    next_status: str
    resolution_note: str = ""


class FsLiveStatusPayload(BaseModel):
    payload: dict[str, Any]


class CrowdBackendManager:
    """Orchestrates strictly temple-scoped camera workers, settings, and telemetry."""

    def __init__(self) -> None:
        self._lock = threading.RLock()
        self.store = ConfigStore()
        settings, _legacy_cameras = self.store.load_runtime_state()
        self.settings: GlobalSettings = settings

        available = {m["name"] for m in list_available_models()}
        if (
            self.settings.model_name == "yolo26n.pt"
            and "yolo26n_openvino_model" in available
            and not self.store.state_file.exists()
        ):
            self.settings.model_name = "yolo26n_openvino_model"

        self.active_temple_id: str = "default"
        self.active_temple_name: str = "Default Temple"
        self.workers: dict[str, CameraWorker] = {}
        self.camera_order: list[str] = []
        # Isolated per-temple counter snapshots across switches during a session
        self.temple_saved_counters: dict[str, dict[str, dict[str, int]]] = {}

    def _threads_per_worker(self, count: int) -> int:
        cpus = os.cpu_count() or 4
        return max(2, cpus // max(1, count))

    def _rebalance_threads(self) -> None:
        active = sum(1 for w in self.workers.values() if w.is_running())
        per_worker = self._threads_per_worker(max(1, active))
        for w in self.workers.values():
            w.update_settings(self.settings, per_worker)

    def _persist_settings(self) -> None:
        self.store.save_runtime_state(self.settings, [])

    def _snapshot_current_temple_counters(self) -> None:
        saved: dict[str, dict[str, int]] = {}
        for cid, w in self.workers.items():
            saved[cid] = {
                "entries": w.engine.entries,
                "exits": w.engine.exits,
            }
        self.temple_saved_counters[self.active_temple_id] = saved

    def shutdown(self) -> None:
        with self._lock:
            workers = list(self.workers.values())
        for w in workers:
            w.stop()

    def sync_temple(self, payload: TempleSyncPayload) -> dict[str, Any]:
        """Strictly switch or reconcile cameras for a single templeId."""
        workers_to_stop: list[CameraWorker] = []
        with self._lock:
            switching_temple = payload.temple_id != self.active_temple_id
            if switching_temple:
                self._snapshot_current_temple_counters()
                workers_to_stop = list(self.workers.values())
                self.workers.clear()
                self.camera_order.clear()
                self.active_temple_id = payload.temple_id

            if payload.temple_name:
                self.active_temple_name = payload.temple_name
            if payload.max_capacity is not None and payload.max_capacity > 0:
                self.settings.max_capacity = int(payload.max_capacity)

        # Stop outgoing workers outside lock so switches never deadlock
        for w in workers_to_stop:
            w.stop()

        removed_workers: list[CameraWorker] = []
        with self._lock:
            incoming_ids = [c.id for c in payload.cameras]
            incoming_set = set(incoming_ids)

            for existing_id in list(self.workers.keys()):
                if existing_id not in incoming_set:
                    removed_workers.append(self.workers.pop(existing_id))

            saved_for_temple = self.temple_saved_counters.get(self.active_temple_id, {})
            new_order: list[str] = []

            for item in payload.cameras:
                cfg = CameraConfig.from_dict(item.model_dump())
                new_order.append(cfg.id)
                if cfg.id in self.workers:
                    self.workers[cfg.id].update_config(cfg)
                else:
                    w = CameraWorker(
                        config=cfg,
                        settings=self.settings,
                        cpu_threads_per_worker=self._threads_per_worker(max(1, len(payload.cameras))),
                    )
                    if cfg.id in saved_for_temple:
                        w.engine.entries = int(saved_for_temple[cfg.id].get("entries", 0))
                        w.engine.exits = int(saved_for_temple[cfg.id].get("exits", 0))
                    self.workers[cfg.id] = w
                    if cfg.enabled:
                        w.start()

            self.camera_order = new_order
            self._rebalance_threads()
            self._persist_settings()

        for w in removed_workers:
            w.stop()

        return {
            "temple_id": self.active_temple_id,
            "temple_name": self.active_temple_name,
            "cameras": self.list_cameras(),
            "summary": self.get_summary(),
        }

    def logout_temple(self) -> dict[str, str]:
        """Stop all active streams and clear current temple scope on operator sign-out."""
        workers_to_stop: list[CameraWorker] = []
        with self._lock:
            if self.active_temple_id and self.active_temple_id != "__signed_out__":
                self._snapshot_current_temple_counters()
            workers_to_stop = list(self.workers.values())
            self.workers.clear()
            self.camera_order.clear()
            self.active_temple_id = "__signed_out__"
            self.active_temple_name = ""
        for w in workers_to_stop:
            w.stop()
        return {"status": "signed_out"}

    def list_cameras(self) -> list[dict[str, Any]]:
        with self._lock:
            return [self.workers[cid].get_snapshot_state() for cid in self.camera_order if cid in self.workers]

    def get_summary(self) -> dict[str, Any]:
        with self._lock:
            total_entries = 0
            total_exits = 0
            live_present = 0
            has_present_cams = False
            has_line_cams = False
            active_count = 0
            reconnecting_count = 0

            # Per-gate/posting aggregation
            gates: dict[str, dict[str, Any]] = {}

            for cid in self.camera_order:
                w = self.workers.get(cid)
                if not w:
                    continue
                snap = w.get_snapshot_state()
                cfg = snap["config"]
                metrics = snap["metrics"]
                status = snap["status"]
                posting = cfg["posting"] or "General"
                duty = cfg["duty"]
                gate_cap = int(cfg.get("gate_capacity", 50))

                if status in ("live", "connecting", "reconnecting"):
                    active_count += 1
                if status == "reconnecting":
                    reconnecting_count += 1

                if duty == "count_present":
                    has_present_cams = True
                    live_present += int(metrics["present"])
                else:
                    has_line_cams = True
                    total_entries += int(metrics["entries"])
                    total_exits += int(metrics["exits"])

                g = gates.setdefault(
                    posting,
                    {
                        "posting": posting,
                        "camera_count": 0,
                        "active_count": 0,
                        "entries": 0,
                        "exits": 0,
                        "present": 0,
                        "has_present": False,
                        "has_bidirectional": False,
                        "has_entry": False,
                        "gate_capacity": 0,
                    },
                )
                g["camera_count"] += 1
                if status in ("live", "connecting", "reconnecting"):
                    g["active_count"] += 1
                g["gate_capacity"] += gate_cap
                if duty == "count_present":
                    g["has_present"] = True
                    g["present"] += int(metrics["present"])
                else:
                    g["entries"] += int(metrics["entries"])
                    g["exits"] += int(metrics["exits"])
                    if duty == "bidirectional":
                        g["has_bidirectional"] = True
                    elif duty == "count_entry":
                        g["has_entry"] = True

            gate_stats: list[dict[str, Any]] = []
            for g in gates.values():
                if g["has_present"]:
                    load = g["present"]
                elif g["has_bidirectional"]:
                    load = max(0, g["entries"] - g["exits"])
                elif g["has_entry"]:
                    load = g["entries"]
                else:
                    load = g["exits"]
                cap = max(1, g["gate_capacity"])
                g_pct = round((load / cap) * 100.0, 1)
                if g_pct >= self.settings.critical_pct:
                    g_alert = "critical"
                elif g_pct >= self.settings.warning_pct:
                    g_alert = "warning"
                else:
                    g_alert = "normal"
                gate_stats.append(
                    {
                        "posting": g["posting"],
                        "camera_count": g["camera_count"],
                        "active_count": g["active_count"],
                        "entries": g["entries"],
                        "exits": g["exits"],
                        "present": g["present"],
                        "gate_load": load,
                        "gate_capacity": cap,
                        "pct": g_pct,
                        "alert_level": g_alert,
                    }
                )

            calculated_inside = max(0, total_entries - total_exits)
            mode = self.settings.occupancy_mode
            if mode == "calculated":
                effective = calculated_inside
            elif mode == "present":
                effective = live_present
            else:
                if has_present_cams and has_line_cams:
                    effective = max(calculated_inside, live_present)
                elif has_present_cams:
                    effective = live_present
                else:
                    effective = calculated_inside

            max_cap = max(1, self.settings.max_capacity)
            pct = round((effective / max_cap) * 100.0, 1)
            if pct >= self.settings.critical_pct:
                alert_level = "critical"
                alert_label = "Critical"
            elif pct >= self.settings.warning_pct:
                alert_level = "warning"
                alert_label = "Warning"
            else:
                alert_level = "normal"
                alert_label = "Normal"

            return {
                "temple_id": self.active_temple_id,
                "temple_name": self.active_temple_name,
                "total_entries": total_entries,
                "total_exits": total_exits,
                "calculated_inside": calculated_inside,
                "live_present_count": live_present,
                "has_present_cameras": has_present_cams,
                "has_line_cameras": has_line_cams,
                "effective_occupancy": effective,
                "max_capacity": max_cap,
                "occupancy_pct": pct,
                "alert_level": alert_level,
                "alert_label": alert_label,
                "active_cameras": active_count,
                "total_cameras": len(self.camera_order),
                "reconnecting_cameras": reconnecting_count,
                "gate_stats": gate_stats,
                "timestamp": time.time(),
            }

    def add_camera(self, payload: CameraCreatePayload) -> dict[str, Any]:
        with self._lock:
            cam_id = payload.id or f"cam_{uuid.uuid4().hex[:8]}"
            if cam_id in self.workers:
                cam_id = f"cam_{uuid.uuid4().hex[:8]}"
            cfg = CameraConfig.from_dict(
                {
                    "id": cam_id,
                    "name": payload.name,
                    "source": payload.source,
                    "posting": payload.posting,
                    "duty": payload.duty,
                    "enabled": payload.enabled,
                    "gate_capacity": payload.gate_capacity,
                    "line_config": payload.line_config.model_dump(),
                    "roi_config": payload.roi_config.model_dump(),
                }
            )
            worker = CameraWorker(
                config=cfg,
                settings=self.settings,
                cpu_threads_per_worker=self._threads_per_worker(len(self.workers) + 1),
            )
            self.workers[cam_id] = worker
            self.camera_order.append(cam_id)
            if cfg.enabled:
                worker.start()
            self._rebalance_threads()
            return worker.get_snapshot_state()

    def update_camera(self, cam_id: str, payload: CameraUpdatePayload) -> dict[str, Any]:
        with self._lock:
            worker = self.workers.get(cam_id)
            if not worker:
                raise HTTPException(status_code=404, detail=f"Camera not found: {cam_id}")
            current = worker.config.to_dict()
            patch = payload.model_dump(exclude_none=True)
            if "line_config" in patch:
                current["line_config"] = {**current["line_config"], **patch["line_config"]}
                del patch["line_config"]
            if "roi_config" in patch:
                current["roi_config"] = {**current["roi_config"], **patch["roi_config"]}
                del patch["roi_config"]
            merged = {**current, **patch, "id": cam_id}
            new_cfg = CameraConfig.from_dict(merged)
            worker.update_config(new_cfg)
            self._rebalance_threads()
            return worker.get_snapshot_state()

    def delete_camera(self, cam_id: str) -> None:
        with self._lock:
            worker = self.workers.pop(cam_id, None)
            if not worker:
                raise HTTPException(status_code=404, detail=f"Camera not found: {cam_id}")
            self.camera_order = [cid for cid in self.camera_order if cid != cam_id]
        worker.stop()
        with self._lock:
            self._rebalance_threads()

    def start_camera(self, cam_id: str) -> dict[str, Any]:
        with self._lock:
            worker = self.workers.get(cam_id)
            if not worker:
                raise HTTPException(status_code=404, detail=f"Camera not found: {cam_id}")
            worker.start()
            self._rebalance_threads()
            return worker.get_snapshot_state()

    def stop_camera(self, cam_id: str) -> dict[str, Any]:
        with self._lock:
            worker = self.workers.get(cam_id)
            if not worker:
                raise HTTPException(status_code=404, detail=f"Camera not found: {cam_id}")
        worker.stop()
        with self._lock:
            self._rebalance_threads()
            return worker.get_snapshot_state()

    def reset_counters(self, temple_id: str | None = None) -> dict[str, Any]:
        with self._lock:
            target = temple_id or self.active_temple_id
            self.temple_saved_counters.pop(target, None)
            if target == self.active_temple_id:
                for w in self.workers.values():
                    w.reset_counters()
            return self.get_summary()

    def update_settings(self, payload: SettingsUpdatePayload) -> dict[str, Any]:
        with self._lock:
            current = self.settings.to_dict()
            merged = {**current, **payload.model_dump(exclude_none=True)}
            self.settings = GlobalSettings.from_dict(merged)
            self._rebalance_threads()
            self._persist_settings()
            return self.settings.to_dict()

    def _replace_cameras_from_config(
        self,
        new_settings: GlobalSettings,
        new_configs: list[CameraConfig],
        auto_start: bool = False,
    ) -> None:
        with self._lock:
            old_workers = list(self.workers.values())
            self.workers.clear()
            self.camera_order.clear()

        for w in old_workers:
            w.stop()

        with self._lock:
            self.settings = new_settings
            for cfg in new_configs:
                if auto_start:
                    cfg.enabled = True
                worker = CameraWorker(
                    config=cfg,
                    settings=self.settings,
                    cpu_threads_per_worker=self._threads_per_worker(len(new_configs)),
                )
                self.workers[cfg.id] = worker
                self.camera_order.append(cfg.id)
                if cfg.enabled:
                    worker.start()
            self._rebalance_threads()
            self._persist_settings()

    def save_profile(self, name: str, description: str) -> dict[str, Any]:
        with self._lock:
            configs = [self.workers[cid].config for cid in self.camera_order if cid in self.workers]
            return self.store.save_profile(name, description, self.settings, configs)

    def load_profile(self, filename: str, auto_start: bool = False) -> dict[str, Any]:
        new_settings, new_configs, profile_name = self.store.load_profile(filename)
        self._replace_cameras_from_config(new_settings, new_configs, auto_start=auto_start)
        return {
            "loaded_profile": profile_name,
            "settings": self.settings.to_dict(),
            "cameras": self.list_cameras(),
            "summary": self.get_summary(),
        }

    def export_profile_dict(self, profile_name: str = "Temple Setup") -> dict[str, Any]:
        with self._lock:
            configs = [self.workers[cid].config.to_dict() for cid in self.camera_order if cid in self.workers]
            return {
                "profile_name": profile_name,
                "description": "Exported Temple Crowd Management camera & capacity profile",
                "settings": self.settings.to_dict(),
                "cameras": configs,
            }

    def import_profile_dict(self, raw: dict[str, Any], auto_start: bool = False) -> dict[str, Any]:
        new_settings = GlobalSettings.from_dict(raw.get("settings"))
        new_configs = [CameraConfig.from_dict(c) for c in raw.get("cameras", [])]
        self._replace_cameras_from_config(new_settings, new_configs, auto_start=auto_start)
        return {
            "loaded_profile": raw.get("profile_name", "Imported Profile"),
            "settings": self.settings.to_dict(),
            "cameras": self.list_cameras(),
            "summary": self.get_summary(),
        }

    def get_camera_snapshot(self, cam_id: str) -> bytes | None:
        with self._lock:
            worker = self.workers.get(cam_id)
            if not worker:
                raise HTTPException(status_code=404, detail=f"Camera not found: {cam_id}")
            snap = worker.get_raw_snapshot()
            src = worker.config.source
        if snap is not None:
            return snap
        return probe_source_snapshot(src)


def probe_source_snapshot(source: str) -> bytes | None:
    parsed, is_file = parse_video_source(source)
    if (
        isinstance(parsed, str)
        and not parsed.lower().startswith(("http://", "https://", "rtsp://", "rtsps://"))
        and not Path(parsed).exists()
    ):
        return None
    cap = cv2.VideoCapture(parsed, cv2.CAP_DSHOW) if (isinstance(parsed, int) and os.name == "nt") else cv2.VideoCapture(parsed)
    if not is_file:
        for prop_name in ("CAP_PROP_OPEN_TIMEOUT_MSEC", "CAP_PROP_READ_TIMEOUT_MSEC"):
            prop = getattr(cv2, prop_name, None)
            if prop is not None:
                try:
                    cap.set(prop, 3000)
                except Exception:
                    pass
    try:
        if not cap.isOpened():
            return None
        ok, frame = cap.read()
        if not ok or frame is None:
            return None
        resized = resize_preserve_aspect(frame)
        ok_jpg, buf = cv2.imencode(".jpg", resized, [int(cv2.IMWRITE_JPEG_QUALITY), 80])
        return buf.tobytes() if ok_jpg else None
    finally:
        cap.release()


manager: CrowdBackendManager | None = None
fs_bridge = FirebaseAdminBridge()


@asynccontextmanager
async def lifespan(_app: FastAPI):
    global manager
    manager = CrowdBackendManager()
    # Warm Firebase Admin connection silently in background if serviceAccountKey.json exists
    asyncio.create_task(asyncio.to_thread(lambda: fs_bridge.available))
    try:
        yield
    finally:
        if manager is not None:
            manager.shutdown()


app = FastAPI(title="Multi-Temple Crowd Management CV Worker", lifespan=lifespan)
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)


def _mgr() -> CrowdBackendManager:
    assert manager is not None
    return manager


@app.get("/api/health")
def health() -> dict[str, Any]:
    m = _mgr()
    summary = m.get_summary()
    return {
        "status": "ok",
        "temple_id": m.active_temple_id,
        "openvino_available": is_openvino_available(),
        "firebase_admin_ready": fs_bridge.available,
        "cpu_count": os.cpu_count() or 4,
        "active_cameras": summary["active_cameras"],
        "total_cameras": summary["total_cameras"],
    }


def _fs_call(fn, *args, **kwargs):
    try:
        return fn(*args, **kwargs)
    except ValueError as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc
    except Exception as exc:
        raise HTTPException(status_code=500, detail=str(exc)) from exc


@app.post("/api/fs/auth/login")
def fs_auth_login(payload: FsLoginPayload) -> dict[str, Any]:
    return _fs_call(
        fs_bridge.authenticate_temple,
        payload.temple_id,
        payload.username,
        payload.password,
    )


@app.post("/api/fs/auth/register-temple")
def fs_auth_register(payload: FsRegisterTemplePayload) -> dict[str, Any]:
    return _fs_call(
        fs_bridge.register_temple,
        name=payload.name,
        code=payload.code,
        location=payload.location,
        max_capacity=payload.max_capacity,
        username=payload.username,
        password=payload.password,
        explicit_id=payload.id,
    )


@app.post("/api/fs/auth/update-credentials")
def fs_auth_update(payload: FsUpdateCredentialsPayload) -> dict[str, Any]:
    username = _fs_call(
        fs_bridge.update_credentials,
        payload.temple_id,
        payload.current_password,
        payload.new_username,
        payload.new_password,
    )
    return {"username": username}


@app.post("/api/fs/temples/{temple_id}/capacity")
def fs_update_capacity(temple_id: str, payload: FsCapacityPayload) -> dict[str, Any]:
    _fs_call(fs_bridge.update_capacity, temple_id, payload.max_capacity)
    return {"ok": True}


@app.post("/api/fs/temples/{temple_id}/cameras")
def fs_save_camera(temple_id: str, payload: FsCameraSavePayload) -> dict[str, str]:
    cam_id = _fs_call(fs_bridge.save_camera, temple_id, payload.camera_id, payload.data)
    return {"cameraId": cam_id}


@app.patch("/api/fs/temples/{temple_id}/cameras/{camera_id}/toggle")
def fs_toggle_camera(temple_id: str, camera_id: str, payload: FsCameraTogglePayload) -> dict[str, Any]:
    _fs_call(fs_bridge.toggle_camera, temple_id, camera_id, payload.enabled)
    return {"ok": True}


@app.delete("/api/fs/temples/{temple_id}/cameras/{camera_id}")
def fs_delete_camera(temple_id: str, camera_id: str) -> dict[str, Any]:
    _fs_call(fs_bridge.delete_camera, temple_id, camera_id)
    return {"ok": True}


@app.post("/api/fs/temples/{temple_id}/slots")
def fs_save_slot(temple_id: str, payload: FsSlotSavePayload) -> dict[str, str]:
    slot_id = _fs_call(fs_bridge.save_slot, temple_id, payload.slot_id, payload.data)
    return {"slotId": slot_id}


@app.post("/api/fs/temples/{temple_id}/slots/seed")
def fs_seed_slots(temple_id: str, payload: FsSeedSlotsPayload) -> dict[str, Any]:
    _fs_call(fs_bridge.seed_slots, temple_id, payload.temple_capacity)
    return {"ok": True}


@app.post("/api/fs/temples/{temple_id}/tickets")
def fs_issue_ticket(temple_id: str, payload: FsIssueTicketPayload) -> dict[str, str]:
    return _fs_call(
        fs_bridge.issue_ticket,
        temple_id,
        payload.pilgrim_name,
        payload.phone,
        payload.party_size,
        payload.slot_id,
        payload.slot_label,
    )


@app.patch("/api/fs/temples/{temple_id}/tickets/{ticket_id}")
def fs_transition_ticket(
    temple_id: str, ticket_id: str, payload: FsTransitionTicketPayload
) -> dict[str, Any]:
    _fs_call(
        fs_bridge.transition_ticket,
        temple_id,
        ticket_id,
        payload.slot_id,
        payload.party_size,
        payload.next_status,
    )
    return {"ok": True}


@app.post("/api/fs/temples/{temple_id}/alerts")
def fs_dispatch_alert(temple_id: str, payload: FsAlertDispatchPayload) -> dict[str, str]:
    alert_id = _fs_call(fs_bridge.dispatch_alert, temple_id, payload.data)
    return {"alertId": alert_id}


@app.patch("/api/fs/temples/{temple_id}/alerts/{alert_id}")
def fs_update_alert(
    temple_id: str, alert_id: str, payload: FsAlertStatusPayload
) -> dict[str, Any]:
    _fs_call(
        fs_bridge.update_alert_status,
        temple_id,
        alert_id,
        payload.next_status,
        payload.resolution_note,
    )
    return {"ok": True}


@app.post("/api/fs/temples/{temple_id}/live-status")
def fs_sync_live_status(temple_id: str, payload: FsLiveStatusPayload) -> dict[str, Any]:
    _fs_call(fs_bridge.sync_live_status, temple_id, payload.payload)
    return {"ok": True}


@app.get("/api/state")
def get_state() -> dict[str, Any]:
    m = _mgr()
    return {
        "temple_id": m.active_temple_id,
        "temple_name": m.active_temple_name,
        "settings": m.settings.to_dict(),
        "summary": m.get_summary(),
        "cameras": m.list_cameras(),
        "models": list_available_models(),
        "openvino_available": is_openvino_available(),
        "profiles": m.store.list_profiles(),
    }


@app.post("/api/temple/sync")
def sync_temple(payload: TempleSyncPayload) -> dict[str, Any]:
    return _mgr().sync_temple(payload)


@app.post("/api/temple/logout")
def logout_temple() -> dict[str, str]:
    return _mgr().logout_temple()


@app.get("/api/cameras")
def list_cameras() -> list[dict[str, Any]]:
    return _mgr().list_cameras()


@app.post("/api/cameras")
def add_camera(payload: CameraCreatePayload) -> dict[str, Any]:
    return _mgr().add_camera(payload)


@app.patch("/api/cameras/{cam_id}")
def update_camera(cam_id: str, payload: CameraUpdatePayload) -> dict[str, Any]:
    return _mgr().update_camera(cam_id, payload)


@app.delete("/api/cameras/{cam_id}")
def delete_camera(cam_id: str) -> dict[str, str]:
    _mgr().delete_camera(cam_id)
    return {"deleted": cam_id}


@app.post("/api/cameras/{cam_id}/start")
def start_camera(cam_id: str) -> dict[str, Any]:
    return _mgr().start_camera(cam_id)


@app.post("/api/cameras/{cam_id}/stop")
def stop_camera(cam_id: str) -> dict[str, Any]:
    return _mgr().stop_camera(cam_id)


@app.get("/api/cameras/{cam_id}/snapshot")
def camera_snapshot(cam_id: str) -> Response:
    data = _mgr().get_camera_snapshot(cam_id)
    if data is None:
        raise HTTPException(status_code=404, detail="No frame available from camera")
    return Response(content=data, media_type="image/jpeg")


@app.post("/api/cameras/probe-snapshot")
def probe_snapshot(payload: ProbeSnapshotPayload) -> Response:
    data = probe_source_snapshot(payload.source)
    if data is None:
        raise HTTPException(status_code=404, detail="Could not capture snapshot from source")
    return Response(content=data, media_type="image/jpeg")


@app.post("/api/counters/reset")
def reset_counters(payload: TempleResetPayload | None = None) -> dict[str, Any]:
    tid = payload.temple_id if payload else None
    return _mgr().reset_counters(tid)


@app.get("/api/settings")
def get_settings() -> dict[str, Any]:
    return _mgr().settings.to_dict()


@app.patch("/api/settings")
def update_settings(payload: SettingsUpdatePayload) -> dict[str, Any]:
    return _mgr().update_settings(payload)


@app.get("/api/models")
def get_models() -> dict[str, Any]:
    return {
        "models": list_available_models(),
        "openvino_available": is_openvino_available(),
    }


@app.post("/api/models/export-openvino")
async def export_openvino(payload: ExportOpenVinoPayload) -> dict[str, Any]:
    try:
        exported = await asyncio.to_thread(
            export_openvino_model,
            payload.pt_model,
            payload.imgsz,
        )
        return {
            "exported": exported,
            "models": list_available_models(),
        }
    except Exception as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc


@app.get("/api/profiles")
def list_profiles() -> list[dict[str, Any]]:
    return _mgr().store.list_profiles()


@app.post("/api/profiles")
def save_profile(payload: ProfileSavePayload) -> dict[str, Any]:
    return _mgr().save_profile(payload.name, payload.description)


@app.post("/api/profiles/load")
def load_profile(payload: ProfileLoadPayload) -> dict[str, Any]:
    try:
        return _mgr().load_profile(payload.filename, auto_start=payload.auto_start)
    except FileNotFoundError as exc:
        raise HTTPException(status_code=404, detail=str(exc)) from exc


@app.post("/api/profiles/import")
def import_profile(payload: ProfileImportPayload) -> dict[str, Any]:
    return _mgr().import_profile_dict(payload.profile_data, auto_start=payload.auto_start)


@app.get("/api/profiles/export")
def export_profile(name: str = "Temple Setup") -> dict[str, Any]:
    return _mgr().export_profile_dict(name)


@app.delete("/api/profiles/{filename}")
def delete_profile(filename: str) -> dict[str, str]:
    _mgr().store.delete_profile(filename)
    return {"deleted": filename}


def pack_frame_packet(temple_id: str, camera_id: str, seq: int, jpeg_bytes: bytes) -> bytes:
    header = json.dumps(
        {"temple_id": temple_id, "camera_id": camera_id, "seq": seq, "ts": time.time()}
    ).encode("utf-8")
    return struct.pack(">I", len(header)) + header + jpeg_bytes


@app.websocket("/ws/stream")
async def stream_ws(websocket: WebSocket) -> None:
    await websocket.accept()
    m = _mgr()
    last_sent_seq: dict[tuple[str, str], int] = {}
    last_telemetry_ts = 0.0
    last_telemetry_sig = ""

    try:
        while True:
            with m._lock:
                temple_id = m.active_temple_id
                worker_items = [(cid, m.workers[cid]) for cid in m.camera_order if cid in m.workers]

            for cid, worker in worker_items:
                seq, jpg = worker.get_latest_frame()
                key = (temple_id, cid)
                if jpg is not None and seq > last_sent_seq.get(key, 0):
                    packet = pack_frame_packet(temple_id, cid, seq, jpg)
                    await websocket.send_bytes(packet)
                    last_sent_seq[key] = seq

            now = time.monotonic()
            summary = m.get_summary()
            cameras = m.list_cameras()
            telemetry_payload = {
                "type": "telemetry",
                "temple_id": temple_id,
                "summary": summary,
                "cameras": cameras,
                "settings": m.settings.to_dict(),
            }
            sig_obj = {
                "t": temple_id,
                "e": summary["total_entries"],
                "x": summary["total_exits"],
                "p": summary["live_present_count"],
                "s": [(c["config"]["id"], c["status"], c["metrics"]) for c in cameras],
            }
            sig = json.dumps(sig_obj, sort_keys=True)
            if sig != last_telemetry_sig or (now - last_telemetry_ts) >= 0.25:
                await websocket.send_text(json.dumps(telemetry_payload))
                last_telemetry_sig = sig
                last_telemetry_ts = now

            await asyncio.sleep(0.02)
    except WebSocketDisconnect:
        pass
    except Exception:
        pass


def main() -> None:
    parser = argparse.ArgumentParser(description="Multi-Temple Crowd Management Python CV Worker")
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=8765)
    args = parser.parse_args()

    uvicorn.run(
        app,
        host=args.host,
        port=args.port,
        log_level="info",
    )


if __name__ == "__main__":
    main()
