# YatraSetu Temple Control — Multi-Temple Crowd, Ticketing & Stampede Prevention

Desktop platform built with **Electron + React + Vite + Tailwind CSS**, **Cloud Firestore (Firebase JS SDK v11+)**, and a **local Python CV Worker (OpenCV + Ultralytics YOLO + OpenVINO + direct ByteTrack + FastAPI/WebSockets)**.

## Strict Per-Temple Data Isolation (`temples/{templeId}`)

Every temple operates on isolated Firestore subcollections and an isolated CV worker scope:
- `temples/{templeId}` (`name`, `code`, `location`, `maxCapacity`, `updatedAt`)
- `temples/{templeId}/cameras/{cameraId}`
- `temples/{templeId}/time_slots/{slotId}`
- `temples/{templeId}/tickets/{ticketId}`
- `temples/{templeId}/crowd_telemetry/live_status`
- `temples/{templeId}/security_alerts/{alertId}`

Switching temples in the header cleanly unsubscribes all prior `onSnapshot` listeners before attaching new ones and switches the Python CV worker scope via `POST /api/temple/sync`.

## Project Structure

```
d:\piligrimage\cctv\
├── firestore.rules                # Per-temple Firestore security rules template
├── ingest.py                      # YatraSetu temple & corridor data seeder
├── main.py                        # Standalone single-camera CV script
├── yolo26n.pt                     # Ultralytics YOLO26n PyTorch weights
├── yolo26n_openvino_model\        # Exported OpenVINO model (fast laptop CPU)
├── python\
│   ├── requirements.txt
│   ├── backend.py                 # FastAPI REST + WebSocket server (per-temple scope)
│   ├── camera_worker.py           # 3-stage Grab -> Predict+ByteTrack -> Smooth Render worker
│   ├── counter_engine.py          # Hysteresis band line-crossing & ROI occupancy logic
│   ├── models_manager.py          # Model discovery & OpenVINO export helper
│   ├── config_store.py            # Settings & profile persistence
│   ├── test_counter_engine.py     # Unit tests
│   └── test_backend_e2e.py        # Live uvicorn + WebSocket E2E tests
└── electron\
    ├── package.json
    ├── main.js                    # Top Menu Bar (Tools -> Configure Cameras...), secondary BrowserWindow, Python lifecycle
    ├── preload.js                 # Context-isolated IPC bridge (window.templeAPI)
    ├── index.html
    └── src\
        ├── App.jsx                # Temple scope manager, throttled Firestore sync, page router
        ├── firebase\
        │   ├── config.js          # Firebase v11+ modular initialization
        │   └── templeService.js   # Strictly temple-scoped Firestore queries & transactions
        ├── components\
        │   ├── CameraCard.jsx
        │   ├── CameraConfigApp.jsx # Dedicated secondary Configure Cameras window
        │   ├── LineCalibrationCanvas.jsx
        │   └── TempleSelectorModal.jsx
        └── pages\
            ├── DashboardPage.jsx
            ├── SlotsTicketsPage.jsx
            ├── SecurityAlertsPage.jsx
            └── CloudSyncLogPage.jsx
```

## Setup Commands

### 1. Python Backend
```powershell
cd d:\piligrimage\cctv
python -m pip install -r python\requirements.txt
```

### 2. Electron Frontend
```powershell
cd d:\piligrimage\cctv\electron
npm install
```

## Running the Application

```powershell
cd d:\piligrimage\cctv\electron
npm start
```

Or run with Vite hot-reload during development:
```powershell
cd d:\piligrimage\cctv\electron
npm run dev
```

- Use **Tools → Configure Cameras...** (`Ctrl+K`) in the top menu bar to open the secondary Camera Configuration window for the active temple.

## Running Tests

```powershell
cd d:\piligrimage\cctv
python -m unittest discover -s python -p "test_*.py" -v
```
