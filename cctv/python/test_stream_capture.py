from __future__ import annotations

import http.server
import socketserver
import threading
import time
import unittest

import cv2
import numpy as np

from stream_capture import (
    HttpMjpegCapture,
    expand_http_candidate_urls,
    open_resilient_capture,
    parse_video_source,
)


def _sample_jpeg_bytes(val: int = 120) -> bytes:
    img = np.full((240, 320, 3), val, dtype=np.uint8)
    cv2.putText(img, "DROIDCAM_TEST", (30, 120), cv2.FONT_HERSHEY_SIMPLEX, 0.7, (0, 255, 0), 2)
    ok, buf = cv2.imencode(".jpg", img)
    assert ok
    return buf.tobytes()


class _MockDroidCamHandler(http.server.BaseHTTPRequestHandler):
    def do_GET(self) -> None:  # noqa: N802
        if self.path == "/":
            self.send_response(200)
            self.send_header("Content-Type", "text/html")
            self.end_headers()
            self.wfile.write(b"<html><body>DroidCam Web</body></html>")
            return

        if self.path in ("/video", "/mjpegfeed", "/mjpegfeed?640x480"):
            self.send_response(200)
            self.send_header("Content-Type", "multipart/x-mixed-replace; boundary=frame")
            self.end_headers()
            jpg = _sample_jpeg_bytes(140)
            try:
                for _ in range(5):
                    self.wfile.write(
                        b"--frame\r\nContent-Type: image/jpeg\r\nContent-Length: "
                        + str(len(jpg)).encode()
                        + b"\r\n\r\n"
                        + jpg
                        + b"\r\n"
                    )
                    self.wfile.flush()
                    time.sleep(0.02)
            except (BrokenPipeError, ConnectionResetError, OSError):
                pass
            return

        self.send_response(404)
        self.end_headers()

    def log_message(self, format: str, *args: object) -> None:  # noqa: A002
        return


class _ReusableServer(socketserver.ThreadingMixIn, http.server.HTTPServer):
    daemon_threads = True


class TestStreamCapture(unittest.TestCase):
    def test_parse_video_source_normalizes_bare_ip_and_index(self) -> None:
        self.assertEqual(parse_video_source("0"), (0, False))
        self.assertEqual(parse_video_source("2"), (2, False))
        self.assertEqual(parse_video_source("192.168.1.16:4747"), ("http://192.168.1.16:4747", False))
        self.assertEqual(parse_video_source("http://127.0.0.1:4747/video"), ("http://127.0.0.1:4747/video", False))

    def test_expand_http_candidate_urls_for_droidcam_base(self) -> None:
        candidates = expand_http_candidate_urls("http://192.168.1.16:4747")
        self.assertEqual(candidates[0], "http://192.168.1.16:4747/video")
        self.assertIn("http://192.168.1.16:4747/mjpegfeed", candidates)

    def test_mock_droidcam_mjpeg_stream_and_base_url_auto_resolve(self) -> None:
        server = _ReusableServer(("127.0.0.1", 0), _MockDroidCamHandler)
        port = server.server_address[1]
        t = threading.Thread(target=server.serve_forever, daemon=True)
        t.start()
        try:
            # Explicit /video URL via HttpMjpegCapture
            cap = HttpMjpegCapture(f"http://127.0.0.1:{port}/video", timeout_sec=3.0)
            self.assertTrue(cap.isOpened())
            ok, frame = cap.read()
            self.assertTrue(ok)
            self.assertIsNotNone(frame)
            self.assertEqual(frame.shape[:2], (240, 320))
            ok2, frame2 = cap.read()
            self.assertTrue(ok2)
            self.assertIsNotNone(frame2)
            cap.release()

            # Direct open_resilient_capture handles /video MJPEG stream cleanly
            res_cap, is_file, err = open_resilient_capture(f"127.0.0.1:{port}/video", timeout_sec=3.0)
            self.assertIsNone(err)
            self.assertFalse(is_file)
            self.assertIsNotNone(res_cap)
            ok3, frame3 = res_cap.read()
            self.assertTrue(ok3)
            self.assertEqual(frame3.shape[:2], (240, 320))
            res_cap.release()
        finally:
            server.shutdown()
            server.server_close()


if __name__ == "__main__":
    unittest.main()
