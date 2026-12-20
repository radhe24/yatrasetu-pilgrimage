# Requirement Traceability & Evidence Matrix (`HWA26-3645`)

> **Blind Evaluation Notice:** This file contains no team name, member names, or institution name.
>
> **Phase-2 Architecture Upgrade (R1):** We intentionally evolved **R1** from Phase-1 ESP32 BLE beacons to **Zero-Hardware Edge-AI CCTV (YOLO26n + OpenVINO + ByteTrack) + Cloud Sync**, reusing existing temple CCTV cameras (₹0 new gate hardware, 100% non-smartphone/elderly coverage, directional entry/exit counting at 15.8–16.2 FPS, zero PII).

| Req # | Requirement | Status | Key Code Files & Symbols | Automated Tests | Screenshot / Visual Evidence | Demo Video Timestamp |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **R1** | **Architecture Upgrade: BLE Beacons → Zero-Hardware Edge-AI CCTV** | Upgraded (Cost-Effective Pivot) | `cctv/python/camera_worker.py`, `cctv/python/counter_engine.py`, `cctv/python/stream_capture.py`, `mobile/.../TempleDetailScreen.kt` | `test_counter_engine.py`, `test_stream_capture.py`, `test_backend_e2e.py` | Fig 1: CCTV Edge-AI & Temple Crowd Sync | `[00:00 - 01:00]` |
| **R2** | **Anonymous Crowd Estimation & Wait Time** | Implemented & Verified | `cctv/python/firebase_admin_bridge.py`, `cctv/firestore.rules` (`crowd_telemetry`, `live_crowd`), `mobile/.../LiveCrowdPulseBadge.kt`, `mobile/.../ExploreScreen.kt`, `mobile/.../TempleDetailScreen.kt` | `test_backend_e2e.py::test_temple_isolation_and_fast_stream`, `LocalizationAndRequirementsTest.kt` | Fig 2: Live Crowd Pulse & Wait Time UI | `[01:00 - 02:15]` |
| **R3** | **Pilgrim Services & Help Requests** | Implemented & Verified | `mobile/.../Models.kt` (`HelpRequestRecord`), `mobile/.../CommunityRepository.kt` (`submitHelpRequest`, `observeUserHelpRequests`), `mobile/.../CommunityScreen.kt` (`HelpRequestDialog`), `cctv/electron/src/pages/SecurityAlertsPage.jsx`, `mobile/.../DarshanBookingScreen.kt`, `mobile/.../CheckoutCartScreen.kt` | `CheckoutAndPaymentLogicTest.kt`, `LocalizationAndRequirementsTest.kt` | Fig 3: Pilgrim Help Request & Security Console Sync | `[02:15 - 03:30]` |
| **R4** | **Role-Based Access & Protection of Visitor Presence Data** | Implemented & Verified | `mobile/.../Models.kt` (`RolePermissions`, `UserProfile.role`), `mobile/.../PreferencesManager.kt` (`incognitoModeEnabled`), `mobile/.../ProfileSheet.kt` (Incognito Identity Shield + read-only role badge), `mobile/.../AuthRepository.kt`, `cctv/firestore.rules` (non-PII telemetry rules & role validation) | `LocalizationAndRequirementsTest.kt` (RBAC gating, PII stripping, Incognito masking) | Fig 4: Incognito Identity Shield & Zero-PII Rules | `[03:30 - 04:20]` |
| **R5** | **Telugu & Hindi Support + Elderly Accessibility** | Implemented & Verified | `mobile/.../i18n/AppStrings.kt`, `mobile/.../i18n/AppTranslations.kt`, `mobile/.../theme/Theme.kt` (`LocalIsLargeText`, `1.20x` font scaling), `mobile/.../WelcomeSplashScreen.kt`, `mobile/.../ProfileSheet.kt` (Elderly Mode + Language Picker) | `LocalizationAndRequirementsTest.kt` (`te`, `hi`, `ta` non-blank distinct UI & phrase checks) | Fig 5: Telugu / Hindi UI & Elderly Large Text | `[04:20 - 05:00]` |
| **NFR** | **Performance, Automated Tests & One-Command Setup** | Implemented & Verified | `setup_and_run.ps1`, `cctv/python/test_*.py`, `mobile/app/src/test/java/com/yatrasetu/app/*.kt` | 14/14 Android JUnit tests passed; 10/10 Python unittest passed (15.8–16.2 FPS live stream) | Fig 6: One-Command Setup & Test Output | `[05:00 - 05:30]` |

---

## Verification Command Summary

```powershell
# Run full automated verification (no GUI launch)
.\setup_and_run.ps1 -VerifyOnly
```

- **Android Unit Tests (`app:testDebugUnitTest`):** `14 passed, 0 skipped, 0 failed`
- **CCTV Python Tests (`unittest discover`):** `10 passed, 0 failed, 0 errors`
- **Android APK Build (`app:assembleDebug`):** `BUILD SUCCESSFUL`
