from __future__ import annotations

import json
import os
import threading
from dataclasses import dataclass, field
from pathlib import Path
from typing import Any

from counter_engine import DutyType, LineConfig, RoiConfig

ROOT_DIR = Path(__file__).resolve().parent.parent
PROFILES_DIR = ROOT_DIR / "profiles"
STATE_FILE = ROOT_DIR / ".runtime_state.json"


@dataclass
class GlobalSettings:
    model_name: str = "yolo26n.pt"
    imgsz: int = 480
    conf: float = 0.4
    frame_stride: int = 2
    jpeg_quality: int = 75
    preview_fps: int = 18
    max_capacity: int = 100
    warning_pct: int = 75
    critical_pct: int = 90
    occupancy_mode: str = "auto"  # "auto" | "calculated" | "present"

    @classmethod
    def from_dict(cls, data: dict[str, Any] | None) -> "GlobalSettings":
        if not data:
            return cls()
        imgsz = int(data.get("imgsz", 480))
        imgsz = max(160, min(1280, imgsz))
        imgsz = max(160, (imgsz // 32) * 32)
        conf = max(0.05, min(0.95, float(data.get("conf", 0.4))))
        frame_stride = max(1, min(15, int(data.get("frame_stride", 2))))
        jpeg_quality = max(35, min(95, int(data.get("jpeg_quality", 75))))
        preview_fps = max(5, min(30, int(data.get("preview_fps", 18))))
        max_capacity = max(1, int(data.get("max_capacity", 100)))
        warning_pct = max(10, min(99, int(data.get("warning_pct", 75))))
        critical_pct = max(warning_pct + 1, min(100, int(data.get("critical_pct", 90))))
        occupancy_mode = data.get("occupancy_mode", "auto")
        if occupancy_mode not in ("auto", "calculated", "present"):
            occupancy_mode = "auto"
        return cls(
            model_name=str(data.get("model_name", "yolo26n.pt")),
            imgsz=imgsz,
            conf=conf,
            frame_stride=frame_stride,
            jpeg_quality=jpeg_quality,
            preview_fps=preview_fps,
            max_capacity=max_capacity,
            warning_pct=warning_pct,
            critical_pct=critical_pct,
            occupancy_mode=occupancy_mode,
        )

    def to_dict(self) -> dict[str, Any]:
        return {
            "model_name": self.model_name,
            "imgsz": self.imgsz,
            "conf": round(self.conf, 2),
            "frame_stride": self.frame_stride,
            "jpeg_quality": self.jpeg_quality,
            "preview_fps": self.preview_fps,
            "max_capacity": self.max_capacity,
            "warning_pct": self.warning_pct,
            "critical_pct": self.critical_pct,
            "occupancy_mode": self.occupancy_mode,
        }


@dataclass
class CameraConfig:
    id: str
    name: str
    source: str
    posting: str = "Entry Cam"
    duty: DutyType = "bidirectional"
    enabled: bool = False
    gate_capacity: int = 50
    line_config: LineConfig = field(default_factory=LineConfig)
    roi_config: RoiConfig = field(default_factory=RoiConfig)

    @classmethod
    def from_dict(cls, data: dict[str, Any]) -> "CameraConfig":
        duty = data.get("duty", "bidirectional")
        if duty not in ("count_entry", "count_exit", "bidirectional", "count_present"):
            duty = "bidirectional"
        raw_gate_cap = data.get("gate_capacity", data.get("gateCapacity", 50))
        try:
            gate_cap = max(1, int(raw_gate_cap))
        except Exception:
            gate_cap = 50
        return cls(
            id=str(data["id"]),
            name=str(data.get("name", "Camera")).strip() or "Camera",
            source=str(data.get("source", "0")).strip(),
            posting=str(data.get("posting", "Entry Cam")).strip() or "Custom",
            duty=duty,
            enabled=bool(data.get("enabled", False)),
            gate_capacity=gate_cap,
            line_config=LineConfig.from_dict(data.get("line_config") or data.get("lineConfig")),
            roi_config=RoiConfig.from_dict(data.get("roi_config") or data.get("roiConfig")),
        )

    def to_dict(self) -> dict[str, Any]:
        return {
            "id": self.id,
            "name": self.name,
            "source": self.source,
            "posting": self.posting,
            "duty": self.duty,
            "enabled": self.enabled,
            "gate_capacity": self.gate_capacity,
            "line_config": self.line_config.to_dict(),
            "roi_config": self.roi_config.to_dict(),
        }


class ConfigStore:
    """Thread-safe JSON persistence for active settings, per-temple runtime cameras, and profiles."""

    def __init__(self, profiles_dir: Path | None = None, state_file: Path | None = None) -> None:
        self._lock = threading.Lock()
        env_profiles = os.environ.get("TEMPLE_PROFILES_DIR")
        env_state = os.environ.get("TEMPLE_STATE_FILE")
        self.profiles_dir = profiles_dir or (Path(env_profiles) if env_profiles else PROFILES_DIR)
        self.state_file = state_file or (Path(env_state) if env_state else STATE_FILE)
        self.profiles_dir.mkdir(parents=True, exist_ok=True)

    def load_runtime_state(self) -> tuple[GlobalSettings, list[CameraConfig]]:
        with self._lock:
            if not self.state_file.exists():
                return GlobalSettings(), []
            try:
                raw = json.loads(self.state_file.read_text(encoding="utf-8"))
                settings = GlobalSettings.from_dict(raw.get("settings"))
                cameras = [CameraConfig.from_dict(c) for c in raw.get("cameras", [])]
                return settings, cameras
            except Exception:
                return GlobalSettings(), []

    def save_runtime_state(self, settings: GlobalSettings, cameras: list[CameraConfig]) -> None:
        with self._lock:
            payload = {
                "settings": settings.to_dict(),
                "cameras": [c.to_dict() for c in cameras],
            }
            tmp = self.state_file.with_suffix(".tmp")
            tmp.write_text(json.dumps(payload, indent=2), encoding="utf-8")
            os.replace(tmp, self.state_file)

    def list_profiles(self) -> list[dict[str, Any]]:
        with self._lock:
            items: list[dict[str, Any]] = []
            for p in sorted(self.profiles_dir.glob("*.json")):
                try:
                    data = json.loads(p.read_text(encoding="utf-8"))
                    items.append(
                        {
                            "filename": p.name,
                            "name": data.get("profile_name", p.stem),
                            "description": data.get("description", ""),
                            "camera_count": len(data.get("cameras", [])),
                            "updated_at": p.stat().st_mtime,
                        }
                    )
                except Exception:
                    continue
            return items

    def save_profile(
        self,
        name: str,
        description: str,
        settings: GlobalSettings,
        cameras: list[CameraConfig],
    ) -> dict[str, Any]:
        safe_stem = "".join(ch if ch.isalnum() or ch in ("-", "_") else "_" for ch in name.strip().lower())
        safe_stem = safe_stem.strip("_") or "temple_profile"
        filename = f"{safe_stem}.json"
        target = self.profiles_dir / filename
        payload = {
            "profile_name": name.strip() or safe_stem,
            "description": description.strip(),
            "settings": settings.to_dict(),
            "cameras": [c.to_dict() for c in cameras],
        }
        with self._lock:
            target.write_text(json.dumps(payload, indent=2), encoding="utf-8")
        return {
            "filename": filename,
            "name": payload["profile_name"],
            "description": payload["description"],
            "camera_count": len(cameras),
        }

    def load_profile(self, filename: str) -> tuple[GlobalSettings, list[CameraConfig], str]:
        safe_name = Path(filename).name
        target = self.profiles_dir / safe_name
        if not target.exists():
            raise FileNotFoundError(f"Profile not found: {safe_name}")
        raw = json.loads(target.read_text(encoding="utf-8"))
        settings = GlobalSettings.from_dict(raw.get("settings"))
        cameras = [CameraConfig.from_dict(c) for c in raw.get("cameras", [])]
        return settings, cameras, raw.get("profile_name", target.stem)

    def delete_profile(self, filename: str) -> None:
        safe_name = Path(filename).name
        target = self.profiles_dir / safe_name
        if target.exists():
            target.unlink()
