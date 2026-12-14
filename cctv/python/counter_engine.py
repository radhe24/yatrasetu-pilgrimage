from __future__ import annotations

import time
from dataclasses import dataclass, field
from typing import Any, Literal

import cv2
import numpy as np

DutyType = Literal["count_entry", "count_exit", "bidirectional", "count_present"]
OrientationType = Literal["horizontal", "vertical"]
DirectionType = Literal["forward", "reverse"]

DUTY_LABELS: dict[str, str] = {
    "count_entry": "Count Entry",
    "count_exit": "Count Exit",
    "bidirectional": "Bidirectional Entry/Exit",
    "count_present": "Count Present",
}


def clamp01(value: float, lo: float = 0.02, hi: float = 0.98) -> float:
    return max(lo, min(hi, float(value)))


@dataclass
class LineConfig:
    orientation: OrientationType = "horizontal"
    line_outer: float = 0.38
    line_inner: float = 0.62
    direction: DirectionType = "forward"

    @classmethod
    def from_dict(cls, data: dict[str, Any] | None) -> "LineConfig":
        if not data:
            return cls()
        orientation = data.get("orientation", "horizontal")
        if orientation not in ("horizontal", "vertical"):
            orientation = "horizontal"
        direction = data.get("direction", "forward")
        if direction not in ("forward", "reverse"):
            direction = "forward"
        line_outer = clamp01(data.get("line_outer", 0.38))
        line_inner = clamp01(data.get("line_inner", 0.62))
        return cls(
            orientation=orientation,
            line_outer=line_outer,
            line_inner=line_inner,
            direction=direction,
        )

    def to_dict(self) -> dict[str, Any]:
        return {
            "orientation": self.orientation,
            "line_outer": round(self.line_outer, 4),
            "line_inner": round(self.line_inner, 4),
            "direction": self.direction,
        }

    @property
    def low_high(self) -> tuple[float, float]:
        return (min(self.line_outer, self.line_inner), max(self.line_outer, self.line_inner))


@dataclass
class RoiConfig:
    enabled: bool = False
    x1: float = 0.1
    y1: float = 0.1
    x2: float = 0.9
    y2: float = 0.9

    @classmethod
    def from_dict(cls, data: dict[str, Any] | None) -> "RoiConfig":
        if not data:
            return cls()
        x1 = clamp01(data.get("x1", 0.1), 0.0, 1.0)
        y1 = clamp01(data.get("y1", 0.1), 0.0, 1.0)
        x2 = clamp01(data.get("x2", 0.9), 0.0, 1.0)
        y2 = clamp01(data.get("y2", 0.9), 0.0, 1.0)
        return cls(
            enabled=bool(data.get("enabled", False)),
            x1=min(x1, x2),
            y1=min(y1, y2),
            x2=max(x1, x2),
            y2=max(y1, y2),
        )

    def to_dict(self) -> dict[str, Any]:
        return {
            "enabled": self.enabled,
            "x1": round(self.x1, 4),
            "y1": round(self.y1, 4),
            "x2": round(self.x2, 4),
            "y2": round(self.y2, 4),
        }

    def contains_norm(self, nx: float, ny: float) -> bool:
        if not self.enabled:
            return True
        return self.x1 <= nx <= self.x2 and self.y1 <= ny <= self.y2


@dataclass
class DetectionAnnotation:
    box: tuple[int, int, int, int]
    cx: int
    cy: int
    track_id: int | None = None
    state: str | None = None
    event: str | None = None
    in_roi: bool = True


