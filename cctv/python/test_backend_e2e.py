from __future__ import annotations

import asyncio
import json
import os
import socket
import struct
import tempfile
import threading
import time
import unittest
from pathlib import Path

import cv2
import numpy as np
import requests
import uvicorn
import websockets


def _free_port() -> int:
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        s.bind(("127.0.0.1", 0))
        return int(s.getsockname()[1])


class TestBackendEndToEnd(unittest.TestCase):
    def setUp(self) -> None:
        self._tmp = tempfile.TemporaryDirectory()
        self.tmp_dir = Path(self._tmp.name)
        os.environ["TEMPLE_STATE_FILE"] = str(self.tmp_dir / ".runtime_state.json")
        os.environ["YOLO_CONFIG_DIR"] = str(Path(__file__).resolve().parent.parent / ".ultralytics")
        os.environ["LOCALAPPDATA"] = str(Path(__file__).resolve().parent.parent / ".ultralytics")

        self.video_path = self.tmp_dir / "synthetic_gate.mp4"
        fourcc = cv2.VideoWriter_fourcc(*"mp4v")
        writer = cv2.VideoWriter(str(self.video_path), fourcc, 20.0, (640, 360))
        for i in range(40):
            frame = np.full((360, 640, 3), 35, dtype=np.uint8)
            cv2.rectangle(frame, (120 + i * 3, 90), (190 + i * 3, 280), (180, 180, 180), -1)
            writer.write(frame)
        writer.release()

    def tearDown(self) -> None:
        os.environ.pop("TEMPLE_STATE_FILE", None)
        self._tmp.cleanup()

    def test_temple_isolation_and_fast_stream(self) -> None:
        import backend

        port = _free_port()
        config = uvicorn.Config(backend.app, host="127.0.0.1", port=port, log_level="error")
        server = uvicorn.Server(config)
        thread = threading.Thread(target=server.run, daemon=True)
        thread.start()

        base = f"http://127.0.0.1:{port}"
        ws_url = f"ws://127.0.0.1:{port}/ws/stream"

        try:
            # Wait for server ready
            for _ in range(50):
                try:
                    r = requests.get(f"{base}/api/health", timeout=1.0)
                    if r.status_code == 200:
                        break
                except Exception:
                    time.sleep(0.1)

            health = requests.get(f"{base}/api/health", timeout=2.0)
            self.assertEqual(health.status_code, 200)
            self.assertEqual(health.json()["status"], "ok")

            models_resp = requests.get(f"{base}/api/models", timeout=2.0)
            self.assertEqual(models_resp.status_code, 200)
            self.assertIn("yolo26n.pt", {m["name"] for m in models_resp.json()["models"]})

            requests.patch(
                f"{base}/api/settings",
                json={"frame_stride": 1, "imgsz": 480, "preview_fps": 18},
                timeout=2.0,
            )

            sync_a = requests.post(
                f"{base}/api/temple/sync",
                json={
                    "temple_id": "tirupati",
                    "temple_name": "Tirumala Temple",
                    "max_capacity": 500,
                    "cameras": [
                        {
                            "id": "cam_live_a",
                            "name": "Main Gate",
                            "source": str(self.video_path),
                            "posting": "Entry Cam",
                            "duty": "bidirectional",
                            "enabled": True,
                            "gate_capacity": 80,
                        },
                        {
                            "id": "cam_dead_a",
                            "name": "Offline Hall",
                            "source": str(self.tmp_dir / "missing_stream.mp4"),
                            "posting": "Hall Cam",
                            "duty": "count_present",
                            "enabled": True,
                            "gate_capacity": 120,
                        },
                    ],
                },
                timeout=15.0,
            )
            self.assertEqual(sync_a.status_code, 200)
            self.assertEqual(sync_a.json()["temple_id"], "tirupati")

            async def consume_ws() -> tuple[bool, bool, bool, bool, float]:
                got_frame = False
                saw_live = False
                saw_reconnecting = False
                saw_gate_stats = False
                measured_fps = 0.0
                deadline = time.monotonic() + 25.0

                async with websockets.connect(ws_url) as ws:
                    frame_count = 0
                    t_start = time.monotonic()
                    while time.monotonic() < deadline and (
                        not (got_frame and saw_live and saw_reconnecting and saw_gate_stats)
                        or (time.monotonic() - t_start) < 2.0
                    ):
                        raw_msg = await asyncio.wait_for(ws.recv(), timeout=5.0)
                        if isinstance(raw_msg, str):
                            data = json.loads(raw_msg)
                            if data.get("type") == "telemetry" and data.get("temple_id") == "tirupati":
                                cams = {c["config"]["id"]: c for c in data["cameras"]}
                                c_live = cams.get("cam_live_a", {})
                                if c_live.get("status") == "live":
                                    saw_live = True
                                    measured_fps = max(measured_fps, float(c_live.get("fps", 0)))
                                if cams.get("cam_dead_a", {}).get("status") == "reconnecting":
                                    saw_reconnecting = True
                                if len(data["summary"].get("gate_stats", [])) == 2:
                                    saw_gate_stats = True
                        elif isinstance(raw_msg, bytes):
                            header_len = struct.unpack(">I", raw_msg[:4])[0]
                            header = json.loads(raw_msg[4 : 4 + header_len].decode("utf-8"))
                            jpeg = raw_msg[4 + header_len :]
                            if (
                                header.get("temple_id") == "tirupati"
                                and header.get("camera_id") == "cam_live_a"
                                and jpeg[:2] == b"\xff\xd8"
                            ):
                                got_frame = True
                                frame_count += 1
                    elapsed = max(0.1, time.monotonic() - t_start)
                    print(f"[E2E] ws_frames={frame_count} in {elapsed:.2f}s ({frame_count/elapsed:.1f} FPS), reported_fps={measured_fps}")
                return got_frame, saw_live, saw_reconnecting, saw_gate_stats, measured_fps

            got_frame, saw_live, saw_reconnecting, saw_gate_stats, measured_fps = asyncio.run(consume_ws())
            print(f"[E2E] tirupati live stream fps={measured_fps}")
            self.assertTrue(got_frame, "Did not receive binary JPEG frame for tirupati")
            self.assertTrue(saw_live, "Live camera did not reach live status")
            self.assertTrue(saw_reconnecting, "Offline camera did not reach reconnecting status")
            self.assertTrue(saw_gate_stats, "Missing per-gate stats in summary")

            # Verify temple switching stops tirupati workers cleanly and scopes to kashi
            sync_b = requests.post(
                f"{base}/api/temple/sync",
                json={
                    "temple_id": "kashi",
                    "temple_name": "Kashi Vishwanath",
                    "max_capacity": 800,
                    "cameras": [],
                },
                timeout=5.0,
            )
            self.assertEqual(sync_b.status_code, 200)
            self.assertEqual(sync_b.json()["temple_id"], "kashi")
            self.assertEqual(len(sync_b.json()["cameras"]), 0)
            self.assertEqual(sync_b.json()["summary"]["max_capacity"], 800)

            logout_res = requests.post(f"{base}/api/temple/logout", timeout=5.0)
            self.assertEqual(logout_res.status_code, 200)
            self.assertEqual(logout_res.json()["status"], "signed_out")
        finally:
            server.should_exit = True
            thread.join(timeout=5.0)


if __name__ == "__main__":
    unittest.main()
