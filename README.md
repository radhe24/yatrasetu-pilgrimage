# YatraSetu — Smart Indian Pilgrimage & Temple Crowd Ecosystem

Multi-pillar smart pilgrimage platform connecting devotees, temple operations, and real-time Edge-AI crowd telemetry via shared Cloud Firestore and AWS Lambda optimization.

## Repository Structure

- `mobile/` — **YatraSetu Android App** (Kotlin + Jetpack Compose + Material 3 + Firebase Auth & Cloud Firestore + AWS Lambda AI Yatra Planner + Direct UPI App Redirects).
- `cctv/` — **Temple Crowd Monitor & Admin Console** (Electron + React + Vite + Tailwind + FastAPI + Ultralytics YOLO / OpenVINO + ByteTrack + Cloud Firestore sync).

## Branches

- `main` — Stable integrated codebase across both pillars.
- `develop` — Active integration branch.
- `feature/android-app` — Android app development branch (`mobile/`).
- `feature/cctv-edge-ai` — Edge-AI crowd monitoring & Electron console branch (`cctv/`).

## Quick Start

### Android App (`mobile/`)
1. Open `mobile/` in Android Studio (AGP / Kotlin + Compose BOM).
2. Ensure `mobile/app/google-services.json` is configured for your Firebase project.
3. Build debug APK:
   ```powershell
   cd mobile
   .\gradlew.bat app:assembleDebug
   ```

### Edge-AI CCTV & Admin Console (`cctv/`)
1. Place your Firebase Admin key at `cctv/serviceAccountKey.json` (excluded from Git).
2. Install Python dependencies and Electron packages:
   ```powershell
   cd cctv
   python -m pip install -r python\requirements.txt
   cd electron
   npm install
   npm start
   ```
