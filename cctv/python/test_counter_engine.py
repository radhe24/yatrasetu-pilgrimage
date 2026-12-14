from __future__ import annotations

import tempfile
import unittest
from pathlib import Path

import numpy as np

from config_store import CameraConfig, ConfigStore, GlobalSettings
from counter_engine import CounterEngine, LineConfig, RoiConfig
from firebase_admin_bridge import normalize_temple_dict, sha256_salted, slugify_temple_id


class TestCounterEngine(unittest.TestCase):
    def test_bidirectional_hysteresis_no_double_count(self) -> None:
        engine = CounterEngine(
            duty="bidirectional",
            line_config=LineConfig(
                orientation="horizontal",
                line_outer=0.35,
                line_inner=0.65,
                direction="forward",
            ),
        )
        # Frame size 640x360 -> low=126px, high=234px
        # Person 1 starts above outer line (cy=80)
        engine.process_tracks([(200, 40, 260, 120)], [1], 640, 360, now=1.0)
        self.assertEqual((engine.entries, engine.exits), (0, 0))

        # Hover inside band around outer and inner lines
        for cy in (140, 130, 160, 220, 180, 230, 150):
            engine.process_tracks([(200, cy - 40, 260, cy + 40)], [1], 640, 360, now=2.0)
        self.assertEqual((engine.entries, engine.exits), (0, 0))

        # Cross inner line (cy=260 > 234) -> 1 entry
        engine.process_tracks([(200, 220, 260, 300)], [1], 640, 360, now=3.0)
        self.assertEqual((engine.entries, engine.exits), (1, 0))

        # Hover near inner line inside band -> still 1 entry, 0 exits
        for cy in (225, 240, 200, 250):
            engine.process_tracks([(200, cy - 40, 260, cy + 40)], [1], 640, 360, now=4.0)
        self.assertEqual((engine.entries, engine.exits), (1, 0))

        # Walk all the way back past outer line (cy=90 < 126) -> 1 exit
        engine.process_tracks([(200, 50, 260, 130)], [1], 640, 360, now=5.0)
        self.assertEqual((engine.entries, engine.exits), (1, 1))

    def test_vertical_reverse_count_entry_only(self) -> None:
        engine = CounterEngine(
            duty="count_entry",
            line_config=LineConfig(
                orientation="vertical",
                line_outer=0.4,
                line_inner=0.6,
                direction="reverse",  # Right -> Left is ENTRY
            ),
        )
        # Frame width 500 -> low=200, high=300
        # Walk Right -> Left => entry
        engine.process_tracks([(360, 100, 420, 200)], [7], 500, 300, now=1.0)  # cx=390 (high)
        engine.process_tracks([(120, 100, 180, 200)], [7], 500, 300, now=2.0)  # cx=150 (low)
        self.assertEqual((engine.entries, engine.exits), (1, 0))

        # Walk Left -> Right => resets state without incrementing exits
        engine.process_tracks([(360, 100, 420, 200)], [7], 500, 300, now=3.0)
        self.assertEqual((engine.entries, engine.exits), (1, 0))

        # Walk Right -> Left again => 2nd entry
        engine.process_tracks([(120, 100, 180, 200)], [7], 500, 300, now=4.0)
        self.assertEqual((engine.entries, engine.exits), (2, 0))

    def test_count_exit_only(self) -> None:
        engine = CounterEngine(
            duty="count_exit",
            line_config=LineConfig(
                orientation="horizontal",
                line_outer=0.3,
                line_inner=0.7,
                direction="forward",
            ),
        )
        engine.process_tracks([(100, 20, 140, 80)], [10], 400, 400, now=1.0)   # cy=50 (<120)
        engine.process_tracks([(100, 290, 140, 350)], [10], 400, 400, now=2.0) # cy=320 (>280)
        self.assertEqual((engine.entries, engine.exits), (0, 1))

    def test_count_present_with_roi(self) -> None:
        engine = CounterEngine(
            duty="count_present",
            roi_config=RoiConfig(enabled=True, x1=0.25, y1=0.25, x2=0.75, y2=0.75),
        )
        # Frame 400x400 -> ROI is [100..300, 100..300]
        boxes = [
            (150, 150, 210, 250),  # center (180, 200) -> inside
            (10, 10, 50, 90),      # center (30, 50) -> outside
            (220, 180, 280, 260),  # center (250, 220) -> inside
        ]
        anns = engine.process_present(boxes, 400, 400)
        self.assertEqual(engine.present_count, 2)
        self.assertEqual([a.in_roi for a in anns], [True, False, True])

        frame = np.zeros((400, 400, 3), dtype=np.uint8)
        out = engine.draw_overlays(frame, anns)
        self.assertEqual(out.shape, (400, 400, 3))

    def test_config_store_profiles(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            tmp_path = Path(tmp)
            store = ConfigStore(profiles_dir=tmp_path / "profiles", state_file=tmp_path / "state.json")
            settings = GlobalSettings(max_capacity=250, imgsz=480, frame_stride=3)
            cams = [
                CameraConfig.from_dict({"id": "c1", "name": "Gate", "source": "0", "duty": "count_entry"}),
            ]
            store.save_profile("Festival Preset", "Navratri peak setup", settings, cams)
            profiles = store.list_profiles()
            self.assertEqual(len(profiles), 1)
            loaded_settings, loaded_cams, name = store.load_profile(profiles[0]["filename"])
            self.assertEqual(name, "Festival Preset")
            self.assertEqual(loaded_settings.max_capacity, 250)
            self.assertEqual(loaded_cams[0].duty, "count_entry")

    def test_firebase_bridge_helpers(self) -> None:
        h1 = sha256_salted("abc123", "tirupati@123")
        h2 = sha256_salted("abc123", "tirupati@123")
        h3 = sha256_salted("xyz999", "tirupati@123")
        self.assertEqual(len(h1), 64)
        self.assertEqual(h1, h2)
        self.assertNotEqual(h1, h3)

        norm = normalize_temple_dict(
            "tirupati",
            {"name": "Sri Venkateswara", "city": "Tirupati", "state": "AP", "hubStation": "TPTY", "capacity": 2500},
        )
        self.assertEqual(norm["code"], "TPTY")
        self.assertEqual(norm["location"], "Tirupati, AP")
        self.assertEqual(norm["maxCapacity"], 2500)
        self.assertEqual(slugify_temple_id("Sri Padmavathi Temple!"), "sri_padmavathi_temple")


if __name__ == "__main__":
    unittest.main()
