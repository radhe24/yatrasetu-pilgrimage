from __future__ import annotations

import os
from pathlib import Path
from typing import Any

ROOT_DIR = Path(__file__).resolve().parent.parent
PYTHON_DIR = Path(__file__).resolve().parent

# Ensure Ultralytics & OpenVINO telemetry write inside a writable workspace folder when AppData is locked
_FALLBACK_APPDATA = ROOT_DIR / ".ultralytics"
_FALLBACK_APPDATA.mkdir(parents=True, exist_ok=True)
os.environ.setdefault("YOLO_CONFIG_DIR", str(_FALLBACK_APPDATA))


def ensure_writable_openvino_env() -> None:
    local_app = Path(os.environ.get("LOCALAPPDATA", "")) if os.environ.get("LOCALAPPDATA") else None
    probe_dir = (local_app / "Intel Corporation") if local_app else None
    writable = False
    if probe_dir is not None:
        try:
            probe_dir.mkdir(parents=True, exist_ok=True)
            test_file = probe_dir / ".write_probe"
            test_file.write_text("ok", encoding="utf-8")
            test_file.unlink(missing_ok=True)
            writable = True
        except Exception:
            writable = False
    if not writable:
        os.environ["LOCALAPPDATA"] = str(_FALLBACK_APPDATA)


def _dir_size_mb(path: Path) -> float:
    total = sum(f.stat().st_size for f in path.rglob("*") if f.is_file())
    return round(total / (1024 * 1024), 2)


def is_openvino_available() -> bool:
    try:
        ensure_writable_openvino_env()
        import openvino  # noqa: F401
        return True
    except Exception:
        return False


def list_available_models() -> list[dict[str, Any]]:
    """Discover local .pt weights and exported *_openvino_model folders."""
    search_dirs = [ROOT_DIR, PYTHON_DIR, ROOT_DIR / "models"]
    seen: set[str] = set()
    models: list[dict[str, Any]] = []

    for base in search_dirs:
        if not base.exists():
            continue
        for pt in sorted(base.glob("*.pt")):
            key = str(pt.resolve())
            if key in seen:
                continue
            seen.add(key)
            models.append(
                {
                    "name": pt.name,
                    "path": str(pt),
                    "kind": "pytorch",
                    "size_mb": round(pt.stat().st_size / (1024 * 1024), 2),
                }
            )
        for ov_dir in sorted(base.glob("*_openvino_model")):
            if not ov_dir.is_dir():
                continue
            key = str(ov_dir.resolve())
            if key in seen:
                continue
            seen.add(key)
            models.append(
                {
                    "name": ov_dir.name,
                    "path": str(ov_dir),
                    "kind": "openvino",
                    "size_mb": _dir_size_mb(ov_dir),
                }
            )

    if not models:
        models.append(
            {
                "name": "yolo26n.pt",
                "path": "yolo26n.pt",
                "kind": "pytorch",
                "size_mb": 0.0,
            }
        )
    return models


def resolve_model_path(model_name_or_path: str) -> str:
    candidate = Path(model_name_or_path)
    if candidate.exists():
        return str(candidate)
    for base in (ROOT_DIR, PYTHON_DIR, ROOT_DIR / "models"):
        p = base / model_name_or_path
        if p.exists():
            return str(p)
    return model_name_or_path


def get_openvino_imgsz(model_dir: Path) -> int | None:
    meta_file = model_dir / "metadata.yaml"
    if not meta_file.exists():
        return None
    try:
        import yaml

        data = yaml.safe_load(meta_file.read_text(encoding="utf-8"))
        imgsz = data.get("imgsz")
        if isinstance(imgsz, list) and imgsz:
            return int(imgsz[0])
        if isinstance(imgsz, int):
            return imgsz
    except Exception:
        return None
    return None


def export_openvino_model(pt_model: str = "yolo26n.pt", imgsz: int = 480) -> dict[str, Any]:
    if not is_openvino_available():
        raise RuntimeError("OpenVINO is not installed. Run: pip install openvino")

    ensure_writable_openvino_env()
    from ultralytics import YOLO

    pt_path = Path(resolve_model_path(pt_model))
    if not pt_path.exists():
        raise FileNotFoundError(f"PyTorch weights not found: {pt_model}")

    model = YOLO(str(pt_path))
    exported = Path(model.export(format="openvino", imgsz=int(imgsz)))
    return {
        "name": exported.name,
        "path": str(exported),
        "kind": "openvino",
        "imgsz": int(imgsz),
        "size_mb": _dir_size_mb(exported),
    }
