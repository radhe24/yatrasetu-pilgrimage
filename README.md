# Pilgrim (YatraSetu) — Smart Pilgrimage, Crowd Intelligence & Temple Operations Ecosystem

> **Submission Team Code:** `HWA26-3645`
> **Public GitHub Repository:** https://github.com/radhe24/yatrasetu-pilgrimage (Tag: `phase2-final`)

Pilgrim is an end-to-end smart pilgrimage and temple crowd management platform combining an **Android Mobile App** (Kotlin + Jetpack Compose), an **Edge-AI CCTV Crowd Analytics Engine** (Python + FastAPI + Ultralytics YOLO26n / OpenVINO + ByteTrack), a **Temple Admin Desktop Console** (Electron + React + Vite), **Cloud Firestore** real-time sync, and an **AWS Lambda AI Yatra Route Optimizer**.

---

## Evaluator Notice — Phase-2 Upgrade: BLE Beacons (R1) → Zero-Hardware Edge-AI CCTV

> **Why we upgraded from BLE Beacons to Edge-AI CCTV:** Our Phase-1 deck proposed ESP32 BLE beacons (R1). During Phase-2 real-temple implementation, we replaced ESP32 BLE hardware with **Zero-Hardware Edge-AI CCTV Analytics (Ultralytics YOLO26n + OpenVINO + ByteTrack)** connected to Cloud Firestore and our Android App. This achieves the exact Phase-2 goal—*real-temple crowd estimation, proximity context, and visitor flow guidance*—at **₹0 additional gate hardware cost**, **zero battery/field maintenance**, **100% inclusivity for non-smartphone/elderly pilgrims**, and **strict zero-PII RAM-only processing**.

| Criterion | Phase-1: ESP32 BLE Beacons | Phase-2: Edge-AI CCTV (Implemented) |
| :--- | :--- | :--- |
| **Hardware Cost** | High CAPEX: ₹500–₹800 per beacon × 20–100+ temple zones + enclosures & wiring | **₹0 new gate hardware** — reuses existing temple IP/CCTV cameras (or any phone via DroidCam/RTSP) |
| **Maintenance** | Frequent battery/power failures, weather damage, beacon tampering | **Zero field maintenance** — runs centrally on temple control room PC with OpenVINO CPU acceleration |
| **Pilgrim Inclusion** | Requires visitors to keep Bluetooth ON, grant Nearby Devices permission, & carry smartphones | **100% inclusive** — counts and protects crowd flow for elderly pilgrims & non-smartphone visitors alike |
| **Crowd & Wait-Time Accuracy** | RSSI proximity only (noisy in dense crowds, cannot measure queue velocity or entry/exit direction) | **Directional line-crossing & ROI occupancy** via YOLO26n + ByteTrack (`totalEntries`, `totalExits`, `currentlyInside`, `waitMins`) |
| **Privacy** | Risks MAC/UUID device tracking | **Strict Zero-PII telemetry** — frames are processed in RAM; only aggregate counts leave the edge node |

---

## System Architecture

```text
+----------------------------------+        HTTPS / Firestore SDK        +-----------------------------------+
|      Pilgrim Android App         | <---------------------------------> |          Cloud Firestore          |
|  Kotlin · Jetpack Compose · M3   |                                     |  - temples / slots / bookings     |
|  - Live Crowd & Wait Times (R2)  |                                     |  - live_crowd / crowd_telemetry   |
|  - Help Requests & Bookings (R3) |                                     |  - help_requests & security_alerts|
|  - Incognito Shield & RBAC (R4)  |                                     |  - users (role: PILGRIM | ADMIN)  |
|  - te / hi / ta + 1.2x UI (R5)   |                                     +-----------------------------------+
+----------------------------------+                                                       ^
                 |                                                                         |
                 | HTTPS POST (Plan / Reroute)                                             | Firebase Admin SDK
                 v                                                                         |
+----------------------------------+                                     +-----------------------------------+
|   AWS Lambda Yatra Optimizer     |                                     |   Temple Admin Console & Edge AI  |
|  Multi-day route & budget engine |                                     |  Electron + React + FastAPI       |
+----------------------------------+                                     |  YOLO26n (OpenVINO) + ByteTrack   |
                                                                         |  - Directional Entry/Exit Counts  |
                                                                         |  - Live Help & Alert Dispatch     |
                                                                         +-----------------------------------+
```