class CounterEngine:
    """Tracks people across a two-line hysteresis band or counts live ROI occupancy."""

    def __init__(
        self,
        duty: DutyType = "bidirectional",
        line_config: LineConfig | None = None,
        roi_config: RoiConfig | None = None,
        track_ttl_seconds: float = 45.0,
    ) -> None:
        self.duty: DutyType = duty
        self.line_config: LineConfig = line_config or LineConfig()
        self.roi_config: RoiConfig = roi_config or RoiConfig()
        self.track_ttl_seconds = track_ttl_seconds

        self.entries: int = 0
        self.exits: int = 0
        self.present_count: int = 0
        self.track_state: dict[int, str] = {}
        self.track_last_seen: dict[int, float] = {}
        self.recent_events: dict[int, tuple[str, float]] = {}

    def update_config(
        self,
        duty: DutyType,
        line_config: LineConfig,
        roi_config: RoiConfig,
    ) -> None:
        line_changed = (
            self.duty != duty
            or self.line_config.orientation != line_config.orientation
            or self.line_config.direction != line_config.direction
            or abs(self.line_config.line_outer - line_config.line_outer) > 1e-4
            or abs(self.line_config.line_inner - line_config.line_inner) > 1e-4
        )
        self.duty = duty
        self.line_config = line_config
        self.roi_config = roi_config
        if line_changed:
            # Clear per-track side state so threshold edits do not trigger false jumps
            self.track_state.clear()
            self.track_last_seen.clear()
            self.recent_events.clear()
        if self.duty != "count_present":
            self.present_count = 0

    def reset_counters(self) -> None:
        self.entries = 0
        self.exits = 0
        self.present_count = 0
        self.track_state.clear()
        self.track_last_seen.clear()
        self.recent_events.clear()

    def _prune_stale_tracks(self, now: float) -> None:
        cutoff = now - self.track_ttl_seconds
        stale = [tid for tid, ts in self.track_last_seen.items() if ts < cutoff]
        for tid in stale:
            self.track_last_seen.pop(tid, None)
            self.track_state.pop(tid, None)
            self.recent_events.pop(tid, None)

        # Hard cap for long-running sessions
        if len(self.track_state) > 2000:
            oldest = sorted(self.track_last_seen.items(), key=lambda kv: kv[1])[:500]
            for tid, _ in oldest:
                self.track_last_seen.pop(tid, None)
                self.track_state.pop(tid, None)
                self.recent_events.pop(tid, None)

    def _apply_crossing(self, crossing_dir: DirectionType) -> str | None:
        """Apply crossing direction against camera duty; returns 'entry', 'exit', or None."""
        cfg_dir = self.line_config.direction
        if self.duty == "count_entry":
            if crossing_dir == cfg_dir:
                self.entries += 1
                return "entry"
            return None
        if self.duty == "count_exit":
            if crossing_dir == cfg_dir:
                self.exits += 1
                return "exit"
            return None
        if self.duty == "bidirectional":
            if crossing_dir == cfg_dir:
                self.entries += 1
                return "entry"
            self.exits += 1
            return "exit"
        return None

    def process_tracks(
        self,
        boxes_xyxy: list[tuple[float, float, float, float]] | np.ndarray,
        track_ids: list[int],
        frame_w: int,
        frame_h: int,
        now: float | None = None,
    ) -> list[DetectionAnnotation]:
        ts = time.monotonic() if now is None else now
        low, high = self.line_config.low_high
        annotations: list[DetectionAnnotation] = []

        for box, tid in zip(boxes_xyxy, track_ids):
            x1, y1, x2, y2 = int(box[0]), int(box[1]), int(box[2]), int(box[3])
            cx = int((x1 + x2) / 2)
            cy = int((y1 + y2) / 2)
            self.track_last_seen[tid] = ts

            pos = (cy / max(1, frame_h)) if self.line_config.orientation == "horizontal" else (cx / max(1, frame_w))
            if pos < low:
                zone = "low"
            elif pos > high:
                zone = "high"
            else:
                zone = "band"

            prev_state = self.track_state.get(tid)
            event: str | None = None

            if prev_state is None:
                if zone in ("low", "high"):
                    self.track_state[tid] = zone
            elif prev_state == "low" and zone == "high":
                self.track_state[tid] = "high"
                event = self._apply_crossing("forward")
            elif prev_state == "high" and zone == "low":
                self.track_state[tid] = "low"
                event = self._apply_crossing("reverse")

            if event is not None:
                self.recent_events[tid] = (event, ts)
            else:
                prev_evt = self.recent_events.get(tid)
                if prev_evt and (ts - prev_evt[1]) < 1.2:
                    event = prev_evt[0]
                elif prev_evt:
                    self.recent_events.pop(tid, None)

            annotations.append(
                DetectionAnnotation(
                    box=(x1, y1, x2, y2),
                    cx=cx,
                    cy=cy,
                    track_id=int(tid),
                    state=self.track_state.get(tid),
                    event=event,
                    in_roi=True,
                )
            )

        self._prune_stale_tracks(ts)
        return annotations

    def process_present(
        self,
        boxes_xyxy: list[tuple[float, float, float, float]] | np.ndarray,
        frame_w: int,
        frame_h: int,
    ) -> list[DetectionAnnotation]:
        annotations: list[DetectionAnnotation] = []
        count = 0
        for box in boxes_xyxy:
            x1, y1, x2, y2 = int(box[0]), int(box[1]), int(box[2]), int(box[3])
            cx = int((x1 + x2) / 2)
            cy = int((y1 + y2) / 2)
            nx = cx / max(1, frame_w)
            ny = cy / max(1, frame_h)
            in_roi = self.roi_config.contains_norm(nx, ny)
            if in_roi:
                count += 1
            annotations.append(
                DetectionAnnotation(
                    box=(x1, y1, x2, y2),
                    cx=cx,
                    cy=cy,
                    track_id=None,
                    state=None,
                    event=None,
                    in_roi=in_roi,
                )
            )
        self.present_count = count
        return annotations

    def draw_overlays(
        self,
        frame: np.ndarray,
        annotations: list[DetectionAnnotation],
    ) -> np.ndarray:
        h, w = frame.shape[:2]

        if self.duty == "count_present":
            if self.roi_config.enabled:
                rx1 = max(0, min(w - 1, int(self.roi_config.x1 * w)))
                ry1 = max(0, min(h - 1, int(self.roi_config.y1 * h)))
                rx2 = max(0, min(w - 1, int(self.roi_config.x2 * w)))
                ry2 = max(0, min(h - 1, int(self.roi_config.y2 * h)))
                if rx2 > rx1 and ry2 > ry1:
                    sub = frame[ry1:ry2, rx1:rx2]
                    tint = np.full_like(sub, (215, 160, 40))
                    cv2.addWeighted(sub, 0.88, tint, 0.12, 0, dst=sub)
                    cv2.rectangle(frame, (rx1, ry1), (rx2, ry2), (245, 185, 66), 2)
                    cv2.putText(
                        frame,
                        "MONITORED ZONE",
                        (rx1 + 8, max(18, ry1 + 20)),
                        cv2.FONT_HERSHEY_SIMPLEX,
                        0.5,
                        (245, 200, 90),
                        2,
                        cv2.LINE_AA,
                    )
        else:
            self._draw_counting_band(frame, w, h)

        for ann in annotations:
            x1, y1, x2, y2 = ann.box
            x1 = max(0, min(w - 1, x1))
            y1 = max(0, min(h - 1, y1))
            x2 = max(0, min(w - 1, x2))
            y2 = max(0, min(h - 1, y2))

            if self.duty == "count_present":
                color = (80, 220, 120) if ann.in_roi else (120, 120, 130)
            elif ann.event == "entry":
                color = (70, 235, 120)
            elif ann.event == "exit":
                color = (70, 145, 255)
            else:
                color = (50, 210, 180)

            cv2.rectangle(frame, (x1, y1), (x2, y2), color, 2)
            cv2.circle(frame, (ann.cx, ann.cy), 4, (0, 80, 255), -1)

            if ann.track_id is not None:
                label = f"ID {ann.track_id}"
                if ann.event == "entry":
                    label += " +IN"
                elif ann.event == "exit":
                    label += " -OUT"
                (tw, th), _ = cv2.getTextSize(label, cv2.FONT_HERSHEY_SIMPLEX, 0.48, 1)
                ly = max(th + 6, y1)
                cv2.rectangle(frame, (x1, ly - th - 6), (min(w - 1, x1 + tw + 8), ly), color, -1)
                cv2.putText(
                    frame,
                    label,
                    (x1 + 4, ly - 4),
                    cv2.FONT_HERSHEY_SIMPLEX,
                    0.48,
                    (15, 20, 25),
                    1,
                    cv2.LINE_AA,
                )

        return frame

    def _draw_counting_band(self, frame: np.ndarray, w: int, h: int) -> None:
        low, high = self.line_config.low_high
        is_horiz = self.line_config.orientation == "horizontal"
        is_forward = self.line_config.direction == "forward"

        # Colors in BGR
        outer_color = (255, 200, 50)   # Cyan-blue
        inner_color = (60, 210, 255)   # Amber-gold
        if self.duty == "count_entry":
            band_tint = (80, 210, 100)
        elif self.duty == "count_exit":
            band_tint = (90, 130, 250)
        else:
            band_tint = (200, 190, 60)

        if is_horiz:
            p1 = max(2, min(h - 3, int(low * h)))
            p2 = max(2, min(h - 3, int(high * h)))
            if p2 > p1 + 2:
                sub = frame[p1:p2, 0:w]
                tint = np.full_like(sub, band_tint)
                cv2.addWeighted(sub, 0.88, tint, 0.12, 0, dst=sub)

            cv2.line(frame, (0, p1), (w, p1), outer_color, 2, cv2.LINE_AA)
            cv2.line(frame, (0, p2), (w, p2), inner_color, 2, cv2.LINE_AA)

            # Arrow indicator showing active crossing direction
            mid_x = w - 42
            mid_y = (p1 + p2) // 2
            span = max(16, min(32, (p2 - p1) // 2 + 12))
            if is_forward:
                pt_start, pt_end = (mid_x, max(6, mid_y - span)), (mid_x, min(h - 6, mid_y + span))
            else:
                pt_start, pt_end = (mid_x, min(h - 6, mid_y + span)), (mid_x, max(6, mid_y - span))
            arrow_color = (90, 240, 130) if self.duty != "count_exit" else (90, 140, 255)
            cv2.arrowedLine(frame, pt_start, pt_end, arrow_color, 2, cv2.LINE_AA, tipLength=0.32)

            dir_text = "ENTRY" if self.duty in ("count_entry", "bidirectional") else "EXIT"
            cv2.putText(
                frame,
                dir_text,
                (max(6, mid_x - 60), max(18, mid_y + 4)),
                cv2.FONT_HERSHEY_SIMPLEX,
                0.48,
                arrow_color,
                2,
                cv2.LINE_AA,
            )
            cv2.putText(frame, "L1", (8, max(16, p1 - 6)), cv2.FONT_HERSHEY_SIMPLEX, 0.45, outer_color, 1, cv2.LINE_AA)
            cv2.putText(frame, "L2", (8, min(h - 8, p2 + 15)), cv2.FONT_HERSHEY_SIMPLEX, 0.45, inner_color, 1, cv2.LINE_AA)
        else:
            p1 = max(2, min(w - 3, int(low * w)))
            p2 = max(2, min(w - 3, int(high * w)))
            if p2 > p1 + 2:
                sub = frame[0:h, p1:p2]
                tint = np.full_like(sub, band_tint)
                cv2.addWeighted(sub, 0.88, tint, 0.12, 0, dst=sub)

            cv2.line(frame, (p1, 0), (p1, h), outer_color, 2, cv2.LINE_AA)
            cv2.line(frame, (p2, 0), (p2, h), inner_color, 2, cv2.LINE_AA)

            mid_x = (p1 + p2) // 2
            mid_y = h - 30
            span = max(16, min(36, (p2 - p1) // 2 + 14))
            if is_forward:
                pt_start, pt_end = (max(6, mid_x - span), mid_y), (min(w - 6, mid_x + span), mid_y)
            else:
                pt_start, pt_end = (min(w - 6, mid_x + span), mid_y), (max(6, mid_x - span), mid_y)
            arrow_color = (90, 240, 130) if self.duty != "count_exit" else (90, 140, 255)
            cv2.arrowedLine(frame, pt_start, pt_end, arrow_color, 2, cv2.LINE_AA, tipLength=0.32)

            dir_text = "ENTRY" if self.duty in ("count_entry", "bidirectional") else "EXIT"
            cv2.putText(
                frame,
                dir_text,
                (max(8, mid_x - 24), max(18, mid_y - 14)),
                cv2.FONT_HERSHEY_SIMPLEX,
                0.48,
                arrow_color,
                2,
                cv2.LINE_AA,
            )
            cv2.putText(frame, "L1", (max(4, p1 - 22), 20), cv2.FONT_HERSHEY_SIMPLEX, 0.45, outer_color, 1, cv2.LINE_AA)
            cv2.putText(frame, "L2", (min(w - 26, p2 + 6), 20), cv2.FONT_HERSHEY_SIMPLEX, 0.45, inner_color, 1, cv2.LINE_AA)
