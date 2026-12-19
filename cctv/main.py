import sys
from pathlib import Path

import cv2
from ultralytics import YOLO

sys.path.insert(0, str(Path(__file__).resolve().parent / "python"))
from stream_capture import open_resilient_capture  # noqa: E402

# 1. Load YOLO model (use "yolo26n.pt" for fast CPU/laptop speed, or "yolo26s.pt" for higher accuracy)
model = YOLO("yolo26n.pt")

# 2. Replace with your DroidCam URL (or 0 / "test_video.mp4" to test without DroidCam)
DROIDCAM_URL = "http://192.168.1.16:4747/video"

cap, _is_file, _err = open_resilient_capture(DROIDCAM_URL, timeout_sec=5.0)
if cap is None or not cap.isOpened():
    raise RuntimeError(f"Could not open video stream ({DROIDCAM_URL}): {_err}")

# Two-line threshold band (top = outside, bottom = inside)
OUTER_Y = 140
INNER_Y = 220

track_state = {}   # track_id -> "outside" | "inside"
entries = 0
exits = 0

while True:
    ok, frame = cap.read()
    if not ok:
        print("Frame not received—check DroidCam connection and IP.")
        continue

    # Resize for smooth real-time display and inference
    frame = cv2.resize(frame, (640, 360))

    # 3. Track people (class 0 = person in COCO) with persistent IDs
    results = model.track(
        frame,
        persist=True,
        classes=[0],
        imgsz=480,
        conf=0.4,
        verbose=False,
    )

    if results[0].boxes.id is not None:
        boxes = results[0].boxes.xyxy.cpu().numpy()
        ids = results[0].boxes.id.int().cpu().tolist()

        for (x1, y1, x2, y2), tid in zip(boxes, ids):
            cx = int((x1 + x2) / 2)
            cy = int((y1 + y2) / 2)

            state = track_state.get(tid)
            if state is None:
                if cy < OUTER_Y:
                    track_state[tid] = "outside"
                elif cy > INNER_Y:
                    track_state[tid] = "inside"
            elif state == "outside" and cy > INNER_Y:
                entries += 1
                track_state[tid] = "inside"
            elif state == "inside" and cy < OUTER_Y:
                exits += 1
                track_state[tid] = "outside"

            # Draw bounding box, ID, and center point
            cv2.rectangle(frame, (int(x1), int(y1)), (int(x2), int(y2)), (0, 255, 0), 2)
            cv2.putText(
                frame,
                f"ID {tid}",
                (int(x1), max(15, int(y1) - 6)),
                cv2.FONT_HERSHEY_SIMPLEX,
                0.55,
                (0, 255, 0),
                2,
            )
            cv2.circle(frame, (cx, cy), 4, (0, 0, 255), -1)

    currently_inside = max(0, entries - exits)

    # Draw counting lines and live counters
    cv2.line(frame, (0, OUTER_Y), (640, OUTER_Y), (255, 200, 0), 2)
    cv2.line(frame, (0, INNER_Y), (640, INNER_Y), (0, 200, 255), 2)

    cv2.rectangle(frame, (0, 0), (640, 40), (25, 25, 25), -1)
    cv2.putText(
        frame,
        f"IN: {entries}   OUT: {exits}   INSIDE: {currently_inside}",
        (12, 26),
        cv2.FONT_HERSHEY_SIMPLEX,
        0.7,
        (255, 255, 255),
        2,
    )

    cv2.imshow("DroidCam + YOLO People Counter", frame)

    # Press 'q' to quit
    if cv2.waitKey(1) & 0xFF == ord("q"):
        break

cap.release()
cv2.destroyAllWindows()