---

## Repository Structure

- `mobile/` — **Pilgrim Android App** (Kotlin, Jetpack Compose, Material 3, Firebase Auth & Firestore, DataStore, Google Maps Compose, UPI Direct Redirects).
- `cctv/` — **Edge-AI Crowd Engine & Temple Admin Console**:
  - `cctv/python/` — FastAPI + WebSocket server, `camera_worker.py`, `counter_engine.py`, `stream_capture.py`, `firebase_admin_bridge.py`, and unit/E2E tests.
  - `cctv/electron/` — Electron + React + Vite + Tailwind desktop dashboard (`DashboardPage.jsx`, `SecurityAlertsPage.jsx`, `SlotsTicketsPage.jsx`, `CameraConfigApp.jsx`).
  - `cctv/firestore.rules` — Hardened RBAC and Zero-PII Firestore security rules.
- `setup_and_run.ps1` — One-command automated dependency install, test runner, build verifier, and launcher.
- `EVIDENCE.md` — Requirement-to-code, test, screenshot, and demo-video traceability matrix.

---

## Environment Variables & Credentials

1. **Android App (`mobile/`):**
   - `mobile/app/google-services.json` — Firebase project configuration (excluded from submission ZIP).
   - `MAPS_API_KEY` (optional in `mobile/local.properties`) — Google Maps SDK key for interactive route map rendering.
   - `LAMBDA_ENDPOINT_URL` — Configurable in-app via Profile or `AppConfig.kt` for AWS Lambda AI Yatra Planner.
2. **CCTV Edge-AI & Admin Console (`cctv/`):**
   - `cctv/serviceAccountKey.json` (or `GOOGLE_APPLICATION_CREDENTIALS` env var) — Firebase Admin SDK key for Firestore telemetry sync (excluded from Git/ZIP).
   - `CCTV_BACKEND_PORT` (optional) — FastAPI & WebSocket backend port (auto-managed by the Electron launcher).

---

## One-Command Setup & Run

Run the entire verification suite (Python dependencies + Electron packages + Python tests + Electron Vite build + Android unit tests & debug APK) with one command from the repository root:

```powershell
# Full setup, verification tests, builds, and launch CCTV Temple Admin Console:
.\setup_and_run.ps1

# Verification & build only (no GUI launch):
.\setup_and_run.ps1 -VerifyOnly
```

### Manual Run Steps

#### 1. Edge-AI CCTV & Temple Admin Console (`cctv/`)
```powershell
python -m pip install -r cctv\python\requirements.txt
cd cctv\electron
npm install
npm run dev
```

#### 2. Android App (`mobile/`)
```powershell
cd mobile
.\gradlew.bat app:assembleDebug
```
Install `mobile\app\build\outputs\apk\debug\app-debug.apk` on an Android device or emulator (API 26+).

---

## Automated Test Commands

```powershell
# 1. Android Unit Tests (Localization, RBAC, Privacy Sanitization, Checkout & Planner):
cd mobile
.\gradlew.bat app:testDebugUnitTest --console=plain

# 2. Edge-AI CCTV Python Unit & End-to-End Tests (OpenVINO, ByteTrack, Stream Capture, Temple Isolation):
python -m unittest discover -s cctv\python -p "test_*.py" -v

# 3. Electron Admin Console Production Bundle Check:
cd cctv\electron
npm run build
```

### Verified Test Results
- **Android Unit Tests (`app:testDebugUnitTest`):** `14 passed, 0 skipped, 0 failed` (`app:assembleDebug` successful)
- **CCTV Python Automated Tests (`unittest discover`):** `10 passed, 0 failed, 0 errors` (OpenVINO live stream: `15.9–16.3 FPS`)
- **Electron Vite Build (`npm run build`):** `69 modules transformed` (`BUILD SUCCESSFUL`)
