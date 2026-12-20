# Requirement Traceability & Evidence Matrix (`HWA26-3645`)

> **Blind Evaluation Notice:** This file contains no team name, member names, or institution name.
>
> **Public GitHub Repository:** https://github.com/radhe24/yatrasetu-pilgrimage (Tag: `phase2-final`)
>
> **Phase-2 Architecture Upgrade (R1):** We intentionally evolved **R1** from Phase-1 ESP32 BLE beacons to **Zero-Hardware Edge-AI CCTV (YOLO26n + OpenVINO + ByteTrack) + Cloud Sync**, reusing existing temple CCTV cameras (`₹0` new gate hardware, 100% non-smartphone/elderly coverage, directional entry/exit counting at `15.9–16.3 FPS`, zero PII).

| Req # | Requirement | Status | Key Code Files & Symbols | Automated Tests | Screenshot / Visual Evidence | Demo Video Timestamp |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **R1** | **Architecture Upgrade: BLE Beacons → Zero-Hardware Edge-AI CCTV** | Upgraded (Cost-Effective Pivot) | `cctv/python/camera_worker.py`, `cctv/python/counter_engine.py`, `cctv/python/stream_capture.py`, `cctv/electron/src/components/CameraConfigApp.jsx`, `cctv/electron/src/components/CameraCard.jsx` | `test_counter_engine.py`, `test_stream_capture.py`, `test_backend_e2e.py` (`15.9–16.3 FPS`) | `01_home_explore_en.png` (Fig 1 in `HWA26-3645_docs.pdf`) | `[00:00 - 00:55]` |
| **R2** | **Anonymous Crowd Estimation & Wait Time** | Implemented & Verified | `cctv/python/firebase_admin_bridge.py`, `cctv/firestore.rules` (`crowd_telemetry`, `live_crowd`), `mobile/.../LiveCrowdPulseBadge.kt`, `mobile/.../ExploreScreen.kt`, `mobile/.../TempleDetailScreen.kt` | `test_backend_e2e.py::test_temple_isolation_and_fast_stream`, `LocalizationAndRequirementsTest.kt` | `02_live_crowd_wait_time_r2.png` (Fig 2 in `HWA26-3645_docs.pdf`) | `[00:55 - 01:45]` |
| **R3** | **Pilgrim Services & Help Requests** | Implemented & Verified | `mobile/.../Models.kt` (`HelpRequestRecord`), `mobile/.../CommunityRepository.kt` (`submitHelpRequest`, `observeUserHelpRequests`), `mobile/.../CommunityScreen.kt` (`HelpRequestDialog`), `cctv/electron/src/pages/SecurityAlertsPage.jsx`, `cctv/electron/src/pages/DashboardPage.jsx`, `mobile/.../DarshanBookingScreen.kt`, `mobile/.../CheckoutCartScreen.kt` | `CheckoutAndPaymentLogicTest.kt` (6/6), `LocalizationAndRequirementsTest.kt` (3/3) | `03_help_requests_hindi_r3_r5.png` (Fig 4 in `HWA26-3645_docs.pdf`) | `[01:45 - 02:45]` |
| **R4** | **Role-Based Access & Protection of Visitor Presence Data** | Implemented & Verified | `mobile/.../Models.kt` (`RolePermissions`, `UserProfile.role`), `mobile/.../PreferencesManager.kt` (`incognitoModeEnabled`), `mobile/.../ProfileSheet.kt` (Incognito Identity Shield + read-only role badge, no client role switch), `mobile/.../AuthRepository.kt`, `cctv/firestore.rules` (non-PII telemetry rules & role validation) | `LocalizationAndRequirementsTest.kt` (RBAC gating, PII stripping, Incognito masking) | `04_incognito_shield_rbac_r4.png` (Fig 3 in `HWA26-3645_docs.pdf`) | `[02:45 - 03:35]` |
| **R5** | **Telugu & Hindi Support + Elderly Accessibility** | Implemented & Verified | `mobile/.../i18n/AppStrings.kt`, `mobile/.../i18n/AppTranslations.kt`, `mobile/.../theme/Theme.kt` (`LocalIsLargeText`, `1.20x` font scaling), `mobile/.../WelcomeSplashScreen.kt`, `mobile/.../ProfileSheet.kt` (Elderly Mode + Language Picker) | `LocalizationAndRequirementsTest.kt` (`te`, `hi`, `ta` non-blank distinct UI & phrase checks) | `05_telugu_elderly_mode_r5.png` (Fig 5 in `HWA26-3645_docs.pdf`) | `[03:35 - 04:20]` |
| **NFR** | **Performance, Automated Tests & One-Command Setup** | Implemented & Verified | `setup_and_run.ps1`, `cctv/python/test_*.py`, `mobile/app/src/test/java/com/yatrasetu/app/*.kt` | 14/14 Android JUnit tests passed; 10/10 Python unittest passed (`15.9–16.3 FPS`); Electron Vite build passed | Test table & metrics in `HWA26-3645_docs.pdf` Sec 6 | `[04:20 - 05:00]` |

---

## Verification Command Summary

```powershell
# Run full automated verification (no GUI launch)
.\setup_and_run.ps1 -VerifyOnly
```

- **Android Unit Tests (`app:testDebugUnitTest`):** `14 passed, 0 skipped, 0 failed` (`LocalizationAndRequirementsTest`: 3, `CheckoutAndPaymentLogicTest`: 6, `PlannerRouteAndAwsPayloadTest`: 4, `ExampleUnitTest`: 1)
- **CCTV Python Tests (`unittest discover`):** `10 passed, 0 failed, 0 errors` (`test_backend_e2e.py`: 1 at `15.9–16.3 FPS`, `test_counter_engine.py`: 6, `test_stream_capture.py`: 3)
- **Electron Vite Build (`npm run build`):** `69 modules transformed` (`BUILD SUCCESSFUL`)
- **Android APK Build (`app:assembleDebug`):** `BUILD SUCCESSFUL`
