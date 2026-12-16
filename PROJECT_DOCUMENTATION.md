# Pilgrim (YatraSetu) & Temple Crowd Sentinel — Complete Zero-to-Expert Guide & Code Encyclopaedia

**Project Root Workspace:** `D:\piligrimage`  
**Firebase Cloud Project:** `piligrimage-b1e49`  
**Android Application ID:** `com.example.piligrimage` (`Pilgrim`)  
**AWS Route Optimizer Endpoint:** `https://88yhba6bgl.execute-api.ap-southeast-2.amazonaws.com/default/piligrim`  
**Verified UPI Payee Recipient:** `+91 9381254685` (`9381254685@ybl`)  

---

## How to Use This Complete Guide

This manual is structured so **two very different readers** both get complete clarity from cover to cover:

> [!TIP]
> **Two Layers on Every Topic:**
> 1. **Simple Picture ("Like a Story"):** Everyday analogies (LEGO bricks, magic whiteboards, toll-gate lines, shopping baskets, sealed bank slips) explaining *what* a piece is, *why* we chose it, and *how* it helps families and temple guards.
> 2. **Full Engineering Reference:** Exact file paths, Kotlin/Python/React symbol names, Firestore collections and document JSON shapes, state-machine transition tables, UPI `ActivityResult` verification rules, FastAPI routes, security rules, automated unit tests, and terminal runbooks.

---

## Table of Contents

1. [Chapter 1 — What Is Pilgrim? (Explained Simply Like a Story!)](#chapter-1--what-is-pilgrim-explained-simply-like-a-story)
2. [Chapter 2 — Big-Picture System Architecture & Live Data Flow](#chapter-2--big-picture-system-architecture--live-data-flow)
3. [Chapter 3 — Every Technology Used & WHY We Chose It](#chapter-3--every-technology-used--why-we-chose-it)
4. [Chapter 4 — Step-by-Step User Journeys (First Install to Temple Gate)](#chapter-4--step-by-step-user-journeys-first-install-to-temple-gate)
5. [Chapter 5 — Cloud Firestore Data Dictionary, JSON Examples & Security Rules](#chapter-5--cloud-firestore-data-dictionary-json-examples--security-rules)
6. [Chapter 6 — AWS Lambda Trip Optimizer & Offline Backup Engine](#chapter-6--aws-lambda-trip-optimizer--offline-backup-engine)
7. [Chapter 7 — Mobile App (`mobile/`): Build System, Manifest, Entry, DI, Theme & 48 Icons](#chapter-7--mobile-app-mobile-build-system-manifest-entry-di-theme--48-icons)
8. [Chapter 8 — Mobile App (`mobile/`): Domain Models & Local Storage](#chapter-8--mobile-app-mobile-domain-models--local-storage)
9. [Chapter 9 — Mobile App (`mobile/`): Cloud Repositories & Starter Seeder](#chapter-9--mobile-app-mobile-cloud-repositories--starter-seeder)
10. [Chapter 10 — Mobile App (`mobile/`): Navigation Graph & All 8 Reusable UI Components](#chapter-10--mobile-app-mobile-navigation-graph--all-8-reusable-ui-components)
11. [Chapter 11 — Mobile App (`mobile/`): Onboarding, Google Auth, Profile, Explore & Community](#chapter-11--mobile-app-mobile-onboarding-google-auth-profile-explore--community)
12. [Chapter 12 — Mobile App (`mobile/`): Services, Cart, Strict UPI Checkout, Draggable Planner & Trips](#chapter-12--mobile-app-mobile-services-cart-strict-upi-checkout-draggable-planner--trips)
13. [Chapter 13 — Edge-AI CCTV (`cctv/`): Python Computer Vision, Hysteresis & OpenVINO](#chapter-13--edge-ai-cctv-cctv-python-computer-vision-hysteresis--openvino)
14. [Chapter 14 — CCTV Server (`cctv/python/`): FastAPI REST, Binary WebSockets & Admin Bridge](#chapter-14--cctv-server-cctvpython-fastapi-rest-binary-websockets--admin-bridge)
15. [Chapter 15 — Temple Control Console (`cctv/electron/`): Desktop Shell, Service & React UI](#chapter-15--temple-control-console-cctvelectron-desktop-shell-service--react-ui)
16. [Chapter 16 — Automated Tests & Complete Setup Runbook](#chapter-16--automated-tests--complete-setup-runbook)
17. [Chapter 17 — Troubleshooting Guide, Secret Hygiene & Complete Repository Index](#chapter-17--troubleshooting-secret-hygiene--complete-repository-index)
18. [Chapter 18 — Beginner's Visual Glossary & Everyday Code Analogies](#chapter-18--beginners-visual-glossary--everyday-code-analogies)
19. [Chapter 19 — Mobile App Screen-by-Screen UI Blueprints & State Contracts](#chapter-19--mobile-app-screen-by-screen-ui-blueprints--state-contracts)
20. [Chapter 20 — Complete File-by-File Code Encyclopaedia: Mobile (`mobile/`)](#chapter-20--complete-file-by-file-code-encyclopaedia-mobile-core-data--ui-mobile)
21. [Chapter 21 — Complete File-by-File Code Encyclopaedia: CCTV & Electron (`cctv/`)](#chapter-21--complete-file-by-file-code-encyclopaedia-cctv-ai-fastapi--electron-cctv)
22. [Chapter 22 — Production Security Audit, Concurrency Safeguards & Test Verification Matrix](#chapter-22--production-security-audit-concurrency-safeguards--test-verification-matrix)
23. [Chapter 23 — Deep Module Blueprints: Mobile Data Layer & Repositories (`mobile/data/`)](#chapter-23--deep-module-blueprints-mobile-data-layer--repositories-mobiledata)
24. [Chapter 24 — Deep Module Blueprints: Mobile Screens, Checkout & Components (`mobile/ui/`)](#chapter-24--deep-module-blueprints-mobile-screens-checkout--components-mobileui)
25. [Chapter 25 — Deep Module Blueprints: CCTV Python AI Engine & FastAPI (`cctv/python/`)](#chapter-25--deep-module-blueprints-cctv-python-ai-engine--fastapi-cctvpython)
26. [Chapter 26 — Deep Module Blueprints: Electron VMS Console & Dual-Mode Service (`cctv/electron/`)](#chapter-26--deep-module-blueprints-electron-vms-console--dual-mode-service-cctvelectron)
27. [Chapter 27 — Deep Engineering Mechanics: Formulas, Gestures, QR Matrix & Forecaster Math](#chapter-27--deep-engineering-mechanics-formulas-gestures-qr-matrix--forecaster-math)
28. [Chapter 28 — Complete Visual Icon & Asset Catalogue (`48 Mobile + 12 CCTV Assets`)](#chapter-28--complete-visual-icon--asset-catalogue-48-mobile--12-cctv-assets)
29. [Chapter 29 — Real-World Scenario Playbooks (Pilgrim Family & Control Room Operator)](#chapter-29--real-world-scenario-playbooks-pilgrim-family--control-room-operator)
30. [Chapter 30 — Developer Extension Recipes (How to Safely Add New Shrines, Services & AI Rules)](#chapter-30--developer-extension-recipes-how-to-safely-add-new-shrines-services--ai-rules)
31. [Chapter 31 — Complete Kotlin Method & Symbol Reference Across Repositories & ViewModels](#chapter-31--complete-kotlin-method--symbol-reference-across-repositories--viewmodels)
32. [Chapter 32 — Mobile XML Resources, Adaptive Launcher Icons & R8 Release Optimization](#chapter-32--mobile-xml-resources-adaptive-launcher-icons--r8-release-optimization)
33. [Chapter 33 — Production Deployment, Physical Device Verification & Firebase Operations Guide](#chapter-33--production-deployment-physical-device-verification--firebase-operations-guide)
34. [Chapter 34 — Line-by-Line Transaction Walkthroughs (UPI Verification, Google Sync & Live Video Loop)](#chapter-34--line-by-line-transaction-walkthroughs-upi-verification-google-sync--live-video-loop)
35. [Chapter 35 — Physical Temple Rollout Handbook (CCTV Placement, Hardware Sizing & Localization)](#chapter-35--physical-temple-rollout-handbook-cctv-placement-hardware-sizing--localization)
36. [Chapter 36 — Complete Reviewer & Viva FAQ (Common Architectural Questions Answered Clearly)](#chapter-36--complete-reviewer--viva-faq-common-architectural-questions-answered-clearly)
37. [Chapter 37 — Master Quick-Reference Cheat Sheet (Endpoints, Firestore Paths & Key Constants)](#chapter-37--master-quick-reference-cheat-sheet-endpoints-firestore-paths--key-constants)

---

## Chapter 1 — What Is Pilgrim? (Explained Simply Like a Story!)

### 1.1 The Everyday Family Problem We Solve

Imagine your family — Grandma, Grandpa, Mom, Dad, and you — planning a big pilgrimage across India to visit sacred shrines like **Tirupati**, **Kashi Vishwanath**, **Ayodhya Ram Mandir**, **Amritsar Golden Temple**, **Vaishno Devi**, or **Madurai Meenakshi**.

Without **Pilgrim**, every family runs into four stressful problems:

1. **Too Many Different Booking Apps:** You need one app for trains, another for buses or flights, a third app for hotels or trust dharamshalas, a fourth app for local autos or cabs, and a separate website for temple Darshan entry slots. Keeping track of PNR codes, hotel check-in PINs, and Darshan gate passes becomes exhausting.
2. **Guessing Temple Crowds Blindly:** Families travel hundreds of kilometres only to stand for 4 hours in a crowded queue under the hot sun — extremely tiring for seniors and young kids.
3. **Stiff Travel Schedules That Break Easily:** Traditional trip planners print a rigid list you cannot easily reshape. If Grandma needs rest at a dharamshala before evening Darshan, you want to grab stops with your finger and reorder them in seconds.
4. **Temple Security Rooms Disconnected From Devotees:** Temple control rooms watch plain CCTV screens without automatic AI headcounts or a live digital bridge telling mobile users when Darshan slots are filling fast or closed.

### 1.2 Meet Pilgrim's Three Connected Helpers

**Pilgrim** connects **three friendly helpers** working together continuously:

#### Helper #1 — The Pilgrim Phone App (`mobile/`)
Think of this like a **kind, organized pocket travel buddy**. Inside one clean white app, users can check real-time temple crowd wait times, tap dates to inspect expected crowd patterns, drag stops up and down to build a custom family trip, book Darshan slots, trains, buses, flights, stays, and local rides, collect everything into **one Shopping Cart**, pay through real **PhonePe, Google Pay, Paytm, or BHIM** apps (verified strictly before issuing tickets!), and hold all active QR passes in one vault.

#### Helper #2 — The Temple CCTV Smart Eye & Guard Computer (`cctv/`)
Think of this like a **wise invisible gatekeeper** sitting inside the temple office. Lightweight AI watches CCTV streams, spots anonymous person boxes (`class 0 = person`) **without ever storing private facial identities**, draws two invisible doorway lines (`L1` and `L2`) to count people stepping inside and outside smoothly, alerts security guards before halls reach dangerous density, and gives operators a live screen to create or close Darshan slots and scan mobile tickets.

#### Helper #3 — The Magic Cloud Whiteboard (`Cloud Firestore` + `AWS Lambda`)
Think of **Cloud Firestore** like a **giant shared whiteboard in the sky**. Whenever a temple guard sets `"Morning Slot Capacity = 200"` or `"Status = Closed"` on the desktop console, every Pilgrim phone sees it immediately. Whenever a family pays via UPI for 4 Darshan passes on Android, the temple console immediately adds `+4` booked seats to that slot and displays the new `mobile-app` ticket! And when families ask for a multi-temple route, **AWS Lambda** crunches city order and travel legs in the cloud.

---

## Chapter 2 — Big-Picture System Architecture & Live Data Flow

### 2.1 How All Three Pillars Communicate Live

```mermaid
flowchart LR
    subgraph Temple["Pillar 2: Temple Control Room (cctv/)"]
        CAM["RTSP / USB / DroidCam Video"] --> PY["Python FastAPI + OpenVINO YOLO26n + ByteTrack"]
        PY -->|"Binary WS (JSON + JPEG Frames)"| VMS["Electron + React Temple VMS Console"]
        PY -->|"Firebase Admin SDK Bridge"| FS
    end

    subgraph Cloud["Pillar 3: Cloud Backbone"]
        FS[("Cloud Firestore\npiligrimage-b1e49")]
        AWS["AWS Lambda AI\n(/default/piligrim)"]
        SEED["Data Loaders\n(cctv/ingest.py & FirestoreSeeder.kt)"]
        SEED -->|"Temples, Trains, OSM Stays, Live Crowd"| FS
    end

    subgraph Mobile["Pillar 1: Pilgrim's Android Phone (mobile/)"]
        APP["Pilgrim Android App\n(Jetpack Compose + Material 3)"]
        APP <-->|"Live Slots, Tickets, Cart, Trips, Crowd"| FS
        APP <-->|"Multi-Day Route Optimization"| AWS
        APP -->|"Strict ActivityResult UPI Redirect"| UPI["PhonePe / GPay / Paytm / BHIM"]
    end

    VMS <-->|"Real-Time Slots, Mobile Tickets & Alerts"| FS
```

### 2.2 Key Architectural Trade-Offs & Design Decisions

| Engineering Area | Chosen Design Pattern | Why This Pattern Was Chosen Over Alternatives |
|---|---|---|
| **Mobile UI & State** | Single-Activity (`MainActivity`) + Jetpack Compose + Manual `AppContainer` DI + `StateFlow` ViewModels | Avoids Dagger/Hilt annotation-processing build overhead, keeps dependency graphs explicit in one file, and eliminates manual screen refresh triggers. |
| **Responsive & Accessible UI** | Pure White (`#FFFFFF`) background + Jewel palette + `FlowRow` + `Modifier.weight(1f)` + `1.14×` Senior Text mode | Prevents buttons and labels from clipping on compact `320–360dp` phones, provides outdoor sunlight contrast, and gives elders generous tap targets. |
| **Strict UPI Verification Gate** | 4-Step Checkout (`Cart -> Details -> 05:00 Pay -> Done`) launched **without** `FLAG_ACTIVITY_NEW_TASK` via `ActivityResultContracts.StartActivityForResult` | Guarantees genuine round-trip bank status verification from PhonePe/GPay/Paytm/BHIM; tickets and QR matrices stay locked (`UNPAID_PENDING`) unless verified `SUCCESS`. |
| **Offline-First Resilience** | Firestore `100 MB` persistent disk cache + DataStore local caches + deterministic offline fallback itinerary generator | Ensures QR tickets, cached community alerts, and itinerary planning keep functioning inside thick stone temple corridors with zero mobile signal. |
| **Decoupled 3-Thread CCTV AI** | Separate Frame Grabber Thread, Strided Inference Thread (`YOLO26n/OpenVINO` + direct `BYTETracker`), and 18 FPS Render Thread | Prevents AI inference latency on standard office CPUs from causing choppy CCTV video playback for security guards. |
| **Dual-Mode Firestore Access** | Web Firestore SDK with seamless automatic fallback to Python `FirebaseAdminBridge` REST (`/api/fs/*`) | Keeps the desktop VMS console operating smoothly whether client security rules permit direct web writes or require Admin SDK authentication. |

---

## Chapter 3 — Every Technology Used & WHY We Chose It

This chapter explains **every programming language, SDK, framework, AI model, and cloud service** across `mobile/` and `cctv/` — comparing each choice against real-world alternatives.

### 3.1 Mobile Application Technologies (`D:\piligrimage\mobile\`)

#### 1. Kotlin (`2.5.0`)
- **Simple Picture:** Think of Kotlin as clean, modern instructions written for Android phones with an automatic safety guard catching blank-box (`null`) bugs before the app ever reaches a phone.
- **Why Kotlin Instead of Legacy Java or JavaScript Bridges:**
  - *Null Safety at Compile Time:* Forces explicit handling of missing fields (e.g., optional phone numbers or empty Firestore snapshots), eliminating common Java crashes.
  - *Concise Models & Computed Helpers:* All 15+ data models (`Models.kt`) express domain rules (`BookingRecord.isQrUnlocked`, `TempleTimeSlot.remainingSeats`) cleanly without getter/setter bloat.
  - *Native System Integration:* Direct, zero-overhead access to `androidx.credentials` Google Sign-In and `ActivityResultContracts` UPI bank callbacks.

#### 2. Jetpack Compose (`BOM 2026.02.01`) & Material Design 3
- **Simple Picture:** Old Android apps built screens out of separate paper-like XML files wired slowly with `findViewById`. Compose builds interfaces out of **smart digital LEGO bricks** (`Column`, `Row`, `Surface`, `Button`, `Text`, `FlowRow`). Whenever live Firestore data updates, only the LEGO brick showing that data updates automatically!
- **Why Compose + Material 3:**
  - Eliminates XML-to-Kotlin state mismatch bugs cleanly.
  - Simplifies interactive gestures (vertical drag-to-reorder legs on `SmartItineraryScreen`), responsive button wrapping (`FlowRow` on `MyTripsScreen`), custom matrix QR drawing on `Canvas`, Dark/Light palettes, and dynamic `1.14×` Senior Large Text scaling.

#### 3. Gradle Kotlin DSL & Version Catalog (`AGP 9.5.3`, `libs.versions.toml`)
- **Simple Picture:** Gradle is our **master kitchen chef**. It reads one central recipe list (`libs.versions.toml`), fetches exact compatible versions of Jetpack, Firebase, Retrofit, and Coil, executes unit tests, and packages the `.apk`.
- **Why Version Catalogs (`libs.versions.toml`):** Keeps all library coordinates and versions in one shared file so dependencies never drift out of sync.

#### 4. Kotlin Coroutines & `StateFlow` / `Flow`
- **Simple Picture:** **Coroutines** are background helpers handling slow network or disk tasks so button taps stay instant. **`StateFlow`** acts like a live intercom announcing updated data continuously to screens.
- **Why Coroutines + `StateFlow`:** Prevents UI freezes (ANRs) and allows repositories to combine multiple streams cleanly (`combine(firestoreFlow, localCacheFlow, optimisticStateFlow)`).

#### 5. Jetpack Navigation Compose (`2.9.0`)
- **Simple Picture:** The **traffic director** inside Pilgrim remembering which room (`Explore`, `Services`, `TempleDetail`, `CheckoutCart`, `MyTrips`) you opened and managing the Back stack cleanly.
- **Why Single-Activity Compose Navigation:** Removes multi-Activity launch flicker, supports type-safe parameters (`templeId`, `serviceCode`), and manages bottom navigation bar visibility cleanly inside `YatraMainShell`.

#### 6. Jetpack DataStore Preferences (`1.1.7`)
- **Simple Picture:** A **tiny locked sticky-note diary** on your phone remembering whether you completed the intro guide slides (`hasCompletedOnboarding`), selected Hindi/Telugu/Tamil/English, enabled Dark Mode, or saved offline items in your Cart.
- **Why DataStore Instead of `SharedPreferences`:** Asynchronous coroutine Flows that never stall the UI thread or corrupt preference files.

#### 7. Firebase Auth + Android Credential Manager & Google Identity (`credentials:1.6.0`, `googleid:1.2.1`)
- **Simple Picture:** Instead of memorizing yet another password, tapping **"Continue with Google"** pops open Android's native account sheet, verifies identity cryptographically, and loads your **photo URL, name, email, and phone number** directly into Pilgrim!
- **Why Credential Manager:** Replaces deprecated `GoogleSignInClient` with Google's official modern Jetpack Identity API (`GetSignInWithGoogleOption` + `GetGoogleIdOption` fallback).

#### 8. Cloud Firestore (`firebase-firestore` via `firebase-bom:35.2.0`)
- **Simple Picture:** A **magic whiteboard in the sky**. Both temple computers and pilgrim phones write and read from the same whiteboard live — AND Android keeps a **`100 MB` offline copy** (`AppConfig.kt`) so your passes stay viewable even without signal!
- **Why Cloud Firestore:** Instant push updates via `addSnapshotListener`, multi-document atomic transactions for slot bookings (`syncTempleDarshanTicketToDb`), and zero-config offline persistence.

#### 9. Retrofit (`2.11.0`) + OkHttp (`4.12.0`) + Gson (`2.11.0`)
- **Simple Picture:** **Gson** turns Kotlin objects into JSON letters, **Retrofit** fills the web envelope, and **OkHttp** sends them over HTTPS (`20s` timeout) to AWS Lambda to calculate multi-day routes.

#### 10. Coil (`coil-compose:2.7.0`) & Custom Bitmap Asset Loader (`PilgrimAssetIcon.kt`)
- **Simple Picture:** **Coil** smoothly loads shrine photography and Google profile pictures with automatic memory management, while **`PilgrimAssetIcon`** decodes **48 full-color custom icons** directly from `assets/icons/` using an in-memory bitmap cache.

#### 11. UPI `ActivityResultContracts.StartActivityForResult`
- **Simple Picture:** Hands an official bank request (`upi://pay?pa=9381254685@ybl&...`) straight to PhonePe / Google Pay / Paytm / BHIM, **waits for the signed result**, and unlocks tickets **only** if payment is confirmed `SUCCESS`!

#### 12. JUnit 4 (`junit:4.13.2`)
- **Simple Picture:** Our **strict robot tester** validating 3% taxes, 5-minute timers, closed-slot blocks, QR locks, and strict UPI cancellation/failure rejection automatically after every edit.

---

### 3.2 Temple CCTV & Control Room Technologies (`D:\piligrimage\cctv\`)

#### 1. Python (`3.10+`)
- **Simple Picture:** The world's favorite clear language for computer vision AI and lightweight server automation.
- **Role:** Runs camera frame readers, `YOLO26n`/`OpenVINO` inference, hysteresis counting, Firestore seeding (`ingest.py`), and the local FastAPI control server (`backend.py`).

#### 2. Ultralytics `YOLO26n`
- **Simple Picture:** A rapid **AI "person spotter"** scanning every camera frame to find people (`class 0 = person`), ignoring pillars, walls, and static furniture.
- **Why Nano (`yolo26n`):** Tiny parameter count enables real-time counting on regular temple laptops without expensive server GPUs.

#### 3. Intel OpenVINO IR (`openvino>=2024.6.0`)
- **Simple Picture:** A **CPU turbocharger** translating `.pt` AI brain weights into optimized Intel processor instructions (`yolo26n.xml` + `.bin`).
- **Why OpenVINO:** Accelerates CPU inference speeds roughly **2×–3×** compared to raw PyTorch weights on Intel PCs.

#### 4. `BYTETracker` (Direct Object Association)
- **Simple Picture:** Sticks a temporary tracking tag (`#1`, `#2`, `#3`) onto each person across consecutive video frames so someone pausing briefly doesn't get counted repeatedly!
- **Why Direct `BYTETracker`:** Invoking `model.predict()` + direct `BYTETracker` bypasses unnecessary drone-style camera-shake optical flow compensation (`BoT-SORT`), dramatically lowering CPU load on wall-mounted temple CCTV cameras.

#### 5. OpenCV (`opencv-python`)
- **Simple Picture:** Universal video adapter opening USB webcams (`0`), IP RTSP CCTV feeds, HTTP DroidCam phone streams, and `.mp4` test videos, drawing line overlays, and compressing JPEGs.

#### 6. FastAPI + Uvicorn + Binary WebSockets (`127.0.0.1:8765`)
- **Simple Picture:** **FastAPI** handles dashboard controls (`Start Camera`, `Export OpenVINO`, `Reset Counters`), while **Binary WebSockets (`/ws/stream`)** send compressed JPEG video frames right behind compact JSON counters at 18 FPS — eliminating Base64 encoding lag.

#### 7. Electron (`33.3.1`) + React `18.3.1` + Vite `6.0.11` + Tailwind CSS `3.4.17`
- **Simple Picture:** **React + Tailwind** builds sleek dashboards, slot tables, and drag-line calibration canvases, while **Electron** packages everything into one native Windows/Mac desktop app that auto-starts and stops Python cleanly.

#### 8. Firebase Admin SDK (`firebase-admin`) & Cloud Ingestion (`ingest.py`)
- **`firebase_admin` (`serviceAccountKey.json`):** Empowers `firebase_admin_bridge.py` with privileged Firestore slot/ticket transactions and dual-schema crowd updates.
- **`ingest.py` (`DataMeet Railways` + `OpenStreetMap Overpass API`):** Pulls genuine Indian Railways routes and real nearby lodging/dharamshalas around temple GPS coordinates into Cloud Firestore.

## Chapter 4 — Step-by-Step User Journeys (First Install to Temple Gate)

### 4.1 Journey 1 — Brand-New Install -> 4-Slide Onboarding -> Google Sign-In

```mermaid
flowchart TD
    LAUNCH["MainActivity Launches"] --> ONB{"hasCompletedOnboarding?"}
    ONB -->|"false (First Install)"| SLIDES["WelcomeSplashScreen.kt\n4 Interactive Slides + Language Choice"]
    SLIDES -->|"Get Started / Skip"| SAVE_ONB["PreferencesManager.markOnboardingCompleted()"]
    ONB -->|"true"| SIGN_CHK
    SAVE_ONB --> SIGN_CHK{"session.isSignedIn?"}
    SIGN_CHK -->|"false"| LOGIN["AuthScreen.kt\nContinue with Google OR Email/Password"]
    LOGIN -->|"Google Tap"| CRED["GoogleSignInHelper (Credential Manager)\nFetches token, photoUrl, name, email"]
    CRED -->|"AuthRepository"| PROFILE_SYNC["Syncs to Firestore users/{uid}"]
    PROFILE_SYNC --> SHELL["YatraMainShell -> ExploreScreen"]
    SIGN_CHK -->|"true"| SHELL
```

1. **First Launch (`hasCompletedOnboarding == false`):** Devotee views **4 concise horizontal slides** (`WelcomeSplashScreen.kt`) explaining:
   - Slide 1: Real-time crowd pulse & admin-managed Darshan slots.
   - Slide 2: All-in-one bookings (Bike/Auto/Cab rides, Express Trains, Flights, Buses, Stays).
   - Slide 3: Drag-and-drop itinerary planner + combined Booking Cart + 5-min UPI Checkout.
   - Slide 4: Native language picker (`English`, `తెలుగు`, `हिन्दी`, `தமிழ்`) + **"Get Started"**.
2. **Streamlined Sign-In (`AuthScreen.kt`):** Clean white-and-saffron login featuring the Pilgrim crest, prominent **Continue with Google** CTA, and Email/Password options (demo bypasses removed).
3. **Automatic Profile Sync (`AuthRepository`):** Saves verified Google `photoUrl`, `name`, `email`, and `phoneNumber` into Firestore `users/{uid}` and populates `ProfileSheet.kt` automatically.

### 4.2 Journey 2 — Exploring Shrines, Checking Date Forecasts & Booking Any Service

1. **Clean Home Screen (`ExploreScreen.kt`):** Header shows logo, `"Pilgrim"`, **Services** icon, **Cart count badge**, and **Alerts** bell (`LiveAlertsDialog`). Below sit Search, Active Tickets ticker, compact 4×2 Square Quick Actions (**Darshan**, **Hotels**, **Trip Plan**, **Rides**, **Trains**, **Flights**, **Guides**, **Buses**), Featured Temple, and clean Popular Temples cards.
2. **Dynamic Date Forecasts (`TempleDetailScreen.kt`):** Displays real-time CCTV crowd pulse + wait minutes AND interactive **Date Chips** that immediately update predicted crowd density (`crowdForecast`) for Today, Tomorrow, or festival days.
3. **Flexible Solo OR Bundled Bookings:** Users can book standalone Darshan slots, hotels, trains, buses, flights, or OTP rides — OR rearrange multi-day itineraries in `SmartItineraryScreen` and export the full plan into the Booking Cart.

### 4.3 Journey 3 — 4-Step Cart Checkout -> 5-Minute Strict UPI Verification -> Live Slot Sync

```mermaid
sequenceDiagram
    actor Devotee as Pilgrim Devotee
    participant UI as Cart / Checkout UI
    participant VM as CheckoutViewModel (05:00 Timer)
    participant UPI as Selected UPI App (PhonePe / GPay / Paytm / BHIM)
    participant Repo as BookingRepository
    participant VMS as Temple Control Room (SlotsTicketsPage.jsx)

    Devotee->>UI: Step 1 (Cart Review) -> Step 2 (Travelers & Service Details)
    Devotee->>VM: Tap "Proceed to Payment"
    VM->>Repo: createCheckoutSession() -> PAY-xxx (PENDING_TIMER) + YS-xxx (PENDING_PAYMENT)
    VM->>VM: Start 300s countdown timer linked to +91 9381254685
    Devotee->>UPI: Tap UPI App -> StartActivityForResult (NO FLAG_ACTIVITY_NEW_TASK)
    UPI-->>UI: Android returns resultCode + UPI response string
    UI->>VM: handleUpiPaymentResult() -> parseUpiPaymentResponse()
    alt resultCode == RESULT_OK AND Status in {SUCCESS, COMPLETED, 00}
        VM->>Repo: completePaymentTransaction() -> PAID, CONFIRMED, QR Unlocked
        Repo->>VMS: syncTempleDarshanTicketToDb() -> +devoteeCount in time_slots & write ticket!
    else User Cancelled, Failed, Submitted/Pending, or Empty Result
        VM->>Repo: markPaymentFailed() -> FAILED / PENDING_BANK (Bookings stay UNPAID_PENDING & QR LOCKED!)
    end
```

---

## Chapter 5 — Cloud Firestore Data Dictionary, JSON Examples & Security Rules

### 5.1 Complete Collection & Subcollection Map (`piligrimage-b1e49`)

```text
Cloud Firestore Root (piligrimage-b1e49)
│
├── temples/{templeId}
│   ├── (Document: Shrine metadata, GPS, timings, capacity, crowdForecast)
│   ├── cameras/{cameraId}          # Gate & hall CCTV stream configs & geometry
│   ├── time_slots/{slotId}         # Live Admin Darshan Slots synced with Mobile!
│   ├── tickets/{ticketId}          # Walk-in + mobile-app temple gate passes
│   ├── crowd_telemetry/live_status # Live aggregate CCTV headcount & occupancy %
│   ├── security_alerts/{alertId}   # Overcrowding alerts & guard dispatch notes
│   └── operator_auth/credentials   # Per-temple salted SHA-256 VMS operator auth
│
├── live_crowd/{templeId}           # Mobile crowd pulse mirror (in_count, wait_mins, status)
├── trains/{trainId}                # Rail schedules, classes, fares & seat counts
├── buses/{busId}                   # Intercity & RTC buses
├── flights/{flightId}              # Domestic corridor flights
├── stays/{stayId}                  # Trust Dharamshalas + OpenStreetMap hotels
├── guides/{guideId}                # Heritage multilingual guides
├── config/cab_pricing              # Base fare + per-km pricing for Moto, Auto, Sedan, SUV
│
├── users/{uid}                     # Pilgrim profile, Google photo/phone, age, coTravelers, cartItemsJson
├── cart_items/{itemId}             # Persistent shopping cart items per user
├── bookings/{bookingId}            # Tickets (paymentStatus, liveStage, otpCode, qrPayload, travelersJson)
├── payments/{paymentId}            # 5-min UPI checkout ledger (payeeNumber: 9381254685, txnRef, status)
├── trips/{tripId}                  # Saved draggable multi-day trip itineraries (daysJson)
├── community_posts/{postId}        # Pilgrim feed posts & comments
└── feedback/{feedbackId}           # App feedback submitted from Profile
```

### 5.2 Complete Field-by-Field Data Dictionary & Sample Documents

#### 1. `temples/{templeId}`
| Field | Type | Used By | Purpose |
|---|---|---|---|
| `id` | `string` | Mobile, CCTV, AWS | Canonical slug ID (`"tirupati"`, `"kashi"`, `"ayodhya"`, etc.) |
| `name` | `string` | Mobile, CCTV | Official temple title; validated non-empty (`1..200` chars) by rules |
| `city`, `state`, `hubStation` | `string` | Mobile, AWS, `ingest.py` | Shrine location & main railway junction code |
| `lat`, `lng` | `number` | Mobile, `ingest.py` | GPS coordinates used for Overpass stay discovery & distance math |
| `capacity` / `maxCapacity` | `number` | Mobile / CCTV | Dual-mapped capacity thresholds for live occupancy calculation |
| `darshanTimings`, `dressCode` | `string` | Mobile (`TempleDetailScreen`) | Daily visiting schedule & dress advisories |
| `specialDarshanInr`, `dailySlotsAvailable` | `number` | Mobile (`DarshanBookingScreen`) | Base special entry rate in INR and daily slot baseline |
| `imageUrl`, `description` | `string` | Mobile (`ExploreScreen`) | Hero photography and shrine summary |
| `crowdForecast` | `map<string,string>` | Mobile (`TempleDetailScreen`) | Date keys mapped to crowd predictions (`"LOW"`, `"MODERATE"`, `"HEAVY"`) |

#### 2. `temples/{templeId}/time_slots/{slotId}` (Live Admin <-> Mobile Bridge)
```json
{
  "id": "slot_morning",
  "label": "Morning Suprabhata Darshan",
  "startTime": "06:00",
  "endTime": "09:00",
  "capacity": 200,
  "bookedCount": 154,
  "checkedInCount": 92,
  "status": "Open"
}
```
- **Automatic Threshold Status Updates:** Both `BookingRepository.syncTempleDarshanTicketToDb` and CCTV Admin Bridge compute `remainingSeats = capacity - bookedCount`, automatically marking `"Full"` when `bookedCount >= capacity` and `"Filling Fast"` when `bookedCount >= 85% * capacity`.

#### 3. `temples/{templeId}/tickets/{ticketId}` & `cameras/{cameraId}` & `crowd_telemetry/live_status`
- **`tickets/{ticketId}`:** Stores `ticketCode`, `slotId`, `slotLabel`, `pilgrimName`, `phone`, `partySize`, `status` (`"Booked"` \| `"Checked-In"` \| `"Exited"`), and `source` (`"mobile-app"` when booked via Android Checkout).
- **`cameras/{cameraId}`:** Stores `name`, `source`, `posting`, `duty` (`count_entry` \| `count_exit` \| `bidirectional` \| `count_present`), `enabled`, `gate_capacity`, `line_config`, and `roi_config`.
- **`crowd_telemetry/live_status` & `live_crowd/{templeId}`:** Dual-written live counters keeping Electron dashboard KPIs and Android wait times (`wait_mins`, `status`) completely synchronized.
- **`security_alerts/{alertId}` & `operator_auth/credentials`:** Enforces `severity` (`Warning` \| `Critical`), `status` (`Active` \| `Acknowledged` \| `Resolved`), and salted SHA-256 credentials per temple.

#### 4. Travel Catalogs (`trains`, `buses`, `flights`, `stays`, `guides`, `config/cab_pricing`)
| Collection | Exact Schema Fields |
|---|---|
| `trains/{trainId}` | `id`, `trainNo`, `name`, `fromCity`, `fromCode`, `toCity`, `toCode`, `depTime`, `arrTime`, `duration`, `runDays`, `fares` (`Map`), `seatsLeft` (`Map`) |
| `buses/{busId}` | `id`, `operator`, `busType`, `fromCity`, `toCity`, `depTime`, `arrTime`, `durationHrs`, `fare`, `seatsLeft` |
| `flights/{flightId}` | `id`, `airline`, `flightNo`, `fromCity`, `fromIata`, `toCity`, `toIata`, `depTime`, `arrTime`, `durationMins`, `fare`, `stops` |
| `stays/{stayId}` | `id`, `templeId`, `city`, `name`, `category` (`DHARAMSHALA`\|`BUDGET_HOTEL`), `distanceToTempleM`, `pricePerNight`, `pureVeg`, `seniorFriendly`, `rating`, `roomsAvailable` |
| `guides/{guideId}` | `id`, `name`, `templeId`, `city`, `languages`, `experienceYrs`, `specialty`, `feeInr` |
| `config/cab_pricing` | `baseFareInr`, `perKmSedan`, `perKmSuv`, `nightSurchargePct`, `perKmBike`, `perKmAuto` |

#### 5. User, Cart, Bookings, Payments, Trips & Community Documents
```json
// Example payments/{paymentId}
{
  "paymentId": "PAY-482910",
  "uid": "user_uid_123",
  "bookingIds": ["YS-DAR-482910", "YS-TRA-482911"],
  "baseFareInr": 3000,
  "taxesAndFeesInr": 90,
  "totalAmountInr": 3090,
  "payeeNumber": "9381254685",
  "upiId": "9381254685@ybl",
  "upiAppSelected": "PhonePe",
  "status": "PAID",
  "txnRef": "UTR424242901",
  "expiresAtEpoch": 1797451200000
}
```
- **`bookings/{bookingId}`:** Stores `paymentStatus` (`UNPAID_PENDING` \| `PAID` \| `FREE` \| `CANCELLED` \| `EXPIRED`), `liveStage`, `otpCode`, `qrPayload`, `travelersJson`, `serviceMetadataJson`, `contactPhone`, `contactEmail`, `baseFareInr`, and `taxesAndFeesInr`.
- **`users/{uid}`, `cart_items/{itemId}`, `trips/{tripId}`, `community_posts/{postId}`, `feedback/{feedbackId}`:** Persist profile + co-travelers + cart sync + draggable plans (`daysJson`) + community feed & feedback.

### 5.3 Security Rules Walkthrough (`cctv/firestore.rules`)

1. **Temple Document Integrity:** Disallows temple deletion (`allow delete: if false`) and requires non-empty strings (`size() > 0 && size() <= 200`).
2. **Subcollection Validation:** Enforces non-negative counts (`capacity >= 0`, `bookedCount >= 0`, `checkedInCount >= 0`, `totalEntries >= 0`, `currentlyInside >= 0`), strict `cameras.duty` enums, strict `tickets.status` enums (`Booked`, `Checked-In`, `Exited`), and strict `security_alerts` severity/status transitions.
3. **Open Mobile Collaboration Collections:** Allows seamless client/bridge read-write synchronization across `trains`, `buses`, `flights`, `stays`, `guides`, `config`, `live_crowd`, `users`, `bookings`, `cart_items`, `payments`, `trips`, `community_posts`, and `feedback`.

---

## Chapter 6 — AWS Lambda Trip Optimizer & Offline Backup Engine

### 6.1 Endpoint & HTTP Configuration (`AppConfig.kt` & `TripPlannerApi.kt`)
- **Base URL:** `https://88yhba6bgl.execute-api.ap-southeast-2.amazonaws.com/default/`
- **Route:** `POST piligrim` (`FULL_ENDPOINT_URL`)
- **Timeouts & Logging:** Retrofit `2.11.0` + OkHttp `4.12.0` configured with `20L` seconds connect/read/write timeout + Gson converter.

### 6.2 Request & Response JSON Contracts

```json
// REQUEST: LambdaPlanRequest
{
  "originCity": "Visakhapatnam",
  "originCoords": [83.2185, 17.6868],
  "templeIds": ["tirupati", "srikalahasti", "kanipakam"],
  "adults": 2,
  "hasSeniors": true,
  "maxBudgetInr": 12000
}
```

```json
// RESPONSE: LambdaPlanResponse
{
  "recommendedDates": "Tue-Thu (Low Crowd Window)",
  "dateReason": "Balanced weekday shrine queues and gentle senior pace",
  "distanceSource": "osrm-route-matrix",
  "optimizedRouteOrder": ["tirupati", "srikalahasti", "kanipakam"],
  "totalEstimatedInr": 9450,
  "maxBudgetInr": 12000,
  "savingsInr": 2550,
  "aiDecisions": ["Morning Suprabhata slot selected for senior comfort"],
  "days": [
    {
      "dayNumber": 1,
      "title": "Visakhapatnam -> Tirupati Arrival & Rest",
      "legs": [
        {
          "legType": "TRAIN",
          "inventoryDocId": "train_17488",
          "title": "17488 Tirumala Express (3A)",
          "subtitle": "VSKP -> TPTY · Overnight Corridor",
          "costInr": 2400,
          "durationMins": 780,
          "pilgrimTip": "Request lower berth for senior travelers"
        }
      ]
    }
  ]
}
```

### 6.3 Automatic Offline Fallback Engine (`AiPlannerRepository.kt`)
If AWS Lambda times out, encounters a cold start, or returns HTTP `500`/`504`, `AiPlannerRepository` catches `HttpException`, formats any diagnostic JSON error message cleanly, and synthesizes a deterministic multi-day itinerary via `buildOfflineFallbackPlan()` backed directly by live Firestore trains, temples, stays, and cab rates!

## Chapter 7 — Mobile App (`mobile/`): Build System, Manifest, Entry, DI, Theme & 48 Icons

### 7.1 `mobile/settings.gradle.kts` & `mobile/build.gradle.kts` & `mobile/gradle.properties`
- **Simple Picture:** Before starting to cook, the kitchen opens the doors, checks where ingredients come from, and sets oven heat. These three files open `:app`, register Google & Maven Central repositories, allocate `-Xmx2048m` JVM RAM, enable AndroidX + non-transitive R classes, apply official Kotlin formatting style, and declare root Gradle plugins (`android-application`, `kotlin-compose`, `google-services`) without executing them twice.

### 7.2 `mobile/gradle/libs.versions.toml`
- **Simple Picture:** The master version locker guaranteeing compatible dependency updates across Firebase, Compose, Navigation, Credential Manager, Networking, and Testing.

| Dependency Alias | Version | Role Inside Pilgrim |
|---|---|---|
| `agp` / `kotlin` | `9.5.3` / `2.5.0` | Android Gradle Plugin & Kotlin Compiler + Compose plugin |
| `composeBom` | `2026.02.01` | Unified Material 3, UI, Graphics, Tooling & Preview alignment |
| `activityCompose` / `lifecycleRuntimeKtx` | `1.10.1` / `2.10.0` | Edge-to-edge Activity host + `collectAsStateWithLifecycle()` |
| `navigationCompose` | `2.9.0` | Single-Activity screen navigation (`YatraNavGraph.kt`) |
| `datastore` | `1.1.7` | Persistent offline settings & per-user cart backup |
| `firebaseBom` | `35.2.0` | `firebase-auth` + `firebase-firestore` main modules (BOM-managed) |
| `credentials` / `googleid` | `1.6.0` / `1.2.1` | Android Credential Manager Google Sign-In (`GoogleSignInHelper.kt`) |
| `retrofit` / `okhttp` / `gson` | `2.11.0` / `4.12.0` / `2.11.0` | AWS Lambda HTTPS requests & JSON marshaling |
| `coil` / `junit` | `2.7.0` / `4.13.2` | Shrine image loading & JVM unit tests (`CheckoutAndPaymentLogicTest.kt`) |

### 7.3 `mobile/app/build.gradle.kts`, `google-services.json` & `keepRules/rules.keep`
- Declares `namespace = "com.example.piligrimage"`, `applicationId = "com.example.piligrimage"`, `compileSdk = 37`, `minSdk = 24`, `targetSdk = 37`, Java `11` bytecode target, `buildFeatures { compose = true }`, release R8 package optimization (`androidx.**`, `kotlin.**`, `kotlinx.**`), Google Services plugin binding Firebase project `piligrimage-b1e49`, and ProGuard/R8 keep rules preserving runtime Gson & Firestore reflection.

### 7.4 `AndroidManifest.xml` & App Resources (`res/`)
- **`AndroidManifest.xml`:** Requests `INTERNET` & `ACCESS_NETWORK_STATE`, binds `MainActivity`, sets `@string/app_name` (`"Pilgrim"`), binds custom adaptive launcher icons, and registers `<queries>` blocks for `upi`, `phonepe`, `tez`, and `paytmmp` schemes + UPI packages (`com.phonepe.app`, `com.google.android.apps.nbu.paisa.user`, `net.one97.paytm`, `in.org.npci.upiapp`) needed on Android 11+ (`API 30+`) for UPI discovery & handoff.
- **`res/values/{strings,colors,themes,font_certs}.xml` & `res/xml/{backup_rules,data_extraction_rules}.xml`:** Define `"Pilgrim"` app title, icon colors, window theme, font certificates, and Android backup exclusions.
- **Launcher Icons:** `drawable/ic_launcher_background.xml`, `drawable-nodpi/ic_launcher_foreground.png`, `mipmap-anydpi-v26/{ic_launcher,ic_launcher_round}.xml`, and WebP density mipmaps (`mdpi` through `xxxhdpi`).

### 7.5 `MainActivity.kt` (`com/example/piligrimage/MainActivity.kt`)
- **Simple Picture:** The front reception desk of the mobile app deciding immediately which starting room appears on screen.
- **Exact Lifecycle Logic:** Enables `enableEdgeToEdge()`, lazily builds `AppContainer`, collects `appUiSettings` (`darkModeEnabled`, `accessibilityLargeText`) + `hasCompletedOnboarding`, wraps everything inside `YatraSetuTheme`, clears Credential Manager sessions upon logout, and branches smoothly across: Loading Spinner -> `WelcomeSplashScreen` (brand-new install) -> `AuthScreen` (signed out) -> `YatraMainShell` (authenticated pilgrim).

### 7.6 `AppConfig.kt` & `AppContainer.kt`
- **`AppConfig.kt` (`com/yatrasetu/app/config/AppConfig.kt`):** Holds `BASE_URL`, `FULL_ENDPOINT_URL`, `HTTP_TIMEOUT_SECONDS = 20L`, and double-checked `ensureFirestorePersistence()` configuring the `100 MB` offline cache.
- **`AppContainer.kt` (`com/yatrasetu/app/di/AppContainer.kt`):** Manual DI container instantiating shared app singletons cleanly without heavy kapt/hilt plugins: `preferencesManager`, `firestoreSeeder`, `authRepository`, `catalogRepository`, `bookingRepository`, `cartRepository`, `communityRepository`, `tripPlannerApi`, and `aiPlannerRepository`.

### 7.7 Theme Tokens (`ui/theme/`) & Custom Icon Loader (`ui/icons/`)

#### `Color.kt`, `Type.kt`, `Shape.kt`, `Theme.kt`
- **Palette (`Color.kt`):** High-legibility Pure White (`#FFFFFF`) & Pure Alabaster (`#FAFAFA`) canvas colors paired with Jewel accents (`SacredSaffron`, `DeepTempleTerracotta`, `SacredForestJade`, `RoyalViolet`, `AzureTeal`, `CoralSaffron`, `MarigoldAmber`, `VermilionCrimson`), soft tints (`ApricotCircleTint`, `JadeTint`, `AmberTint`, `CrimsonTint`, `VioletTint`, `AzureTint`, `BrassTint`), and balanced dark theme surfaces.
- **Typography (`Type.kt`):** `YatraTypography(largeText: Boolean)` applies `1.14×` scale multipliers across titles and body copy for Senior Citizen accessibility.
- **Shapes & Theme Wrapper (`Shape.kt`, `Theme.kt`):** Provides consistent corner rounding and exposes `LocalIsDarkTheme`.

#### `PilgrimIcons.kt` & `PilgrimAssetIcon.kt` (With All 48 Asset Icons!)
- **`PilgrimIcons.kt`:** Fallback vector primitives for UI icons, QR grid rendering, drag grips, and navigation badges.
- **`PilgrimAssetIcon.kt`:** Maps `46` named vectors to full-color artwork files in `assets/icons/`, caching decoded `ImageBitmap` objects in a thread-safe `ConcurrentHashMap` with power-of-2 downsampling (`maxSizePx = 192`) and automatic vector fallback in Android Studio Previews.
- **Complete 48 Custom Icons (`mobile/app/src/main/assets/icons/`):** `accessability.png`, `airplane.png`, `apparel.png`, `app_logo.png`, `back.png`, `bell.png`, `bhim.webp`, `bike.png`, `bookings.png`, `bookmark.png`, `bus.png`, `cab.png`, `clock.png`, `close.png`, `cloud-export.png`, `community.png`, `dark-mode.png`, `edit.png`, `faq.png`, `feedback.png`, `foward-arrow.png`, `gmail.png`, `gpay.webp`, `health_aid.png`, `home.png`, `hotel.png`, `info.png`, `language_globe.png`, `location_pin.png`, `lock.png`, `logout.png`, `paytm.webp`, `people.png`, `phonepay.webp`, `planner.png`, `search.png`, `skyline.png`, `sos.png`, `sparkling.png`, `swap.png`, `tour-guide.png`, `train.png`, `trash.png`, `trip_map.png`, `upi_wallet.png`, `user.png`, `verified_badge.png`, `warninig.png`.

---

## Chapter 8 — Mobile App (`mobile/`): Domain Models & Local Storage

### 8.1 `Models.kt` (`com/yatrasetu/app/domain/model/Models.kt`)

Every single Firestore schema, UI pass state, Cart item, Payment ledger, and AWS DTO lives inside `Models.kt`:

#### 1. Enums (`AppLanguage` & `ServiceType`)
- `AppLanguage`: `ENGLISH("en")`, `TELUGU("te")`, `HINDI("hi")`, `TAMIL("ta")` with localized native names and greetings.
- `ServiceType`: `DARSHAN`, `TRAIN`, `STAY`, `CAB`, `BUS`, `FLIGHT`.

#### 2. Shrine & Admin Time-Slot Models
- **`Temple`:** Shrine ID, name, city, state, `hubStation`, `lat`, `lng`, `darshanTimings`, `dressCode`, `capacity`, `specialDarshanInr`, `dailySlotsAvailable`, `imageUrl`, `description`, `crowdForecast`.
- **`TempleTimeSlot`:** Directly tracks live admin slots (`id`, `label`, `startTime`, `endTime`, `capacity`, `bookedCount`, `checkedInCount`, `status`) with computed `remainingSeats`, `isClosedOrFull`, and `timeRangeLabel`.
- **`LiveCrowd`, `CrowdAlertItem`, `CircuitPreset`:** Real-time crowd pulse & suggested circuit presets.

#### 3. Travel Catalogs & Profile Models
- **`Train`, `Bus`, `Flight`, `Stay`, `PilgrimGuide`, `CabPricingConfig`:** Complete transit, lodging, guide, and rate card definitions.
- **`CoTraveler` & `UserProfile`:** Pilgrim profile with Google photo, phone, age, emergency contact, home station, language, and saved co-travelers.

#### 4. Cart, Checkout, Payment & Ticket Vault Models
- **`TravelerInfo`, `BookingCartItem`, `PaymentTransaction`:** Multi-passenger forms, Cart item entries, and `PAY-xxx` transaction ledger linked to `9381254685` / `9381254685@ybl`.
- **`BookingRecord` Lifecycle State Table:**

| `effectiveStage` | `stageDisplayLabel` | `stageProgress` | `nextStageActionLabel` | QR Unlocked? |
|---|---|---|---|---|
| `PAYMENT_PENDING` | `PAYMENT PENDING` | `0.15f` | `null` (Must Pay First!) | **No (Locked)** |
| `PASS_ACTIVE` | `PASS ACTIVE` | `0.34f` | `"Check In at Gate"` | **Yes** |
| `AT_GATE` | `AT GATE / VERIFIED` | `0.66f` | `"Mark Completed"` | **Yes** |
| `DRIVER_ASSIGNED` | `DRIVER EN ROUTE` | `0.34f` | `"Driver Arrived"` | **Yes** |
| `DRIVER_ARRIVED` | `CAB ARRIVED · SHARE OTP` | `0.66f` | `"Start Ride"` | **Yes** |
| `IN_PROGRESS` | `RIDE IN PROGRESS` | `0.85f` | `"Complete Ride"` | **Yes** |
| `TICKET_CONFIRMED` | `TICKET CONFIRMED` | `0.34f` | `"Start Boarding"` | **Yes** |
| `BOARDING_OPEN` | `BOARDING NOW` | `0.66f` | `"Boarded · On Trip"` | **Yes** |
| `CHECKIN_READY` | `CHECK-IN READY` | `0.34f` | `"Check In Now"` | **Yes** |
| `CHECKED_IN` | `CHECKED IN` | `0.85f` | `"Complete Stay"` | **Yes** |
| `COMPLETED` | `COMPLETED` | `1.00f` | `null` | **Yes** |
| `CANCELLED` | `CANCELED` | `0.25f` | `null` | **No** |

- **Community & Lambda Contracts:** `TripRecord`, `CommunityPost`, `CommunityComment`, `LambdaPlanRequest`, `LambdaPlanResponse`, `LambdaTripDay`, `LambdaTripLeg`.

### 8.2 `PreferencesManager.kt` & `TripPlannerApi.kt`

- **`PreferencesManager.kt` (`data/local/PreferencesManager.kt`):** Manages Jetpack DataStore `"yatra_settings"` keys (`LANGUAGE`, `LAMBDA_URL_OVERRIDE`, `DEMO_SESSION`, `DARK_MODE`, `NOTIFICATIONS_ENABLED`, `ACCESSIBILITY_LARGE_TEXT`, `VERIFIED_ID_LABEL`, `FAVORITE_TEMPLE_IDS`, `COMMUNITY_CACHE_JSON`, `CART_CACHE_PREFIX + uid`, `AUTO_SEEDED_ONCE`, and `HAS_COMPLETED_ONBOARDING`).
- **`TripPlannerApi.kt` (`data/remote/TripPlannerApi.kt`):** Configures Retrofit + OkHttp (`20L` seconds connect/read/write timeout + logging) posting `LambdaPlanRequest -> LambdaPlanResponse`.

---

## Chapter 9 — Mobile App (`mobile/`): Cloud Repositories & Starter Seeder

### 9.1 `AuthRepository.kt`
- **Simple Story:** Remembers who is signed in, updates `users/{uid}` in Firestore, and carries over the pilgrim's Google photo, name, email, and phone number cleanly.
- **Core Methods:** `userSession` Flow, `signInWithEmail`, `signUpWithEmail`, `signInWithGoogleIdToken` (using Credential Manager tokens + profile hints), `observeUserProfile`, `updateUserProfile`, `addCoTraveler`, `removeCoTraveler`, `signOut`.

### 9.2 `CatalogRepository.kt`
- **Simple Story:** Streams live travel choices and live Darshan Time Slots straight from Firestore, creating default starter slots only if an admin hasn't configured a shrine yet.
- **Core Methods:** `observeTemples`, `observeLiveCrowdMap`, `observeTempleTimeSlots(templeId)`, `observeTrains`, `observeBuses`, `observeFlights`, `observeStays`, `observeGuides`, `observeCabPricing`, and **`seedStarterTimeSlotsIfEmpty(templeId, templeCapacity)`**.

### 9.3 `CartRepository.kt`
- **Simple Story:** Keeps your travel shopping basket synchronized across Cloud Firestore, local DataStore cache, and optimistic in-memory UI state so items never disappear offline.
- **Core Methods:** `observeCart(uid)`, `addCartItem(item)`, `addAllCartItems(uid, items, replaceSourceTripId)`, `removeCartItem(uid, itemId)`, `clearCart(uid)`.

### 9.4 `BookingRepository.kt`
- **Simple Story:** Runs the 5-minute checkout clock, strict bank confirmation gate, live booking pass progression, QR locking, and real-time slot capacity synchronization back to the temple control room.
- **Constants:** `MERCHANT_UPI_NUMBER = "9381254685"`, `MERCHANT_UPI_ID = "9381254685@ybl"`, `PAYMENT_TIMER_DURATION_MS = 300_000L`.
- **Key Workflows:**
  - `createCheckoutSession(...)`: Calculates `3%` taxes (`₹18–₹240`), writes `PAY-xxx` (`PENDING_TIMER`) and `YS-xxx` (`PENDING_PAYMENT` with `UNPAID_PENDING` keeping QR locked!).
  - `markPaymentRedirected(...)`: Marks transaction `REDIRECTED` on external app launch.
  - **`markPaymentFailed(...)`:** Saves `FAILED` or `PENDING_BANK` on `payments/{id}` while leaving bookings unpaid and QR locked.
  - **`completePaymentTransaction(...)`:** Runs **only** on verified `SUCCESS`; marks payment `PAID`, marks bookings `CONFIRMED`/`PAID`, syncs user summary, and executes `syncTempleDarshanTicketToDb()`.
  - **`syncTempleDarshanTicketToDb(record)`:** Runs a Firestore transaction adding `devoteeCount` to `temples/{templeId}/time_slots/{slotId}` (`bookedCount`), auto-updating status (`Open` / `Filling Fast` / `Full`), and writing `temples/{templeId}/tickets/{bookingId}` (`source = "mobile-app"`).
  - `markPaymentExpired`, `advanceBookingStage`, `cancelBooking`, `saveTripItinerary`.

### 9.5 `AiPlannerRepository.kt`, `CommunityRepository.kt` & `FirestoreSeeder.kt`
- **`AiPlannerRepository.kt`:** Calls `TripPlannerApi.planYatra`, decodes HTTP diagnostics, builds deterministic offline fallback itineraries (`buildOfflineFallbackPlan()`), books individual itinerary legs, and saves trips to Firestore.
- **`CommunityRepository.kt`:** Streams `community_posts` + offline cache, creates posts, likes posts, appends `CommunityComment`s, and stores user feedback in `feedback/{id}`.
- **`FirestoreSeeder.kt`:** Batches initial starter catalogs (`temples`, `trains`, `buses`, `flights`, `stays`, `guides`, `config/cab_pricing`, `live_crowd`, `community_posts`) idempotently via `SetOptions.merge()`.

---

## Chapter 10 — Mobile App (`mobile/`): Navigation Graph & All 8 Reusable UI Components

### 10.1 `YatraNavGraph.kt` (`com/yatrasetu/app/ui/navigation/YatraNavGraph.kt`)
- **Simple Story:** The central hallway connecting every room inside Pilgrim cleanly without losing track of who is signed in or what sits in Checkout Cart.
- **Routes (`YatraRoutes`):** `explore`, `services`, `ai_yatra`, `my_trips`, `community`, `temple_detail/{templeId}`, `service_booking/{serviceCode}?templeId={templeId}`, `checkout_cart`, `profile`.
- **Responsibilities:** Instantiates 7 `StateFlow` ViewModels keyed per `userSession.uid`, hides `FloatingPillBottomBar` on detail/booking/checkout sub-screens, and hooks UPI ActivityResult callbacks cleanly into `CheckoutCartScreen`.

### 10.2 Component #1 — `FloatingPillBottomBar.kt`
- **Role:** Renders the 5-tab bar (`Home`, `Trips`, `Planner`, `Community`, `Profile`) styled with crisp `10.sp` single-word labels (`softWrap = false, maxLines = 1`) and Saffron active states so labels never wrap or clip.

### 10.3 Component #2 — `ActiveTicketCard.kt`
- **Role:** Rapido-style active pass ticker on Home displaying live progression badge, OTP/PIN/PNR chip, progress bar, and instant click-through to Pay or inspect QR Pass.

### 10.4 Component #3 — `BentoServiceTile.kt`
- **Role:** Compact rounded square service tile displaying full-color icon artwork, soft badge tint, and short crisp label.

### 10.5 Component #4 — `BudgetBar.kt`
- **Role:** Animated horizontal spend indicator comparing planned trip expenditure against target budget inside `SmartItineraryScreen`.

### 10.6 Component #5 — `DigitalTicketPassCard.kt`
- **Role:** Airline/rail-style ticket pass with decorative side tear-notches, itemized devotee/journey metadata, and deterministic matrix QR rendering on Compose `Canvas`.
- **Strict Security Gate:** Draws the QR code **only** when `booking.isQrUnlocked == true`; displays a padlock notice (`Complete UPI Payment to Unlock QR`) while `isPaymentPending == true`.

### 10.7 Component #6 — `LiveCrowdPulseBadge.kt` & Component #7 — `TemplePhotoBanner.kt`
- **`LiveCrowdPulseBadge.kt`:** Displays Low (Jade), Medium (Amber), or High (Crimson) temple density badges inside Shrine Detail views.
- **`TemplePhotoBanner.kt`:** Coil async image container with smooth tinted placeholders and optional dark text scrim.

### 10.8 Component #8 — `UpiPaymentSection.kt` (`910` Lines)
- **Simple Story:** Opens real payment apps (`PhonePe`, `Google Pay`, `Paytm`, `BHIM`) pre-filled for `+91 9381254685` and **refuses to trust any payment until the UPI app hands back a confirmed success receipt!**
- **Decision Matrix (`parseUpiPaymentResponse`):**

| `resultCode` | Returned Status / Code | Normalized `status` | `isSuccess` | Outcome in Checkout |
|---|---|---|---|---|
| `Activity.RESULT_OK` | `SUCCESS` / `COMPLETED` / `00` | `"SUCCESS"` | **`true`** | Marks `PAID`, confirms tickets, unlocks QR, syncs Darshan slot! |
| `Activity.RESULT_OK` | `SUBMITTED` / `PENDING` | `"PENDING"` | **`false`** | Saves `PENDING_BANK`; tickets stay `UNPAID_PENDING` (QR locked)! |
| `Activity.RESULT_OK` | `FAILURE` / `FAILED` / `DECLINED` | `"FAILED"` | **`false`** | Saves `FAILED`; shows error banner (QR stays locked)! |
| `Activity.RESULT_CANCELED` | Any | `"FAILED"` | **`false`** | Treated as user cancel; blocks confirmation! |
| `Activity.RESULT_OK` | Blank / Missing string | `"UNVERIFIED"` | **`false`** | Refuses unverified ticket issuance cleanly! |

## Chapter 11 — Mobile App (`mobile/`): Onboarding, Google Auth, Profile, Explore & Community

### 11.1 `WelcomeSplashScreen.kt` (`ui/auth/`)
- **Simple Story:** A 4-page picture tour shown the very first time a devotee installs Pilgrim, plus a friendly button to pick their favorite Indian language.
- **Technical Responsibilities:** Uses Compose `HorizontalPager` with animated `animateColorAsState` / `animateDpAsState` dot indicators to present (1) Live Telemetry & Admin Slots, (2) All-in-One Bookings, (3) Drag-and-Drop Planner & Cart Checkout, and (4) Native Language Picker (`en`, `te`, `hi`, `ta`). Invokes `PreferencesManager.markOnboardingCompleted()` upon tapping **Skip** or **Get Started**.

### 11.2 `GoogleSignInHelper.kt` (`ui/auth/`)
- **Simple Story:** Calls Android's built-in Google account chooser so devotees sign in with one tap instead of inventing another password.
- **Technical Responsibilities:** Uses `androidx.credentials.CredentialManager` (`GetSignInWithGoogleOption` with seamless `GetGoogleIdOption` fallback), binds to the Firebase OAuth Web Client ID, returns `GoogleAccountResult` (ID token, display name, email, `photoUrl`), and clears credential state on logout via `ClearCredentialStateRequest`.

### 11.3 `AuthViewModel.kt` & `AuthScreen.kt` (`ui/auth/`)
- **Simple Story:** A clean white-and-saffron entrance door featuring the Pilgrim crest, **Continue with Google**, and Email/Password sign-in without noisy clutter.
- **Technical Responsibilities:** `AuthViewModel` manages `AuthUiState` (`isSignUpMode`, `fullName`, `email`, `password`, `homeStation`, `isLoading`, `errorMessage`) and routes login/registration calls to `AuthRepository`. `AuthScreen` renders inline validation alerts, home station preset chips during registration, and one-tap Credential Manager launch.

### 11.4 `ProfileViewModel.kt` & `ProfileSheet.kt` (`ui/profile/`)
- **Simple Story:** The pilgrim's personal passport wallet showing their Google photo, age, phone number, emergency contact, family co-travelers, Dark Mode switch, and language settings.
- **Technical Responsibilities:**
  - `ProfileViewModel` combines `AuthRepository.observeUserProfile(uid)`, `PreferencesManager` (`appUiSettings`, `languageCode`, `lambdaEndpointUrl`), live temples, and saved trips into `ProfileUiState`.
  - `ProfileSheet` displays Coil-loaded Google avatar (`photoUrl`), editable profile modal, Co-Traveler add/remove cards, **Dark Mode** switch, **Senior Large Text (`1.14×`)** toggle, Notifications toggle, Language selector, manual Firestore Catalog Seeder action, Feedback composer dialog (`feedback/{id}`), FAQ drawer, and Sign Out button.

### 11.5 `ExploreViewModel.kt` & `ExploreScreen.kt` (`ui/explore/`)
- **Simple Story:** Pilgrim's tidy, spacious Home Screen — showing live tickets if you have an upcoming trip, 8 square quick buttons (`Darshan`, `Hotels`, `Trip Plan`, `Rides`, `Trains`, `Flights`, `Guides`, `Buses`), a Featured Temple hero, and clean Popular Temples cards.
- **Technical Responsibilities:**
  - `ExploreViewModel` maintains `ExploreUiState` (`temples`, `filteredTemples`, `popularTemples`, `liveCrowdMap`, `allStays`, `guides`, `liveAlerts`, `activeTickets`, `ExploreFilter` [`ALL`, `QUIET`, `FREE_DARSHAN`, `SOUTH`, `NORTH`], and `defaultCircuits` [`tirupati_trio`, `kashi_ayodhya`]). Auto-seeds fresh Firestore installs once.
  - `ExploreScreen` enforces strict responsiveness (`Modifier.weight(1f)` + `TextOverflow.Ellipsis` on the `"Pilgrim"` header, crisp 40dp top bar buttons for Services/Cart/Alerts bell, `LiveAlertsDialog`, non-wrapping 4×2 quick tiles, and clutter-free Popular Temples carousel).

### 11.6 `TempleDetailScreen.kt` (`ui/explore/`)
- **Simple Story:** Tapping any temple opens its full travel guide: how crowded it is *right now*, what crowds look like on **Today vs Tomorrow vs Festival dates**, darshan timings, dress code, stays nearby, and a direct booking button.
- **Technical Responsibilities:** Reads live CCTV pulse (`LiveCrowd`) alongside interactive **Date Forecast Chips** updating `crowdForecast[selectedDate]` wait-minute estimates dynamically without stale state bugs, plus direct CTAs to Darshan, Stays, or Trip Planner.

### 11.7 `CommunityViewModel.kt` & `CommunityScreen.kt` (`ui/community/`)
- **Simple Story:** A friendly Pilgrim noticeboard where devotees share live gate wait updates, temple tips, and access 1-tap emergency/medical helplines.
- **Technical Responsibilities:** `CommunityViewModel` supports keyword search + `CommunitySort` (`NEWEST`, `MOST_LIKED`), real-time post creation, likes, comments (`CommunityComment`), and offline cache persistence; `CommunityScreen` renders category filters, post cards, comment threads, and SOS directory cards.

---

## Chapter 12 — Mobile App (`mobile/`): Services, Cart, Verified UPI Checkout, Draggable Planner & Trips

### 12.1 `ServicesViewModel.kt` & `ServicesHubScreen.kt` (`ui/services/`)
- **`ServicesViewModel.kt`:** Combines all 6 travel catalogs (`temples`, `trains`, `buses`, `flights`, `stays`, `guides`, `cabPricing`) PLUS real-time **`darshanTimeSlots`** streamed directly from `temples/{selectedDarshanTempleId}/time_slots`. Exposes `selectDarshanTemple(templeId)` and `seedStarterSlotsIfEmpty(templeId, capacity)`.
- **`ServicesHubScreen.kt`:** Spacious service directory with Back button, live Cart badge, and clean cards opening Rides/Cabs, Stays/Hotels, Trains, Buses, Flights, and Darshan e-Pass.

### 12.2 `DarshanBookingScreen.kt` (`ui/services/`)
- **Simple Story:** Shows real-time Darshan slots controlled directly by the temple office so pilgrims never book a closed window or sold-out time slot.
- **Technical Responsibilities:** Streams `TempleTimeSlot` objects (`id`, `label`, `startTime`, `endTime`, `remainingSeats`, `status`), runs `seedStarterTimeSlotsIfEmpty` only when empty, disables `Closed`/`Full` slots, collects visit date, devotee count, and senior priority toggle, and adds bookings to Cart or Checkout (syncing `temples/{id}/time_slots` & `tickets` upon verified payment).

### 12.3 `StayBookingScreen.kt` (`ui/services/`)
- Filters Trust Dharamshalas & OpenStreetMap hotels by pure vegetarian kitchen, senior access, and distance to shrine, OR captures custom hotel city entries, room count, and night dates into Cart/Checkout.

### 12.4 `TrainBookingScreen.kt` (`ui/services/`)
- Searches rail corridors with quick From <-> To swap, coach tiers (`SL`, `3A`, `2A`, `1A`, `CC`), live fare computation, passenger count, and custom corridor creation.

### 12.5 `CabBookingScreen.kt` (`ui/services/`)
- Rapido/Uber-style ride booking across **Bike Moto**, **Auto Rickshaw**, **Pilgrim Sedan**, and **Innova SUV** priced dynamically from Firestore `config/cab_pricing` (`baseFareInr`, `perKmBike`, `perKmAuto`, `perKmSedan`, `perKmSuv`, `nightSurchargePct`), pickup/drop fields, distance slider, and OTP ride pass generation.

### 12.6 `BusAndFlightBookingScreens.kt` (`ui/services/`)
- Houses both **`BusBookingScreen`** (AC Seater, Sleeper, Volvo coaches) and **`FlightBookingScreen`** (domestic corridors & cabin tiers), each supporting catalog selection + custom itinerary legs + Cart addition.

### 12.7 `CheckoutViewModel.kt` & `CheckoutCartScreen.kt` (`ui/checkout/`)
- **Simple Story:** One unified checkout counter where families review everything in their basket, enter passenger details once, watch a live **5-minute (`05:00`) payment clock**, pay with their real UPI app (`+91 9381254685`), and unlock QR tickets strictly after bank success!
- **4-Step Pipeline (`CheckoutStep`):**
  1. **`CART_REVIEW` ("Cart"):** Inspect queued bookings, remove entries, review Base Fare + 3% Taxes/Fees (`₹18–₹240`).
  2. **`DETAILS` ("Details"):** Multi-traveler forms (`TravelerInfo`: Name, Age, Gender, ID Type/Number, Seat/Berth Pref; auto-sets `hasSeniors = true` when any traveler `age >= 60`), contact phone/email, and service metadata.
  3. **`PAYMENT_TIMER` ("Pay"):** Persists `PAY-xxx` (`PENDING_TIMER`) + `YS-xxx` (`PENDING_PAYMENT`), launches a 1-second Kotlin coroutine **`300s` timer** expiring unpaid sessions automatically at `00:00`, displays UPI apps (`PhonePe`, `Google Pay`, `Paytm`, `BHIM` + discovered apps), and launches the chosen app via `ActivityResultContracts.StartActivityForResult()`. Only when `handleUpiPaymentResult` sees `parsed.isSuccess == true` does it confirm bookings, unlock QR passes, sync Darshan slots, and clear Cart!
  4. **`CONFIRMATION` ("Done"):** Displays verified bank reference, UPI app used, and Pass Vault shortcut.

### 12.8 `AiPlannerViewModel.kt`, `AiYatraWizardScreen.kt` & `SmartItineraryScreen.kt` (`ui/planner/`)
- **`AiPlannerViewModel.kt`:** Controls origin city, drag-reorderable temple selection, days, adults/seniors, budget, transport mode (`AiPlannerInputState`), invokes AWS Lambda/offline fallback (`AiPlannerRepository`), and provides live post-generation mutations (`moveLegWithinDay`, `moveLegAcrossDays`, `editLeg`, `addLeg`, `removeLeg`, `editDayTitle`), batch Cart export (`Add Trip to Cart & Checkout`), and Firestore draft persistence (`trips/{tripId}`).
- **`AiYatraWizardScreen.kt`:** Clean setup wizard for choosing departure city, dragging stop order, adjusting passenger/budget constraints, and launching route generation or manual editing.
- **`SmartItineraryScreen.kt`:** Draws `VisualRouteMapCanvas` (curved saffron path + day pins), `BudgetBar`, interactive draggable `DayItineraryCard` legs (`detectVerticalDragGestures` handle), `EditOrAddLegDialog`, and 1-tap Cart export.

### 12.9 `MyTripsViewModel.kt`, `MyTripsScreen.kt` & `DigitalPassDialog.kt` (`ui/trips/`)
- **`MyTripsViewModel.kt`:** Streams user bookings, trips, and shrine images; enforces `BookingCategoryTab` (`All`, `Darshan`, `Stays`, `Transport`) and `BookingStatusFilter` (`UPCOMING("Active")`, `PAST("Past")`, `CANCELED("Canceled")`); advances Rapido-style booking stages and opens `DigitalPassDialog`.
- **`MyTripsScreen.kt`:** Responsive Bookings Vault with clean single-line header (`weight(1f)` + ellipsis), single-line `13.sp` tabs, `FlowRow` card action footers with `weight(1f)` primary CTA preventing small-screen clipping, and Saved Yatra Plans summaries.
- **`DigitalPassDialog.kt`:** Full-screen pass viewer displaying `DigitalTicketPassCard`, traveler list, locked/unlocked QR canvas, and quick **"Pay Now"** button for unpaid pending bookings.

## Chapter 13 — Edge-AI CCTV (`cctv/`): Python Vision, Hysteresis & OpenVINO

### 13.1 Plain-English Overview

Inside busy shrines, knowing *how many people are inside right now* prevents dangerous queue bottlenecks before they happen. **Temple Crowd Sentinel (`cctv/`)** turns ordinary control-room computers connected to CCTV cameras into an automatic privacy-safe people counter:

- It spots anonymous person silhouettes (`class 0 = person`), **never saves biometric faces**, draws two invisible doorway tripwires (`L1` and `L2`), counts entries and exits smoothly without double-counting hovering devotees, tracks inside hall presence (`ROI`), and syncs live totals to both the **guard desktop console** and every **Pilgrim phone**.

### 13.2 Standalone Script, Cloud Data Seeder, Profiles & Model Manager

#### 1. `cctv/main.py`
- Minimal standalone single-camera counter (`YOLO("yolo26n.pt")`, `OpenCV VideoCapture`, horizontal crossing lines `OUTER_Y=140`, `INNER_Y=220`) useful for rapid webcam or DroidCam URL testing outside Electron.

#### 2. `cctv/ingest.py`
- **Real-World Cloud Data Seeder:** Pulls live Indian Railways routes (`datameet/railways/trains.json` on GitHub), queries real hotels & guest houses around every temple GPS coordinate via **OpenStreetMap Overpass API** (`overpass.private.coffee` / `overpass-api.de`), bundles 12 iconic temples (`STATION_TO_CITY`), Trust Dharamshalas, buses, flights, cab pricing, and `live_crowd`, and batch-uploads ~250–350 Firestore documents via `firebase_admin`.

#### 3. `cctv/profiles/2cam_gate_setup.json`, `3cam_temple_setup.json` & `cctv/python/requirements.txt`
- Reusable JSON camera presets pre-configuring entry/exit/hall gates, capacities, and normalized line coordinates, alongside pinned Python dependencies (`ultralytics>=8.3.0`, `opencv-python>=4.10.0`, `fastapi>=0.115.0`, `uvicorn[standard]>=0.32.0`, `websockets>=13.0`, `pydantic>=2.9.0`, `openvino>=2024.6.0`, `numpy>=2.0.0`, `firebase-admin>=6.5.0`).

#### 4. `cctv/python/models_manager.py`
- Scans `cctv/` for PyTorch `.pt` weights and OpenVINO IR directories (`yolo26n_openvino_model/{metadata.yaml, yolo26n.xml, yolo26n.bin}`), automatically selects OpenVINO first via `pick_default_model()`, reads static `imgsz` shapes (`get_openvino_imgsz()`), and exports `.pt` models to OpenVINO IR (`export_openvino_model()`).

### 13.3 Anti-Double-Count Hysteresis Math (`cctv/python/counter_engine.py`)

A single threshold line fails when a person pauses on top of the line — triggering `+1 IN, +1 OUT, +1 IN` continuously! **`CounterEngine`** eliminates bounce jitter completely using a **Dual-Line Hysteresis Dead-Band**:

```text
Normalized Axis (0.0  ───────────────────────────────────────────►  1.0)

    ZONE_OUTER                HYSTERESIS DEAD-BAND                ZONE_INNER
   [pos < low]           [low  <=  pos  <=  high]                 [pos > high]
                       (confirmed_zone HOLDS; standing
                        inside dead-band NEVER counts!)

  Example: line_outer = 0.38, line_inner = 0.62
  • Track walks Outer -> Dead-Band -> Inner  ==>  +1 ENTRY  (1.2s cooldown lock)
  • Track walks Inner -> Dead-Band -> Outer  ==>  +1 EXIT   (1.2s cooldown lock)
```

#### Zone Transition State Machine (`TrackState`)
| Previous `confirmed_zone` | New `zone` | Cooldown (`>=1.2s`) | Event | `count_entry` | `count_exit` | `bidirectional` |
|---|---|---|---|---|---|---|
| `None` | `"outer"` or `"inner"` | N/A | Initial anchor | `0` | `0` | `0` |
| `"outer"` | `None` (inside dead-band) | N/A | Hold `"outer"` | `0` | `0` | `0` |
| `"outer"` | `"inner"` | Yes | **ENTRY** | **`+1 Entry`** | Ignored | **`+1 Entry`** |
| `"inner"` | `"outer"` | Yes | **EXIT** | Ignored | **`+1 Exit`** | **`+1 Exit`** |
| Same zone | Same zone | N/A | Stationary | `0` | `0` | `0` |

- Also evicts stale IDs after `stale_ttl_sec = 8.0s` so RAM remains flat over 24/7 uptime, and checks `RoiConfig` containment `[x1..x2] × [y1..y2]` when `duty == "count_present"`.

### 13.4 3-Thread Decoupled Camera Pipeline (`cctv/python/camera_worker.py`)

```mermaid
flowchart LR
    T1["Thread 1: _grab_loop\n(DSHOW MJPG / RTSP TCP 5s timeout /\nDroidCam HTTP / Looping MP4)"] -->|"_latest_raw_frame + seq"| T2["Thread 2: _infer_loop\n(Shared _infer_lock + YOLO.predict +\nDirect BYTETracker + CounterEngine)"]
    T1 -->|"_latest_raw_frame"| T3["Thread 3: _render_loop\n(Draws Boxes, Track IDs, L1/L2 Lines & ROI\nEncodes JPEG at preview_fps = 18 Hz)"]
    T2 -->|"_latest_tracks & counts"| T3
    T3 -->|"on_frame Callback"| WS["FastAPI WS /ws/stream"]
```

- **Thread 1 (`_grab_loop`):** Smart `_open_capture` supports USB `CAP_DSHOW` (`MJPG`), `rtsp_transport;tcp` (`5s` timeout), HTTP DroidCam feeds (stripping incompatible RTSP env flags), looping `.mp4` videos, and `2.0s` auto-reconnects.
- **Thread 2 (`_infer_loop`):** Runs strided `YOLO.predict(classes=[0])` behind a shared `_infer_lock` and passes raw detections directly into `BYTETracker` + `CounterEngine`, avoiding heavy BoT-SORT optical-flow overhead.
- **Thread 3 (`_render_loop` & `CameraManager`):** Renders HUD overlays cleanly and encodes JPEGs at `preview_fps` (`18 Hz`). `CameraManager` aggregates `total_entries`, `total_exits`, `calculated_inside`, `live_present_count`, `effective_occupancy` (`auto` \| `calculated` \| `present`), `occupancy_pct`, and `alert_level`.

---

## Chapter 14 — CCTV Server (`cctv/python/`): FastAPI REST, Binary WebSockets & Admin Bridge

### 14.1 `cctv/python/config_store.py`
- Uses `threading.RLock()` and atomic temp-file writes (`tmp -> os.replace`) to persist `cctv/.runtime_state.json` (`GlobalSettings`, `List[CameraConfig]`, `active_temple_id`) and manage JSON camera profiles (`cctv/profiles/*.json`).

### 14.2 `cctv/python/firebase_admin_bridge.py`
- Initializes `firebase_admin` from `cctv/serviceAccountKey.json`.
- Implements salted SHA-256 (`sha256_salted`) operator authentication (`operator_auth`), isolated temple/camera CRUD, atomic `time_slots` & `tickets` lifecycle transitions (`Booked -> Checked-In -> Exited`), alert creation/resolution, and **dual-schema crowd publishing** (`temples/{id}/crowd_telemetry/live_status` + `live_crowd/{id}`).

### 14.3 `cctv/python/backend.py` (FastAPI HTTP + Binary WebSocket Server)

Runs on `http://127.0.0.1:8765` (with interactive Swagger docs at `/docs`):

| Endpoint Category | Exact Registered Endpoints |
|---|---|
| **System Health & Settings** | `GET /api/health`, `GET /api/state`, `PATCH /api/settings`, `POST /api/counters/reset` |
| **Models & Profiles** | `GET /api/models`, `POST /api/models/export-openvino`, `GET/POST/DELETE /api/profiles*` |
| **Cameras & Calibration** | `GET/POST /api/cameras`, `PUT/DELETE /api/cameras/{cam_id}`, `POST /api/cameras/{cam_id}/start`, `/stop`, `GET /api/cameras/{cam_id}/snapshot`, `POST /api/cameras/probe-snapshot`, `POST /api/cameras/sync-temple` |
| **Admin Firestore Bridge** | `/api/fs/temple/create`, `/capacity`, `/cameras/save\|toggle\|delete`, `/slots/save`, `/tickets/issue\|transition`, `/alerts/create\|status`, `/telemetry/publish`, `/auth/sign-in\|register-temple\|update-credentials` |

#### Binary WebSocket Packet Layout (`WS /ws/stream`)
```text
[ 4 bytes: headerLen (uint32 big-endian) ]
[ headerLen bytes: UTF-8 JSON (camera FPS/counts + temple summary) ]
[ remaining bytes: Raw compressed JPEG image bytes ]
```
Sending raw JPEG bytes alongside compact JSON cuts CPU overhead and eliminates ~33% Base64 size bloat across multi-camera streams.

---

## Chapter 15 — Temple Control Console (`cctv/electron/`): Desktop Shell, Service & React UI

### 15.1 Desktop Shell, Configuration & Dual-Mode Service

| File Path | Responsibilities & Key Mechanics |
|---|---|
| `cctv/electron/package.json` | Defines React `18.3.1`, Electron `33.3.1`, Vite `6.0.11`, Firebase Web SDK `13.5.0`, Tailwind `3.4.17`. |
| `cctv/electron/main.js` & `preload.js` | Finds Python (`.venv` or PATH), spawns `uvicorn backend:app` cleanly on `127.0.0.1:8765`, waits for `/api/health`, creates the secure `BrowserWindow` (`contextIsolation: true`), kills Python cleanly on quit, and exposes safe IPC helpers (`window.templeAPI`). |
| `cctv/electron/{index.html,vite.config.js,tailwind.config.js,postcss.config.js}` & `src/{main.jsx,index.css}` | Vite bundle configuration, Tailwind utility stylesheet, and React DOM root entry. |
| `cctv/electron/src/utils/constants.js` & `src/firebase/config.js` | Shared camera duties (`count_entry`, `count_exit`, `bidirectional`, `count_present`), badge colors, and Firebase Web config (`piligrimage-b1e49`). |
| `cctv/electron/src/firebase/templeService.js` | Streams `temples`, `cameras`, `time_slots`, `tickets`, `crowd_telemetry`, `security_alerts`, and `operator_auth`. Probes `/api/health` (`firebase_admin_ready`) and automatically falls back from Web Firestore SDK to FastAPI `/api/fs/*` Admin Bridge if client rules raise `permission-denied`. |
| `cctv/electron/src/App.jsx` | Root control room state coordinator: enforces `TempleLoginScreen` authentication, decodes binary `WS /ws/stream` JPEG packets into object URLs, syncs temple camera configs into Python, pushes throttled telemetry to Firestore, triggers critical overcrowding alerts, and swaps dashboard tabs. |

### 15.2 Control Room Pages & Components (`src/pages/` & `src/components/`)

#### Pages (`cctv/electron/src/pages/`)
- **`DashboardPage.jsx`:** Temple KPIs (Inside Count, Total Entries, Exits, Active Cameras, Hall Occupancy %), critical alert banner, and camera monitor status list.
- **`SlotsTicketsPage.jsx`:** **Live Two-Way Mobile <-> Admin Portal!** Displays total slot capacity, total booked devotees, and `mobileTicketsCount` (`source: "mobile-app"`). Creates/edits/closes `time_slots`, seeds starter defaults, issues counter tickets, and transitions pilgrim tickets (`Booked -> Checked-In -> Exited`).
- **`SecurityAlertsPage.jsx`:** Manages Warning/Critical overcrowding alerts with Acknowledge, Guard Dispatch note logging, and Resolve actions.

#### React Components (`cctv/electron/src/components/`)
- **`AppIcons.jsx` (`+ 12 icons in src/assets/icons/`):** Renders custom icons & diya animation (`cctv-camera.png`, `diya.mp4`, `entry.png`, `exit.png`, `hall.png`, `padlock.png`, `people.png`, `praying-hands.png`, `security-guard.png`, `tasbih.png`, `temple.png`, `ticket.png`).
- **`TopSummaryBar.jsx`:** Persistent top bar displaying active temple name, occupancy bar, CV server indicator, temple switcher, settings, and operator credential triggers.
- **`CameraGrid.jsx` & `CameraCard.jsx`:** Responsive mosaic + single camera monitors displaying live decoded JPEG feeds, FPS readouts, `LIVE`/`RECONNECTING` state, Start/Stop buttons, and counter reset controls.
- **`CameraConfigApp.jsx`, `CameraFormModal.jsx`, `LineCalibrationCanvas.jsx`, `ProfilesDrawer.jsx`, `SettingsModal.jsx`:** Camera setup suite — probe calibration snapshots (`POST /api/cameras/probe-snapshot`), visually drag `L1`/`L2` lines or `ROI` boxes on HTML5 `<canvas>`, manage JSON workspace profiles, export OpenVINO IR models, and tune capacity/alert thresholds.
- **`TempleLoginScreen.jsx`, `TempleSelectorModal.jsx`, `ChangeCredentialsModal.jsx`:** Per-temple salted SHA-256 authentication, shrine workspace creation/switching, and operator password rotation.

---

## Chapter 16 — Automated Tests & Complete Setup Runbook

### 16.1 Verified Automated Test Suites

1. **Android Gradle Unit Tests (`:app:testDebugUnitTest` — `6 passed, 0 skipped, 0 failed`):**
   - `mobile/app/src/test/java/com/yatrasetu/app/CheckoutAndPaymentLogicTest.kt` (`5` tests):
     1. `qrPassRemainsLockedWhilePaymentPendingAndUnlocksAfterPaid`
     2. `merchantPayeeNumberAndFiveMinuteTimerMatchRequirements` (`9381254685`, `9381254685@ybl`, `300,000 ms`)
     3. `checkoutUiStateComputesTotalsAndFormattedFiveMinuteTimer` (`3%` taxes, `"04:59"`, `"00:00"`)
     4. `templeTimeSlotComputesRemainingSeatsAndAdminClosedOrFullState`
     5. `upiResponseRequiresStrictSuccessAndRejectsFailurePendingOrCancel` (proves `parseUpiPaymentResponse` succeeds strictly on `RESULT_OK` + `SUCCESS`/`00` and rejects `FAILURE`, `SUBMITTED`, `RESULT_CANCELED`, and empty `RESULT_OK`)
   - `ExampleUnitTest.kt` (`1` sanity check) and `ExampleInstrumentedTest.kt` (`androidTest` harness).
2. **Python CV & Backend Tests (`cctv/python/`):**
   - `test_counter_engine.py`: tests dual-line hysteresis dead-band across horizontal/vertical/reverse directions, ROI presence checks, cooldown locking, and Firestore helpers.
   - `test_backend_e2e.py`: boots real FastAPI `backend.py` + `uvicorn` against synthetic `.mp4` video, verifies temple camera isolation swap, and decodes binary `WS /ws/stream` packets.

### 16.2 Step-by-Step Build & Execution Commands

```powershell
# 1. Build Android Debug APK & Execute All Unit Tests
cd D:\piligrimage\mobile
.\gradlew.bat app:assembleDebug app:testDebugUnitTest --console=plain

# 2. Setup Python AI Environment (cctv/)
cd D:\piligrimage\cctv
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r python\requirements.txt

# 3. Seed Cloud Firestore Catalog (Real Railways, OSM Hotels, 12 Temples & Live Crowd)
python ingest.py

# 4. Launch Electron + React Control Room Console (auto-spawns FastAPI Server on :8765)
cd D:\piligrimage\cctv\electron
npm install
npm run dev

# 5. Execute Python CV & End-to-End Tests
cd D:\piligrimage\cctv\python
..\.venv\Scripts\python.exe -m unittest test_counter_engine.py test_backend_e2e.py
```

---

## Chapter 17 — Troubleshooting, Secret Hygiene & Complete Repository Index

### 17.1 Quick Troubleshooting Table

| Symptom | Root Cause | Resolution |
|---|---|---|
| UPI button reports selected app missing | Testing on an emulator without PhonePe/GPay/Paytm installed | Use a physical Android phone with UPI apps installed; verify `<queries>` in `AndroidManifest.xml`. |
| Ticket stays `PAYMENT PENDING` with locked QR | Payment cancelled, declined, pending, or closed without `SUCCESS` | Security safeguard working properly! Retry UPI payment returning `RESULT_OK` + `SUCCESS`/`00`. |
| Temple initially has no time slots | Admin subcollection empty on a newly created temple | `DarshanBookingScreen` automatically runs `seedStarterTimeSlotsIfEmpty()`, or operator adds slots in `SlotsTicketsPage.jsx`. |
| Electron gets `permission-denied` | Strict Firestore rules without Client Auth | Ensure `cctv/serviceAccountKey.json` exists so `firebase_admin_bridge.py` executes privileged Admin writes. |
| Slow CCTV FPS on CPU laptop | PyTorch `.pt` inference at stride `1` | Export/select `yolo26n_openvino_model`, set `imgsz = 480`, `frame_stride = 2..3`. |

### 17.2 Git Secret Protection Policy

Never commit credentials or local runtime state: `.gitignore` excludes `cctv/serviceAccountKey.json`, `mobile/local.properties`, `*.keystore`, `*.jks`, `.env`, `cctv/.runtime_state.json`, `cctv/.ultralytics/`, and `node_modules/`.

### 17.3 Complete Verified File Index (`D:\piligrimage`)

- **Root:** `.gitignore` • `README.md` • `PROJECT_DOCUMENTATION.md` • `PROJECT_DOCUMENTATION.pdf`
- **Mobile Gradle & Config:** `settings.gradle.kts` • `build.gradle.kts` • `gradle.properties` • `gradle/libs.versions.toml` • `app/build.gradle.kts` • `app/google-services.json` • `app/keepRules/rules.keep` • `app/src/main/AndroidManifest.xml`
- **Mobile Core & Data:** `MainActivity.kt` • `config/AppConfig.kt` • `di/AppContainer.kt` • `domain/model/Models.kt` • `data/local/PreferencesManager.kt` • `data/remote/TripPlannerApi.kt` • `data/repository/AuthRepository.kt` • `data/repository/CatalogRepository.kt` • `data/repository/CartRepository.kt` • `data/repository/BookingRepository.kt` • `data/repository/AiPlannerRepository.kt` • `data/repository/CommunityRepository.kt` • `data/seed/FirestoreSeeder.kt`
- **Mobile UI Theme, Icons & Nav:** `ui/theme/Color.kt` • `ui/theme/Shape.kt` • `ui/theme/Theme.kt` • `ui/theme/Type.kt` • `ui/icons/PilgrimIcons.kt` • `ui/icons/PilgrimAssetIcon.kt` • `ui/navigation/YatraNavGraph.kt`
- **Mobile Components:** `ui/components/ActiveTicketCard.kt` • `ui/components/BentoServiceTile.kt` • `ui/components/BudgetBar.kt` • `ui/components/DigitalTicketPassCard.kt` • `ui/components/FloatingPillBottomBar.kt` • `ui/components/LiveCrowdPulseBadge.kt` • `ui/components/TemplePhotoBanner.kt` • `ui/components/UpiPaymentSection.kt`
- **Mobile Screens & ViewModels:** `ui/auth/WelcomeSplashScreen.kt` • `ui/auth/GoogleSignInHelper.kt` • `ui/auth/AuthViewModel.kt` • `ui/auth/AuthScreen.kt` • `ui/profile/ProfileViewModel.kt` • `ui/profile/ProfileSheet.kt` • `ui/explore/ExploreViewModel.kt` • `ui/explore/ExploreScreen.kt` • `ui/explore/TempleDetailScreen.kt` • `ui/services/ServicesViewModel.kt` • `ui/services/ServicesHubScreen.kt` • `ui/services/DarshanBookingScreen.kt` • `ui/services/StayBookingScreen.kt` • `ui/services/TrainBookingScreen.kt` • `ui/services/CabBookingScreen.kt` • `ui/services/BusAndFlightBookingScreens.kt` • `ui/checkout/CheckoutViewModel.kt` • `ui/checkout/CheckoutCartScreen.kt` • `ui/planner/AiPlannerViewModel.kt` • `ui/planner/AiYatraWizardScreen.kt` • `ui/planner/SmartItineraryScreen.kt` • `ui/trips/MyTripsViewModel.kt` • `ui/trips/MyTripsScreen.kt` • `ui/trips/DigitalPassDialog.kt` • `ui/community/CommunityViewModel.kt` • `ui/community/CommunityScreen.kt`
- **Mobile Tests & Resources:** `src/test/java/com/yatrasetu/app/CheckoutAndPaymentLogicTest.kt` • `src/test/java/com/example/piligrimage/ExampleUnitTest.kt` • `src/androidTest/java/com/example/piligrimage/ExampleInstrumentedTest.kt` • `assets/icons/*` (48 custom icons) • `res/values/{colors,font_certs,strings,themes}.xml` • `res/xml/{backup_rules,data_extraction_rules}.xml` • `res/drawable/ic_launcher_background.xml` • `res/drawable-nodpi/ic_launcher_foreground.png` • `res/mipmap-*/ic_launcher*.webp`
- **CCTV Python & AI:** `cctv/main.py` • `cctv/ingest.py` • `cctv/firestore.rules` • `cctv/README.md` • `cctv/yolo26n.pt` • `cctv/yolo26n_openvino_model/{metadata.yaml,yolo26n.bin,yolo26n.xml}` • `cctv/profiles/{2cam_gate_setup,3cam_temple_setup}.json` • `cctv/python/{requirements.txt,config_store.py,models_manager.py,counter_engine.py,camera_worker.py,firebase_admin_bridge.py,backend.py,test_counter_engine.py,test_backend_e2e.py}`
- **CCTV Electron & React:** `cctv/electron/{package.json,main.js,preload.js,index.html,postcss.config.js,tailwind.config.js,vite.config.js}` • `cctv/electron/src/{main.jsx,index.css,App.jsx,utils/constants.js,firebase/config.js,firebase/templeService.js}` • `cctv/electron/src/pages/{DashboardPage.jsx,SlotsTicketsPage.jsx,SecurityAlertsPage.jsx}` • `cctv/electron/src/components/{AppIcons.jsx,CameraCard.jsx,CameraConfigApp.jsx,CameraFormModal.jsx,CameraGrid.jsx,ChangeCredentialsModal.jsx,LineCalibrationCanvas.jsx,ProfilesDrawer.jsx,SettingsModal.jsx,TempleLoginScreen.jsx,TempleSelectorModal.jsx,TopSummaryBar.jsx}` • `cctv/electron/src/assets/icons/*` (12 icons & `diya.mp4`)

## Chapter 18 — Beginner's Visual Glossary & Everyday Code Analogies

### 18.1 Plain-English Guide to Every Concept in This Project

Even if you have **never written a single line of code before**, this chapter explains every technical term used across **Pilgrim** in crystal-clear everyday words.

#### 1. What Is an **App Screen (UI)** vs a **ViewModel** vs a **Repository**?
Think of a clean restaurant kitchen:
- **Screen (`ExploreScreen.kt`, `CheckoutCartScreen.kt`):** This is the **dining table** you sit at and look at — the pretty white plates, orange buttons, photos, and text. Screens should ONLY show pictures and tell the kitchen when you tap a button.
- **ViewModel (`ExploreViewModel.kt`, `CheckoutViewModel.kt`):** This is your **waiter**. The waiter holds your order pad (`ExploreUiState`, `CheckoutUiState`), runs back to the kitchen when you tap `"Book"` or `"Pay"`, remembers what you picked if you rotate your phone, and brings clean plates out to the screen!
- **Repository (`BookingRepository.kt`, `CatalogRepository.kt`):** This is the **chef inside the kitchen** talking directly to the cloud fridge (**Cloud Firestore**), local phone pantry (**DataStore**), and outside delivery vans (**AWS Lambda**).

#### 2. What Is **Jetpack Compose**?
Imagine building houses out of **smart magnetic LEGO bricks** (`Row`, `Column`, `Surface`, `Button`, `Text`, `FlowRow`). Instead of redrawing the entire house every time someone walks inside, each LEGO brick watches one piece of live data (`StateFlow`). If a temple queue changes from `15 mins` to `22 mins`, ONLY that tiny text brick updates cleanly!

#### 3. What Is **`StateFlow` & Coroutines**?
- **Coroutine:** A helpful background worker carrying heavy bags (like downloading temple photos or asking Cloud Firestore for slots) **without blocking the waiter at your table**, so buttons never freeze.
- **`StateFlow`:** A live radio station broadcasting updates. Whenever the temple control room changes a Darshan slot status from `"Open"` to `"Full"`, `CatalogRepository` broadcasts it, and `DarshanBookingScreen` updates instantly!

#### 4. What Is **Cloud Firestore**?
Think of Firestore like a **giant magic whiteboard in the sky** divided into labeled boxes (**Collections** like `temples`, `bookings`, `time_slots`). Anyone with permission writing on that cloud whiteboard makes the update appear immediately on every phone and control room laptop watching it — AND Pilgrim keeps a **`100 MB` offline copy** stored on your phone (`AppConfig.kt`) so your passes still open inside thick stone shrine walls!

#### 5. What Is an **API** & **JSON**?
- **JSON:** A tidy shopping receipt written with `"label": value` pairs (for example `"totalAmountInr": 3090`, `"status": "PAID"`). Humans, Android apps, Python servers, React web pages, and AWS cloud computers all speak JSON fluently!
- **REST API:** A menu of neat requests (like ordering from a counter: `GET /api/state`, `POST /api/cameras/start`). **AWS Lambda** acts like a cloud calculator API answering trip planning requests in JSON.

#### 6. What Is **Google Credential Manager**?
Instead of forcing families to invent and forget brand-new passwords, Android's official **Credential Manager** pops up your signed-in Google account chooser cleanly, verifies your cryptographic ID token with Firebase Auth, and fills in your **profile photo, name, email, and linked phone number** automatically (`GoogleSignInHelper.kt`).

#### 7. What Is **UPI `ActivityResult` Verification** (Why No Fake Success Buttons)?
When you tap **PhonePe**, **Google Pay**, **Paytm**, or **BHIM** inside Checkout (`UpiPaymentSection.kt`), Pilgrim hands Android an official sealed payment slip (`StartActivityForResult` **without** `FLAG_ACTIVITY_NEW_TASK`) for `+91 9381254685`. Android pauses Checkout cleanly while PhonePe/GPay opens, then hands back an official signed bank string (`Status=SUCCESS&responseCode=00` or `Status=FAILURE` / `RESULT_CANCELED`). Only `SUCCESS` unlocks QR passes and increments Darshan slots!

#### 8. What Are **YOLO26n**, **OpenVINO**, and **ByteTrack**?
- **YOLO26n:** A fast computer-vision eye trained to draw boxes around human beings (`class 0 = person`), ignoring suitcases, trees, or walls.
- **Intel OpenVINO IR:** Translates YOLO neural weights into optimized Intel CPU instructions (`yolo26n.xml` + `.bin`) so normal temple office laptops run ~2×–3× faster without expensive gaming GPUs!
- **ByteTrack (`BYTETracker`):** Pins a sticky temporary ID (`#1`, `#2`, `#3`) onto each spotted person across video frames so someone walking slowly across a doorway isn't counted 30 times per second!

#### 9. What Is **Hysteresis (`L1` / `L2` Dead-Band)**?
Imagine a doorway with **two chalk lines** 2 feet apart instead of one single chalk line:
- Crossing **outside -> inside** requires walking past BOTH chalk lines cleanly -> `+1 Entry`.
- Hovering or wobbling between the two chalk lines changes **nothing**, eliminating false double counts completely (`counter_engine.py`)!

#### 10. What Is a **Binary WebSocket (`WS /ws/stream`)**?
Normal web pages load one request and hang up. A **WebSocket** keeps a wide open two-way telephone pipe between the Python AI engine and Electron control monitor. Packing compact JSON stats + raw JPEG image bytes directly in binary skips bloated Base64 text encoding so multiple camera feeds stream smoothly at `18 FPS`.

---

## Chapter 19 — Mobile App Screen-by-Screen UI Blueprints & State Contracts

### 19.1 Screen-to-ViewModel Architecture Map

| Route / Screen | ViewModel Class | State Class | Core User Actions |
|---|---|---|---|
| Onboarding (`WelcomeSplashScreen`) | `AuthViewModel` | Preferences Flag | Swipe 4 guide slides, choose language (`en`/`te`/`hi`/`ta`), mark completed |
| Login (`AuthScreen`) | `AuthViewModel` | `AuthUiState` | Continue with Google (Credential Manager) OR Email/Password login/signup |
| Home (`ExploreScreen`) | `ExploreViewModel` | `ExploreUiState` | Search temples, open Services/Cart/Alerts, tap quick actions, browse Featured & Popular temples |
| Shrine Detail (`TempleDetailScreen`) | `ExploreViewModel` | `Temple` + `LiveCrowd` | View live CCTV crowd wait, tap **Date Chips** to check forecast wait, open Darshan/Stays/Planner |
| Services (`ServicesHubScreen`) | `ServicesViewModel` | `ServicesUiState` | Browse directory, open Cart, jump to Rides, Hotels, Trains, Buses, Flights, Darshan |
| Darshan (`DarshanBookingScreen`) | `ServicesViewModel` | `darshanTimeSlots` | Pick shrine, live admin slot (`Open`/`Filling Fast`/`Full`/`Closed`), date, count, seniors -> Add to Cart / Pay |
| Stays (`StayBookingScreen`) | `ServicesViewModel` | `stays` | Filter pure-veg/senior/OSM stays or custom stay -> choose nights/rooms -> Add to Cart / Pay |
| Trains (`TrainBookingScreen`) | `ServicesViewModel` | `trains` | Search stations, swap routes, pick class (`SL`/`3A`/`2A`/`1A`/`CC`), custom trains -> Add to Cart / Pay |
| Cabs (`CabBookingScreen`) | `ServicesViewModel` | `cabPricing` | Pick Bike Moto / Auto / Sedan / SUV, distance slider, pickup/drop -> Add to Cart / Pay |
| Buses & Flights (`BusAndFlightBookingScreens`) | `ServicesViewModel` | `buses` / `flights` | Search intercity coach or flight routes + custom corridor -> Add to Cart / Pay |
| Checkout (`CheckoutCartScreen`) | `CheckoutViewModel` | `CheckoutUiState` | Step 1 Cart -> Step 2 Travelers & Prefs -> Step 3 `05:00` Timer + Strict UPI Launch -> Step 4 Done |
| Trip Setup (`AiYatraWizardScreen`) | `AiPlannerViewModel` | `AiPlannerUiState` | Choose origin city, drag temple stop order, set pax/seniors/budget -> Optimize / Edit Manually |
| Draggable Board (`SmartItineraryScreen`) | `AiPlannerViewModel` | `LambdaPlanResponse` | Drag stops vertically across days, edit/add/remove legs, watch `BudgetBar` -> Push to Cart / Save |
| Bookings (`MyTripsScreen`) | `MyTripsViewModel` | `MyTripsUiState` | Filter All/Darshan/Stays/Transport + Active/Past/Canceled, advance stage, Pay Pending, View QR |
| Pass Viewer (`DigitalPassDialog`) | `MyTripsViewModel` | `BookingRecord` | Inspect traveler manifest, view OTP/PIN/PNR, scan unlocked QR or trigger unpaid Pay Now |
| Community (`CommunityScreen`) | `CommunityViewModel` | `CommunityUiState` | Search/sort posts (`Newest`/`Most Liked`), publish gate wait updates, like, comment, 1-tap SOS |
| Profile (`ProfileSheet`) | `ProfileViewModel` | `ProfileUiState` | View Google avatar, edit phone/age/emergency contact, manage Co-Travelers, Dark Mode, Large Text, Language, Feedback, Logout |

### 19.2 Responsive Layout Hardening Across Screens

To ensure crisp, market-ready appearance across narrow (`320–360dp`) phones, large phones, and Senior Large-Text mode (`1.14×`):
1. **Header Overflow Guards:** Top bars in `ExploreScreen`, `MyTripsScreen`, `ServicesHubScreen`, `SmartItineraryScreen`, and `CheckoutCartScreen` place `Modifier.weight(1f)` on primary titles with `maxLines = 1, overflow = TextOverflow.Ellipsis` and mark trailing pills (`Cart (n)`, `+ Book`) with `softWrap = false, maxLines = 1`.
2. **Wrapping Card Footers (`FlowRow`):** Booking action bars inside `MyTripsScreen` (`ReplicatedBookingCard`) separate status badge + `"Cancel"` cleanly above a responsive `ExperimentalLayoutApi` `FlowRow` pairing optional secondary stage buttons with a `Modifier.weight(1f)` primary CTA (`Pay ₹...` or `View Ticket`).
3. **Single-Line Navigation Tabs:** `FloatingPillBottomBar` uses compact 1-word labels (`Home`, `Trips`, `Planner`, `Community`, `Profile`) at `10.sp` (`softWrap = false`) and `MyTripsScreen` category tabs use `13.sp` (`softWrap = false`).

## Chapter 20 — Complete File-by-File Code Encyclopaedia: Mobile Core, Data & UI (`mobile/`)

Every source file under `D:\piligrimage\mobile\` is broken down individually below in plain terms alongside its exact technical responsibilities.

### 20.1 Build, Manifest & Application Entry

#### 1. `mobile/settings.gradle.kts` & `mobile/build.gradle.kts` & `mobile/gradle.properties`
- **Simple Role:** Opens the Android workspace (`rootProject.name = "piligrimage"`), configures official Maven/Google plugin mirrors, sets `2048 MB` JVM build memory (`-Xmx2048m`), enables AndroidX + non-transitive R classes, and declares shared Gradle plugin versions.

#### 2. `mobile/gradle/libs.versions.toml` & `mobile/app/build.gradle.kts`
- **Simple Role:** Centralizes every dependency version (`AGP 9.5.3`, `Kotlin 2.5.0`, `Compose BOM 2026.02.01`, `Firebase BOM 35.2.0`, `Credentials 1.6.0`, `Retrofit 2.11.0`, `Coil 2.7.0`, `JUnit 4.13.2`), configures package `com.example.piligrimage` (`minSdk 24`, `compileSdk 37`, `targetSdk 37`), enables Compose, activates R8 release shrinking, and applies `keepRules/rules.keep` + `google-services.json`.

#### 3. `mobile/app/src/main/AndroidManifest.xml` & `res/values/strings.xml`
- **Simple Role:** Sets display name **`Pilgrim`**, binds custom launcher icons (`ic_launcher`), requests `INTERNET` + `ACCESS_NETWORK_STATE`, and declares `<queries>` packages & URI schemes (`upi`, `phonepe`, `tez`, `paytmmp`) so Android 11+ (`API 30+`) allows querying installed UPI apps.

#### 4. `mobile/app/src/main/java/com/example/piligrimage/MainActivity.kt`
- **Simple Role:** Single-Activity entry gatekeeper. Enables edge-to-edge system bars, lazily constructs `AppContainer`, observes `appUiSettings` + `hasCompletedOnboarding`, wraps UI in `YatraSetuTheme`, clears Google Credential state on logout, and routes cleanly between Loading Spinner, 4-slide `WelcomeSplashScreen`, `AuthScreen`, and `YatraMainShell`.

#### 5. `mobile/app/src/main/java/com/yatrasetu/app/config/AppConfig.kt` & `di/AppContainer.kt`
- **Simple Role:** `AppConfig` stores AWS Lambda URLs, `HTTP_TIMEOUT_SECONDS = 20L`, and double-checked `ensureFirestorePersistence()` configuring the **`100 MB` persistent offline cache**. `AppContainer` serves as a lightweight manual DI graph instantiating all shared repositories, API clients, and local preferences cleanly.

### 20.2 Theme & Custom Asset Icons

#### 6. `ui/theme/Color.kt`, `Type.kt`, `Shape.kt`, `Theme.kt`
- **Simple Role:** Defines Pure White (`#FFFFFF`) & Pure Alabaster (`#FAFAFA`) surfaces, Saffron/Jewel accents (`SacredSaffron`, `SacredForestJade`, `RoyalViolet`, `AzureTeal`, `VermilionCrimson`), Dark Mode color scheme, rounded shape tokens, and `YatraTypography(largeText)` (`1.14×` Senior accessibility scale).

#### 7. `ui/icons/PilgrimIcons.kt` & `PilgrimAssetIcon.kt`
- **Simple Role:** Holds fallback Compose `ImageVector` shapes (`PilgrimIcons`) and loads all **48 full-color custom PNG/WebP icon assets** from `mobile/app/src/main/assets/icons/` (`PilgrimAssetIcon.kt`) using `BitmapFactory` downsampling and `ConcurrentHashMap` caching.

### 20.3 Models, Local Store & Cloud Networking (`domain/`, `data/`)

#### 8. `domain/model/Models.kt`
- **Simple Role:** Master dictionary declaring enums (`AppLanguage`, `ServiceType`), catalog records (`Temple`, `TempleTimeSlot`, `Train`, `Bus`, `Flight`, `Stay`, `PilgrimGuide`, `CabPricingConfig`, `LiveCrowd`), user models (`UserProfile`, `CoTraveler`), cart/checkout models (`BookingCartItem`, `TravelerInfo`, `PaymentTransaction`, `BookingRecord` with QR gating + lifecycle stages), community models (`CommunityPost`, `CommunityComment`), and AWS Lambda DTOs (`LambdaPlanRequest`, `LambdaPlanResponse`, `LambdaTripDay`, `LambdaTripLeg`).

#### 9. `data/local/PreferencesManager.kt`
- **Simple Role:** Persistent DataStore `"yatra_settings"` persisting language, Lambda URL override, Dark Mode, Notifications, Large Text, Verified ID label, favorite temples, community cache JSON, per-user offline cart cache JSON, auto-seed flag, and `hasCompletedOnboarding`.

#### 10. `data/remote/TripPlannerApi.kt`
- **Simple Role:** Retrofit + OkHttp (`20s` timeout + logging interceptor) client posting `LambdaPlanRequest -> LambdaPlanResponse`.

#### 11. `data/repository/AuthRepository.kt`
- **Simple Role:** Synchronizes Firebase Auth login/signup & Credential Manager Google Sign-In tokens with `users/{uid}` (automatically hydrating `photoUrl`, `displayName`, `email`, `phoneNumber`, `age`, `emergencyContact`, and `coTravelers`).

#### 12. `data/repository/CatalogRepository.kt`
- **Simple Role:** Real-time Firestore `callbackFlow` listeners for `temples`, `live_crowd`, **`temples/{templeId}/time_slots`**, `trains`, `buses`, `flights`, `stays`, `guides`, and `config/cab_pricing`, plus safe `seedStarterTimeSlotsIfEmpty()`.

#### 13. `data/repository/CartRepository.kt`
- **Simple Role:** Unified Shopping Cart syncing `cart_items` Firestore collection, `users/{uid}.cartItemsJson` mirror, DataStore offline cache, and instant optimistic memory state across all service screens and the Trip Planner.

#### 14. `data/repository/BookingRepository.kt`
- **Simple Role:** Handles Checkout sessions linked to `+91 9381254685` (`5`-minute `300,000 ms` timer), `3%` tax computation, `markPaymentFailed()` persistence, verified `completePaymentTransaction()` unlock flow, Rapido-style stage advancement, cancellations, and **`syncTempleDarshanTicketToDb()`** transactional slot/ticket updates into `temples/{id}/time_slots` & `tickets`.

#### 15. `data/repository/AiPlannerRepository.kt`, `CommunityRepository.kt` & `FirestoreSeeder.kt`
- **Simple Role:** `AiPlannerRepository` calls AWS Lambda with clean `HttpException` parsing + deterministic `buildOfflineFallbackPlan()`; `CommunityRepository` streams community posts/comments/feedback with offline backup; `FirestoreSeeder` seeds 12 starter temples, transport, stays, guides, cab rates, live crowd, and sample community posts.

### 20.4 Navigation, Components & Feature Screens (`ui/`)

#### 16. `ui/navigation/YatraNavGraph.kt`
- **Simple Role:** Central `YatraMainShell` router declaring `YatraRoutes`, scoping 7 `StateFlow` ViewModels per user UID, toggling `FloatingPillBottomBar`, and connecting Checkout directly to UPI ActivityResult verification handlers.

#### 17. `ui/components/FloatingPillBottomBar.kt`, `ActiveTicketCard.kt`, `BentoServiceTile.kt`, `BudgetBar.kt`
- **Simple Role:** Reusable navigation bar (`Home`, `Trips`, `Planner`, `Community`, `Profile` with single-line non-clipping text), Rapido-style home active ticket banner, bento service tiles, and animated trip spend bar.

#### 18. `ui/components/DigitalTicketPassCard.kt`, `LiveCrowdPulseBadge.kt`, `TemplePhotoBanner.kt`, `UpiPaymentSection.kt`
- **Simple Role:** Pass UI featuring tear-notches and **gated matrix QR canvas** (unlocked strictly when paid/free), Low/Medium/High crowd badges, Coil shrine banner wrapper, and `UpiPaymentSection` launching UPI apps without `FLAG_ACTIVITY_NEW_TASK` while enforcing `parseUpiPaymentResponse` strict success validation.

#### 19. `ui/auth/` (`WelcomeSplashScreen.kt`, `GoogleSignInHelper.kt`, `AuthViewModel.kt`, `AuthScreen.kt`)
- **Simple Role:** 4-slide first-install onboarding pager + language picker, Credential Manager Google account picker, auth state orchestrator, and streamlined white-and-saffron login screen.

#### 20. `ui/profile/` (`ProfileViewModel.kt`, `ProfileSheet.kt`)
- **Simple Role:** Synced user identity sheet displaying Google photo, phone/age/emergency editor, Co-Traveler manager, Dark Mode & Large Text switches, Language chips, Cloud Catalog seeder button, Feedback form, FAQ, and Sign Out.

#### 21. `ui/explore/` (`ExploreViewModel.kt`, `ExploreScreen.kt`, `TempleDetailScreen.kt`)
- **Simple Role:** Responsive Home feed (Header with Services/Cart/Alerts bell, Search, Active Tickets ticker, 4×2 Quick Actions square grid, Featured Temple, Popular Temples carousel) plus deep Temple Detail view featuring real-time CCTV wait time & dynamic **Date Chips** updating `crowdForecast`.

#### 22. `ui/services/` (`ServicesViewModel.kt`, `ServicesHubScreen.kt`, `DarshanBookingScreen.kt`, `StayBookingScreen.kt`, `TrainBookingScreen.kt`, `CabBookingScreen.kt`, `BusAndFlightBookingScreens.kt`)
- **Simple Role:** Streams live catalogs + admin-managed **`darshanTimeSlots`** and delivers 6 complete booking experiences (real-time Darshan slots, Trust Dharamshalas & OSM Hotels, Express Trains, Bike/Auto/Sedan/SUV Rides with OTP, Intercity Buses, and Domestic Flights) pushing items into Cart or immediate Checkout.

#### 23. `ui/checkout/` (`CheckoutViewModel.kt`, `CheckoutCartScreen.kt`)
- **Simple Role:** 4-Step Checkout flow (`Cart` -> `Details` -> `Pay [05:00 Timer + Strict ActivityResult]` -> `Done`) confirming tickets & unlocking QR codes **only** upon genuine `SUCCESS` bank responses.

#### 24. `ui/planner/` (`AiPlannerViewModel.kt`, `AiYatraWizardScreen.kt`, `SmartItineraryScreen.kt`) & `ui/trips/` (`MyTripsViewModel.kt`, `MyTripsScreen.kt`, `DigitalPassDialog.kt`) & `ui/community/` (`CommunityViewModel.kt`, `CommunityScreen.kt`)
- **Simple Role:** Drag-reorderable trip setup & interactive itinerary board with live `VisualRouteMapCanvas` + Cart export; responsive 4-tab/3-status Bookings Vault with `FlowRow` footers + gated QR Pass Dialog; and real-time Pilgrim Community board + 1-tap SOS directory.

## Chapter 21 — Complete File-by-File Code Encyclopaedia: CCTV AI, FastAPI & Electron (`cctv/`)

### 21.1 Standalone Scripts, Data Seeder & AI Assets (`cctv/`)

#### 1. `cctv/main.py`
- **Simple Role:** A simple 1-file standalone counter script opening `DROIDCAM_URL` / webcam `0` / `.mp4`, running `YOLO("yolo26n.pt")`, tracking person boxes (`class = 0`), and counting crossings across `OUTER_Y = 140` & `INNER_Y = 220` in an OpenCV preview window. Useful for quick camera sanity verification before opening the Electron dashboard.

#### 2. `cctv/ingest.py`
- **Simple Role:** Fetches real-world public data from two open sources and seeds Cloud Firestore via `firebase_admin` (`serviceAccountKey.json`):
  1. Indian Railways routes from `datameet/railways/master/trains.json` (`STATION_TO_CITY` maps station codes like `VSKP`, `TPTY`, `BSB`, `AY` to shrine cities).
  2. Real hotels, guest houses, and lodges near each shrine coordinate via OpenStreetMap Overpass API (`overpass.private.coffee`, `overpass-api.de`).
  3. Combines 12 curated temples, Trust Dharamshalas, buses, flights, cab pricing, and `live_crowd` into ~250–350 idempotent Firestore writes.

#### 3. `cctv/profiles/2cam_gate_setup.json`, `3cam_temple_setup.json` & `cctv/yolo26n.pt` & `yolo26n_openvino_model/`
- **Simple Role:** Pre-built JSON workspace templates configuring 2-camera or 3-camera shrine gates, alongside the PyTorch model (`yolo26n.pt`) and exported Intel OpenVINO IR inference files (`metadata.yaml`, `yolo26n.xml`, `yolo26n.bin`).

#### 4. `cctv/firestore.rules`
- **Simple Role:** Cloud Firestore database firewall protecting temple configurations, camera stream enums (`count_entry`, `count_exit`, `bidirectional`, `count_present`), non-negative slot & telemetry counters, strict ticket states (`Booked`, `Checked-In`, `Exited`), and alert enums while supporting mobile sync collections.

### 21.2 Python Edge-AI & Server Modules (`cctv/python/`)

#### 5. `cctv/python/requirements.txt` & `config_store.py`
- **Simple Role:** `requirements.txt` pins the 9 runtime AI/web/Firestore packages. `config_store.py` saves `GlobalSettings`, camera channels, and `active_temple_id` safely to `cctv/.runtime_state.json` under `threading.RLock()` using atomic temp-file swaps (`os.replace`) plus profile JSON preset CRUD.

#### 6. `cctv/python/models_manager.py`
- **Simple Role:** Scans `cctv/` for `.pt` and `*_openvino_model/` bundles, prioritizes Intel OpenVINO automatically (`pick_default_model()`), parses static `imgsz` shapes from `metadata.yaml` so mismatched frame sizes never crash inference, and exports `.pt` models via `export_openvino_model()`.

#### 7. `cctv/python/counter_engine.py`
- **Simple Role:** Eliminates doorway bounce double-counting with `LineConfig` hysteresis dead-bands (`line_outer`, `line_inner`), per-track cooldown locks (`1.2s`), automatic stale track eviction (`8.0s`), directional (`forward`/`reverse`, `horizontal`/`vertical`) crossing attribution, and `RoiConfig` containment for `count_present` halls.

#### 8. `cctv/python/camera_worker.py`
- **Simple Role:** Implements a 3-thread decoupled worker (`_grab_loop`, `_infer_loop`, `_render_loop`) per camera plus `CameraManager` aggregation. Handles Windows USB `CAP_DSHOW` MJPG speedups, `rtsp_transport;tcp` 5-second timeouts, DroidCam HTTP env flag sanitization, direct `BYTETracker` person tracking, smooth `18 FPS` HUD JPEG encoding, and `effective_occupancy` modes (`auto` \| `calculated` \| `present`).

#### 9. `cctv/python/firebase_admin_bridge.py`
- **Simple Role:** Server-side Firestore Admin SDK engine powered by `serviceAccountKey.json`. Implements salted SHA-256 (`sha256_salted`) operator authentication, isolated temple/camera CRUD, atomic Darshan slot & ticket transitions, security alerts, and **dual-schema crowd publishing** (`temples/{id}/crowd_telemetry/live_status` + `live_crowd/{id}`).

#### 10. `cctv/python/backend.py` & `test_counter_engine.py` & `test_backend_e2e.py`
- **Simple Role:** `backend.py` exposes FastAPI (`127.0.0.1:8765`, `/docs`) with 24+ REST endpoints across system settings, OpenVINO export, camera start/stop/probe/sync, `/api/fs/*` Admin Bridge routes, and binary `WS /ws/stream` video streaming. Verified continuously by `test_counter_engine.py` and `test_backend_e2e.py`.

### 21.3 Electron Shell, Cloud Service & React VMS Modules (`cctv/electron/`)

#### 11. `cctv/electron/{package.json, main.js, preload.js, index.html, vite.config.js, tailwind.config.js, postcss.config.js}`
- **Simple Role:** Electron startup manager (`main.js`) locating Python cleanly, spawning `uvicorn backend:app` on `:8765`, waiting for `/api/health`, opening the `BrowserWindow` (`contextIsolation: true`), terminating Python cleanly on quit, and exposing safe IPC APIs via `preload.js` alongside Vite + Tailwind v3 tooling.

#### 12. `cctv/electron/src/{main.jsx, index.css, App.jsx, utils/constants.js, firebase/config.js, firebase/templeService.js}`
- **Simple Role:** `templeService.js` provides live Firestore subscriptions and resilient dual-mode writes (Web Firestore SDK with automatic fallback to FastAPI `/api/fs/*` Admin Bridge on `permission-denied`). `App.jsx` coordinates operator authentication, live binary WebSocket frame decoding (`URL.createObjectURL`), temple camera synchronization, throttled Firestore telemetry pushes, automated critical overcrowding alerts, and tab navigation.

#### 13. `cctv/electron/src/pages/{DashboardPage.jsx, SlotsTicketsPage.jsx, SecurityAlertsPage.jsx}`
- **Simple Role:** Control room primary screens — live KPI dashboard (`DashboardPage`), **two-way mobile <-> admin Darshan slot/ticket desk (`SlotsTicketsPage`)**, and overcrowding guard dispatch console (`SecurityAlertsPage`).

#### 14. `cctv/electron/src/components/` (`12` Component Files)
- **`AppIcons.jsx` (`+ 12 files in assets/icons/`):** Custom PNG & looping `diya.mp4` temple VMS icon renderer.
- **`TopSummaryBar.jsx`:** Persistent top header showing active temple badge, occupancy bar, CV server status, and quick modals.
- **`CameraGrid.jsx` & `CameraCard.jsx`:** Responsive live CCTV wall + per-camera controls (FPS, tracking state, Start/Stop, reset).
- **`CameraConfigApp.jsx`, `CameraFormModal.jsx`, `LineCalibrationCanvas.jsx`, `ProfilesDrawer.jsx`, `SettingsModal.jsx`:** Camera setup suite with visual `<canvas>` drag-line/ROI calibration over live snapshots (`probe-snapshot`), OpenVINO export trigger, and JSON profile management.
- **`TempleLoginScreen.jsx`, `TempleSelectorModal.jsx`, `ChangeCredentialsModal.jsx`:** Per-temple salted SHA-256 authentication, shrine workspace creation/switching, and password rotation.

---

## Chapter 22 — Production Security Audit, Concurrency Safeguards & Test Verification Matrix

### 22.1 Security & Integrity Guarantees Verified in Source Code

| Threat / Edge Case | Protection Implemented in Pilgrim | Exact File Verification |
|---|---|---|
| **Payment Bypass (Tapping Confirm Without Paying)** | Removed unverified confirm bypass button; UPI apps launch via `StartActivityForResult` **without** `FLAG_ACTIVITY_NEW_TASK`; `parseUpiPaymentResponse` enforces `Activity.RESULT_OK` + `Status == SUCCESS/COMPLETED` or `responseCode == 00`. | `UpiPaymentSection.kt`, `CheckoutCartScreen.kt`, `CheckoutViewModel.kt` |
| **Scanning Unpaid / Fake Tickets at Temple Gate** | `BookingRecord.isQrUnlocked` stays `false` during `UNPAID_PENDING` / `CANCELLED`; `DigitalTicketPassCard` draws padlock barrier instead of QR matrix until verified `PAID` or `FREE`. | `Models.kt`, `DigitalTicketPassCard.kt`, `BookingRepository.kt` |
| **Overbooking Sold-Out or Admin-Closed Darshan Slots** | `TempleTimeSlot.isClosedOrFull` disables selection in `DarshanBookingScreen`; confirmed bookings run atomic Firestore transaction incrementing `bookedCount` cleanly on `temples/{id}/time_slots/{slotId}` & creating `tickets/{id}`. | `Models.kt`, `DarshanBookingScreen.kt`, `BookingRepository.kt` |
| **Doorway Standing / Jitter Double-Counting** | Dual-line hysteresis (`line_outer` & `line_inner` dead-band) holds `confirmed_zone` steady inside dead-band + enforces `1.2s` per-track cooldown. | `cctv/python/counter_engine.py`, `test_counter_engine.py` |
| **Operator Password Exposure & Cross-Temple Leaks** | Per-temple subcollections isolate cameras/slots/tickets/alerts; operator logins verify salted SHA-256 hashes (`sha256_salted`) under `temples/{id}/operator_auth`. | `firebase_admin_bridge.py`, `cctv/firestore.rules`, `TempleLoginScreen.jsx` |
| **Secrets Leaking Into Git** | `.gitignore` blocks `serviceAccountKey.json`, `mobile/local.properties`, `.env`, `.jks`/`.keystore`, `.runtime_state.json`, and build caches. | `.gitignore`, `cctv/.gitignore` |

### 22.2 Verified Gradle & Python Test Assertions Summary

- **Android Suite (`.\gradlew.bat app:assembleDebug app:testDebugUnitTest --console=plain`):**
  - Build result: **`Build finished successfully.`**
  - Unit tests (`:app:testDebugUnitTest`): **`6 passed, 0 skipped, 0 failed`** (`5` business/UPI/slot tests in `CheckoutAndPaymentLogicTest.kt` + `1` test in `ExampleUnitTest.kt`).
- **Python CV & Backend Suite (`unittest`):**
  - `test_counter_engine.py`: Verified hysteresis non-double-count, vertical/reverse orientations, ROI presence counting, `normalize_temple_dict`, `slugify_temple_id`, and `sha256_salted`.
  - `test_backend_e2e.py`: Verified end-to-end FastAPI lifecycle, synthetic `.mp4` frame capture, `/api/cameras/sync-temple` isolation, and binary `WS /ws/stream` framing.

## Chapter 23 — Deep Module Blueprints: Mobile Data Layer & Repositories (`mobile/data/`)

This chapter walks step-by-step inside the core data and infrastructure files of the Android application so any developer can trace every byte from disk or Cloud Firestore up to Compose UI.

### 23.1 `PreferencesManager.kt` — Device Settings & Offline Cart Backup
- **File Path:** `mobile/app/src/main/java/com/yatrasetu/app/data/local/PreferencesManager.kt`
- **Simple Picture:** Think of a tiny lockbox glued inside the phone's storage. Even if the phone battery dies or restarts completely, this file remembers 11 tiny facts safely without freezing any buttons on screen.
- **Exact Preferences Keys Managed (`yatra_settings` DataStore):**
  1. `language_code`: Active UI locale (`"en"`, `"te"`, `"hi"`, `"ta"`).
  2. `lambda_url_override`: Optional custom AWS endpoint override for local staging tests.
  3. `dark_mode_enabled` & `notifications_enabled` & `accessibility_large_text`: User accessibility & theme toggles (`AppUiSettings`).
  4. `verified_id_label` & `favorite_temple_ids`: Identity verification badge and favorite shrine IDs.
  5. `community_cache_json`: Offline snapshot of recent Pilgrim community feed updates.
  6. `cart_cache_json_<uid>`: Per-user JSON backup of active Checkout Cart items so offline devotees keep their basket intact.
  7. `auto_seeded_once` & `has_completed_onboarding`: Ensures starter Firestore seeding only auto-runs once and the 4-slide `WelcomeSplashScreen` guide displays cleanly on first install.

### 23.2 `AuthRepository.kt` — Firebase Identity & Google Account Sync
- **File Path:** `mobile/app/src/main/java/com/yatrasetu/app/data/repository/AuthRepository.kt`
- **Simple Picture:** The app's identity desk verifying who just knocked and automatically writing their Google photo URL, display name, email, and phone number onto `users/{uid}` in Cloud Firestore.
- **How `userSession` Works:**
  - Listens to `FirebaseAuth.AuthStateListener` wrapped inside a Kotlin `callbackFlow`.
  - Combines the live `FirebaseUser` stream with DataStore preferences (`homeStation`) into `UserSession(uid, name, email, photoUrl, phoneNumber, homeStation, isSignedIn)`.
  - On `signInWithGoogleIdToken(...)`, exchanges the Credential Manager Google ID token via `GoogleAuthProvider.getCredential(idToken, null)`, preserves `photoUrlHint`, `displayNameHint`, and `emailHint`, and ensures a `users/{uid}` document exists without overwriting user-edited age or emergency contact fields.
  - Supports full profile editing (`updateUserProfile`), `addCoTraveler`, `removeCoTraveler`, and `signOut`.

### 23.3 `CatalogRepository.kt` — Real-Time Temples, Transport & Live Admin Time Slots
- **File Path:** `mobile/app/src/main/java/com/yatrasetu/app/data/repository/CatalogRepository.kt`
- **Simple Picture:** Keeps live glass windows open to Cloud Firestore so temple crowd counts, train seats, bus coaches, stays, cab pricing, and admin Darshan slots update cleanly on every phone without clicking Refresh.
- **Live Collections Observed:**
  - `observeTemples()` -> `temples` collection (falls back to `FirestoreSeeder.temples` if empty/offline).
  - `observeLiveCrowdMap()` -> `live_crowd` collection keyed by `templeId`.
  - **`observeTempleTimeSlots(templeId)`** -> `temples/{templeId}/time_slots` ordered ascending by `startTime`, converting each snapshot cleanly into `TempleTimeSlot`.
  - `observeTrains()`, `observeBuses()`, `observeFlights()`, `observeStays()`, `observeGuides()`, and `observeCabPricing()`.
- **Non-Destructive Slot Seeding (`seedStarterTimeSlotsIfEmpty`):** Queries `limit(1)` on `temples/{templeId}/time_slots` (`2,500ms` timeout guard); **only if empty** does it insert 4 balanced daily windows (`slot_morning`, `slot_midday`, `slot_evening`, `slot_night`) so admin customizations or real `bookedCount` tallies are never overwritten.

### 23.4 `CartRepository.kt` — Unified Travel Basket Persistence
- **File Path:** `mobile/app/src/main/java/com/yatrasetu/app/data/repository/CartRepository.kt`
- **Simple Picture:** Allows a family to mix and match 1 Train + 1 Hotel + 1 Darshan Slot + 1 Cab Ride (or push an entire 3-day AI Trip Plan) into one shared basket before visiting Checkout.
- **4-Layer Sync Strategy (`observeCart(uid)`):**
  1. `firestoreCartFlow`: `cart_items` where `uid == currentUid`.
  2. `userDocCartFlow`: `users/{uid}` field `cartItemsJson` (redundant mirror surviving strict rule edge cases).
  3. `preferencesManager.cartCacheJson(uid)`: Local device offline storage.
  4. `localCartByUid`: Instantaneous in-memory `MutableStateFlow` for zero-lag UI responsiveness.
- **Smart Deduplication:** `addAllCartItems(uid, items, replaceSourceTripId)` strips prior un-checked-out legs from the same `sourceTripId` before adding updated itinerary legs so dragging stops and tapping "Add Trip to Cart" twice never doubles prices!

### 23.5 `BookingRepository.kt` — Verified Checkout Ledger, UPI Gate & CCTV Slot Transactions
- **File Path:** `mobile/app/src/main/java/com/yatrasetu/app/data/repository/BookingRepository.kt`
- **Constants Enforced:**
  - `MERCHANT_UPI_NUMBER = "9381254685"`
  - `MERCHANT_UPI_ID = "9381254685@ybl"`
  - `PAYMENT_TIMER_DURATION_MS = 5L * 60L * 1000L` (`300,000 ms`)
- **Step-by-Step Lifecycle Inside `BookingRepository`:**
  1. `createCheckoutSession(...)`: Computes `3%` taxes/fees (`₹18–₹240` for paid totals; `₹0` for free passes), writes `PaymentTransaction` (`PENDING_TIMER`, `expiresAtEpoch = now + 300_000L`) and pending `BookingRecord` items (`status = "PENDING_PAYMENT"`, `paymentStatus = "UNPAID_PENDING"`, `liveStage = "PAYMENT_PENDING"`).
  2. `markPaymentRedirected(...)`: Marks transaction `"REDIRECTED"` while the external UPI app runs.
  3. `markPaymentFailed(payment, upiAppName, statusLabel)`: Records `"FAILED"` or `"PENDING_BANK"` in `payments/{paymentId}` **without confirming tickets or unlocking QR matrices**.
  4. `completePaymentTransaction(...)`: Called **only** when `parseUpiPaymentResponse` returns `isSuccess == true`; marks `payments/{id}` -> `"PAID"`, promotes all linked `bookings` -> `"CONFIRMED"` / `"PAID"` with live stage + ETA, writes latest receipt metadata to `users/{uid}`, and triggers `syncTempleDarshanTicketToDb()`.
  5. **`syncTempleDarshanTicketToDb(record)`:** Executes a **Cloud Firestore transaction** on `temples/{templeId}/time_slots/{slotId}`: reads current `capacity` and `bookedCount`, calculates `newBooked = bookedCount + partySize`, derives new slot status (`"Full"` if `newBooked >= cap`, `"Filling Fast"` if `newBooked >= cap * 0.85`, else `"Open"`), writes updated slot counters, and inserts `temples/{templeId}/tickets/{bookingId}` (`source = "mobile-app"`).
  6. `markPaymentExpired(...)`: Cancels timed-out unpaid sessions cleanly once the 5-minute countdown reaches `00:00`.

### 23.6 `AiPlannerRepository.kt`, `CommunityRepository.kt` & `FirestoreSeeder.kt`
- **`AiPlannerRepository.kt`:** Posts `LambdaPlanRequest` to AWS Lambda via Retrofit, parses `HttpException` bodies cleanly, synthesizes realistic catalog-backed plans via `buildOfflineFallbackPlan()` whenever cloud optimization fails/times out, and saves edited itineraries into `trips/{tripId}`.
- **`CommunityRepository.kt`:** Combines real-time `community_posts` snapshots with DataStore offline cache, publishes tagged posts, updates like arrays atomically, appends `CommunityComment`s, and writes app feedback into `feedback/{id}`.
- **`FirestoreSeeder.kt`:** Populates starter catalogs (`temples`, `trains`, `buses`, `flights`, `stays`, `guides`, `config/cab_pricing`, `live_crowd`, `community_posts`) cleanly using `SetOptions.merge()`.

---

## Chapter 24 — Deep Module Blueprints: Mobile Screens, Checkout & Components (`mobile/ui/`)

### 24.1 Onboarding & Google Authentication Stack (`ui/auth/`)
- **`WelcomeSplashScreen.kt`:** 4-slide `HorizontalPager` carousel introducing live crowd monitoring, unified bookings, draggable trip cart planning, and 4 native languages (`en`, `te`, `hi`, `ta`), updating `PreferencesManager.markOnboardingCompleted()`.
- **`GoogleSignInHelper.kt`:** Credential Manager integration (`GetSignInWithGoogleOption` + `GetGoogleIdOption` fallback) supplying verified Google ID token + `photoUrl` + display name + email cleanly.
- **`AuthViewModel.kt` & `AuthScreen.kt`:** Streamlined Saffron + White sign-in UI with centered crest, primary **Continue with Google** CTA, clean Email/Password fields, station presets for sign-up, and inline error banners.

### 24.2 Home Explore, Shrine Details & Date Forecasts (`ui/explore/`)
- **`ExploreViewModel.kt` & `ExploreScreen.kt`:** Combines live shrines, `live_crowd`, user tickets, and catalog filters (`ExploreFilter`: `ALL`, `QUIET`, `FREE_DARSHAN`, `SOUTH`, `NORTH`). Presents a responsive header (`Pilgrim` with `weight(1f)` + ellipsis, Services icon, Cart badge, Alerts bell), search field, active ticket ticker, crisp 4×2 Square Quick Actions (`Darshan`, `Hotels`, `Trip Plan`, `Rides`, `Trains`, `Flights`, `Guides`, `Buses`), Featured Temple hero, and horizontal Popular Temples cards.
- **`TempleDetailScreen.kt`:** Pairs live CCTV crowd pulse with **interactive Visit Date Chips** updating `crowdForecast[selectedDate]` wait times live, shrine timings, dress advisories, stays count, and direct Darshan booking launch.

### 24.3 All-Purpose Service Flows (`ui/services/`)
- **`ServicesViewModel.kt`:** Streams `temples`, `trains`, `buses`, `flights`, `stays`, `guides`, `cabPricing`, and **`darshanTimeSlots`** (`temples/{selectedDarshanTempleId}/time_slots` via `flatMapLatest`), exposing `selectDarshanTemple` and `seedStarterSlotsIfEmpty`.
- **`ServicesHubScreen.kt`:** Spacious 6-service hub (Rides/Cabs, Stays/Hotels, Trains, Buses, Flights, Darshan) with non-clipping header & live Cart pill.
- **`DarshanBookingScreen.kt`:** Real-time **Admin-Synchronized Slot Selector** disabling `Closed`/`Full` windows, displaying `remainingSeats`, choosing date/devotee count/senior priority, and writing confirmed passes into `time_slots` & `tickets`.
- **`StayBookingScreen.kt`, `TrainBookingScreen.kt`, `CabBookingScreen.kt`, `BusAndFlightBookingScreens.kt`:** Consistent booking templates supporting both Firestore catalog filtering AND custom route/stay entry, distance/pricing calculation (`config/cab_pricing`), OTP generation, Cart addition, and instant Checkout.

### 24.4 Verified 4-Step Cart & UPI Checkout (`ui/checkout/` & `UpiPaymentSection.kt`)
- **`CheckoutViewModel.kt` & `CheckoutCartScreen.kt`:** Orchestrates `CART_REVIEW` -> `DETAILS` -> `PAYMENT_TIMER` (`05:00` countdown clock linked to `9381254685`) -> `CONFIRMATION`.
- **`UpiPaymentSection.kt`:** Launches external UPI apps via `ActivityResultContracts.StartActivityForResult` (**without** `FLAG_ACTIVITY_NEW_TASK`) and validates bank results strictly through `parseUpiPaymentResponse()`, ensuring failed, pending, cancelled, or unverified attempts NEVER unlock QR passes!

### 24.5 Draggable Yatra Planner, Bookings Vault, Community & Profile
- **`AiPlannerViewModel.kt`, `AiYatraWizardScreen.kt`, `SmartItineraryScreen.kt`:** Pre-generation temple drag-reordering, AWS/offline synthesis, visual `VisualRouteMapCanvas`, `BudgetBar`, live `detectVerticalDragGestures` vertical leg dragging (`moveLegWithinDay`, `moveLegAcrossDays`, `editLeg`, `addLeg`, `removeLeg`), and 1-tap Checkout Cart export.
- **`MyTripsViewModel.kt`, `MyTripsScreen.kt`, `DigitalPassDialog.kt`, `DigitalTicketPassCard.kt`:** Responsive `FlowRow` card vault filtering `All`/`Darshan`/`Stays`/`Transport` and `Active`/`Past`/`Canceled`, Rapido-style stage advancement, and deterministic matrix QR pass dialog gated by `booking.isQrUnlocked`.
- **`CommunityViewModel.kt` & `CommunityScreen.kt`:** Crowd/tip community board (`Newest` / `Most Liked`), post composer, comments drawer, and 1-tap emergency SOS/helpline directory.
- **`ProfileViewModel.kt` & `ProfileSheet.kt`:** Google avatar (`photoUrl`), editable contact/age/ID/Co-Traveler details, Dark Mode & Large Text (`1.14×`) accessibility toggles, Language switcher, Feedback modal, FAQ sheet, and Logout.

## Chapter 25 — Deep Module Blueprints: CCTV Python AI Engine & FastAPI (`cctv/python/`)

### 25.1 `cctv/ingest.py` — Automated Cloud Catalog Harvester
- **Simple Picture:** Before the app opens for families, `ingest.py` goes out on the internet, gathers real Indian Railways train routes and real hotels near every famous temple, and writes them neatly onto our Cloud Firestore whiteboard.
- **Exact Data Pipeline:**
  1. Initializes `firebase_admin` using `cctv/serviceAccountKey.json`.
  2. Downloads real train schedules (`https://raw.githubusercontent.com/datameet/railways/master/trains.json`) and maps station codes (`VSKP`, `TPTY`, `BSB`, `AY`, `MDU`, etc.) cleanly to pilgrim hub cities (`STATION_TO_CITY`).
  3. Queries OpenStreetMap Overpass API endpoints (`overpass.private.coffee`, `overpass-api.de`) around shrine `(lat, lng)` coordinates to harvest authentic nearby lodges & hotels.
  4. Merges 12 curated flagship temples, Trust Dharamshalas, buses, flights, cab rate card (`config/cab_pricing`), and starter `live_crowd` docs into Cloud Firestore (~250–350 writes).

### 25.2 `cctv/python/counter_engine.py` — Dual-Line Hysteresis & ROI Engine
- **Simple Picture:** Prevents false double counts when devotees pause or tie their shoes inside a temple doorway by requiring people to step cleanly past BOTH invisible doorway lines (`L1` and `L2`) before counting +1.
- **Technical Components:**
  - `LineConfig`: Validates `orientation` (`"horizontal"` \| `"vertical"`), normalized `line_outer` & `line_inner` (`0.02..0.98`), and flow `direction` (`"forward"` \| `"reverse"`).
  - `RoiConfig`: Evaluates normalized person box centers `(cx / frame_w, cy / frame_h)` inside `[x1..x2] × [y1..y2]` when `duty == "count_present"`.
  - `TrackState`: Per-track memory (`confirmed_zone`, `last_event_ts`) enforcing a `1.2s` cooldown lock and `8.0s` `stale_ttl_sec` garbage collection so 24/7 operation never leaks RAM.

### 25.3 `cctv/python/models_manager.py` & `config_store.py`
- **`models_manager.py`:** Scans `cctv/` for PyTorch `.pt` models and `*_openvino_model/` IR directories (`metadata.yaml`, `.xml`, `.bin`), defaults automatically to OpenVINO when installed (`pick_default_model()`), validates static `imgsz` shapes (`get_openvino_imgsz()`), and runs on-demand exports (`export_openvino_model()`).
- **`config_store.py`:** Persists `GlobalSettings`, `List[CameraConfig]`, and `active_temple_id` inside `cctv/.runtime_state.json` atomically (`tmp -> os.replace`) guarded by `threading.RLock()`, plus JSON workspace profile CRUD (`cctv/profiles/*.json`).

### 25.4 `cctv/python/camera_worker.py` — 3-Thread Decoupled Video & AI Pipeline
- **Why 3 Threads Are Essential:** Running YOLO inference at 18+ FPS inside the video reading loop freezes UI streams on office CPUs. Splitting capture (`_grab_loop`), strided AI inference (`_infer_loop`), and HUD overlay + JPEG compression (`_render_loop`) guarantees smooth live previews!
- **Source Adapters Inside `_open_capture`:**
  1. USB Webcams (`"0"`, `"1"`): Windows `CAP_DSHOW` + `MJPG` `1280×720@30` (`BUFFERSIZE=1`).
  2. IP RTSP Streams (`rtsp://...`): Enforces `rtsp_transport;tcp` with `5s` socket timeouts (`5000000 us`) so dead cameras never hang forever.
  3. DroidCam / HTTP MJPEG (`http://...`): Clears lingering RTSP environment variables (`OPENCV_FFMPEG_CAPTURE_OPTIONS`) that break HTTP headers.
  4. MP4 Files (`.mp4`): Smooth FPS pacing and seamless rewind looping back to frame `0`.
- **`CameraManager` Occupancy Aggregator:** Computes `calculated_inside = max(0, total_entries - total_exits)`, `live_present_count`, `effective_occupancy` across `"auto"` (`max`), `"calculated"`, and `"present"`, `occupancy_pct`, and `alert_level` (`"normal"` \| `"warning"` \| `"critical"`).

### 25.5 `cctv/python/firebase_admin_bridge.py` & `backend.py`
- **`firebase_admin_bridge.py`:** Privileged Admin SDK client handling salted SHA-256 operator authentication (`sha256_salted`), isolated temple/camera CRUD, atomic `time_slots` & `tickets` lifecycle transitions (`Booked -> Checked-In -> Exited`), alert workflows, and **dual-schema telemetry writes** (`temples/{id}/crowd_telemetry/live_status` + `live_crowd/{id}`).
- **`backend.py`:** FastAPI + Uvicorn server on `127.0.0.1:8765` serving REST endpoints (`/api/health`, `/api/state`, `/api/settings`, `/api/models*`, `/api/cameras*`, `/api/profiles*`, `/api/fs/*`) and multiplexing live JPEG + JSON counters over `WS /ws/stream` (`[4B uint32 headerLen | UTF-8 JSON | JPEG bytes]`).

---

## Chapter 26 — Deep Module Blueprints: Electron VMS Console & Dual-Mode Service (`cctv/electron/`)

### 26.1 `cctv/electron/main.js` & `preload.js`
- **Simple Picture:** Double-clicking the desktop control-room app runs `main.js`, which invisibly finds Python, starts the FastAPI AI server on port `8765`, waits until `/api/health` answers `"ok"`, opens the secure React dashboard (`contextIsolation: true`), and terminates the Python subprocess cleanly when the operator closes the window.

### 26.2 `cctv/electron/src/firebase/templeService.js`
- **Simple Picture:** Smart dual-path messenger keeping the Electron console connected smoothly to Cloud Firestore!
- **Exact Mechanics:** Subscribes live to `temples`, `cameras`, `time_slots`, `tickets`, `crowd_telemetry`, `security_alerts`, and `operator_auth`. Probes `/api/health` (`firebase_admin_ready`) via `shouldUseAdminBridge()` and automatically falls back from client Web Firestore SDK to FastAPI `/api/fs/*` Admin Bridge if client security rules return `permission-denied`. Normalizes schemas cleanly (`normalizeTempleDoc` reconciles `capacity` vs `maxCapacity` and `hubStation` vs `code`).

### 26.3 `cctv/electron/src/App.jsx`, Pages & Calibration Studio
- **`App.jsx`:** Root VMS state orchestrator enforcing per-temple `TempleLoginScreen` sign-in, decoding binary WebSocket camera feeds (`URL.createObjectURL`), invoking `/api/cameras/sync-temple` on shrine switches, pushing throttled crowd telemetry to Firestore, firing automated critical overcrowding alerts when `occupancyPct >= criticalPct`, and routing between `DashboardPage`, `CameraConfigApp`, `SlotsTicketsPage`, and `SecurityAlertsPage`.
- **`SlotsTicketsPage.jsx`:** Real-time control center showing total capacity, total booked seats, and **`mobileTicketsCount` (`source == "mobile-app"`)**, allowing admins to open/close slots, seed starter windows, issue desk passes, and check devotees into gates (`Booked -> Checked-In -> Exited`).
- **`LineCalibrationCanvas.jsx`, `CameraFormModal.jsx`, `SettingsModal.jsx`, `ProfilesDrawer.jsx`:** Visual calibration studio probing a crisp camera frame snapshot (`POST /api/cameras/probe-snapshot`), letting guards drag normalized `L1`/`L2` lines or `ROI` boxes directly over the feed, export OpenVINO IR weights with one click, and swap camera JSON profiles effortlessly.

## Chapter 27 — Deep Engineering Mechanics: Formulas, Gestures, QR Matrix & Forecaster Math

### 27.1 Date-Aware Crowd Forecast Mapping (`TempleDetailScreen.kt`)
- **Simple Picture:** Instead of showing static text that never changes when you pick tomorrow or a holiday, tapping any **Date Chip** recalculates expected queue wait minutes cleanly right away.
- **Exact Code Logic:**
  - `TempleDetailScreen` keeps `selectedForecastDay` state (`remember(temple.id)`).
  - When a date chip (`Today`, `Tomorrow`, weekend/festival label from `temple.crowdForecast`) is tapped, `selectedDayStatus = temple.crowdForecast[selectedForecastDay]` is mapped into a dynamic `LiveCrowd` projection:
    - `"HEAVY"` -> `waitMins = 95` (Crimson crowd pulse badge)
    - `"MODERATE"` -> `waitMins = 42` (Amber crowd pulse badge)
    - Any other / `"LOW"` -> `waitMins = 15` (Jade crowd pulse badge)
  - When no override date is tapped, live real-time CCTV/Firestore telemetry from `observeLiveCrowdMap()` renders directly.

### 27.2 Checkout Pricing & 3% Tax Formula (`CheckoutViewModel.kt` & `BookingRepository.kt`)
- **Simple Picture:** Both the Checkout preview screen and the Cloud payment creator use the **exact same tax formula** so totals never jump at the last second.
- **Verified Formula:**
  - `baseFareInr = activeCheckoutItems.sumOf { it.totalPriceInr.coerceAtLeast(0) }`
  - `taxesAndFeesInr`: If `baseFareInr > 0`, computes `((baseFareInr * 0.03).roundToInt()).coerceIn(18, 240)` (verified by `CheckoutAndPaymentLogicTest.kt`: `3,000` INR -> `90` INR tax -> `3,090` INR grand total!). If `baseFareInr == 0` (`Free Darshan`), `taxesAndFeesInr = 0`.
  - **5-Minute Session Timer (`300s`):** Every second inside `CheckoutViewModel`, a coroutine decrements `remainingSeconds` formatted cleanly as `"%02d:%02d"` (`"04:59"` -> `"00:00"`), automatically invoking `markPaymentExpired()` if unpaid when the clock hits `00:00`.

### 27.3 Drag-and-Drop Gesture Reordering (`SmartItineraryScreen.kt`)
- **Simple Picture:** Devotees hold the grip handle (`PilgrimIcons.DragGrip`) on any stop inside a day card and drag it vertically above or below another stop smoothly without losing price totals or day context!
- **Exact Implementation:**
  - Each `DayItineraryCard` tracks `draggingLegIdx` and `dragAccumulatedY` alongside `swapThresholdPx = 58.dp.toPx()`.
  - Inside `pointerInput(day.legs.size, legIdx) { detectVerticalDragGestures(...) }`:
    - Dragging downward past `+swapThresholdPx` invokes `onMoveLegWithinDay(curr, curr + 1)` and resets accumulation cleanly.
    - Dragging upward past `-swapThresholdPx` invokes `onMoveLegWithinDay(curr, curr - 1)`.
    - During active drag, the lifted card elevates cleanly with `zIndex(2f)`, `shadowElevation = 8.dp`, primary border highlight, and `graphicsLayer { translationY = dragAccumulatedY }`.

### 27.4 Cab Rate Calculation (`ServicesViewModel.kt` & `CabBookingScreen.kt`)
- Computes ride fares live from Firestore document `config/cab_pricing`:
  - **Bike Moto:** `baseFareInr` + `distanceKm * perKmBike`
  - **Auto Rickshaw:** `baseFareInr` + `distanceKm * perKmAuto`
  - **Pilgrim Sedan:** `baseFareInr` + `distanceKm * perKmSedan`
  - **Innova SUV:** `baseFareInr` + `distanceKm * perKmSuv`
  - Optional night surcharge percentage (`nightSurchargePct`) applied automatically for late/early pickups.

### 27.5 Locked vs Unlocked QR Gate (`DigitalTicketPassCard.kt` & `Models.kt`)
- `BookingRecord.isQrUnlocked` returns `true` **only** when `!isCanceled && !isPaymentPending`.
- Only when `isQrUnlocked == true` does `DigitalTicketPassCard` render the deterministic QR square pattern derived from `qrPayload` (`PILGRIM|ID:...|PAY:...|SVC:...|T:...|OTP:...|DT:...|PAX:...|AMT:...`); otherwise, a padlock badge instructs the pilgrim to finish UPI payment first.

---

## Chapter 28 — Complete Visual Icon & Asset Catalogue (`48 Mobile + 12 CCTV Assets`)

### 28.1 Mobile Custom Icons Directory (`mobile/app/src/main/assets/icons/` — All 48 Files)

Every visual icon inside Pilgrim is loaded through `PilgrimAssetIcon.kt` (`vectorNameToAssetFile` + direct asset loading) with crisp vector fallbacks during previews:

| Asset Filename | Mapped `PilgrimIcons` Vector | Primary Screens Where Used |
|---|---|---|
| `app_logo.png` | `SacredLotusLogo` | Launcher emblem, `WelcomeSplashScreen`, `AuthScreen`, `ExploreScreen` header |
| `home.png` | `MandirGopuram` | `FloatingPillBottomBar` (`Home` tab), Darshan shortcuts |
| `bookings.png` | `DarshanPassTicket` | `FloatingPillBottomBar` (`Trips` tab), Quick Actions (`Darshan`), Darshan screen |
| `planner.png` | `DharmaCompass` | `FloatingPillBottomBar` (`Planner` tab), Onboarding slide 3 |
| `community.png` | `CommunitySangha` | `FloatingPillBottomBar` (`Community` tab), Onboarding highlights |
| `user.png` | `PilgrimProfile` | `FloatingPillBottomBar` (`Profile` tab), Traveler details |
| `bell.png` | `TempleBell` | `ExploreScreen` Alerts button, Notification toggle |
| `hotel.png` | `DharamshalaStay` | Quick Actions (`Hotels`), `StayBookingScreen`, `ServicesHubScreen` |
| `trip_map.png` | `YatraScrollMap` | Quick Actions (`Trip Plan`), Route banners |
| `cab.png` | `YatraRathTaxi` | Quick Actions (`Rides`), `CabBookingScreen`, `ServicesHubScreen` |
| `bike.png` | `MotoBike` | `CabBookingScreen` (Bike Moto tier) |
| `train.png` | `PilgrimTrain` | Quick Actions (`Trains`), `TrainBookingScreen`, `ServicesHubScreen` |
| `bus.png` | `PilgrimBus` | Quick Actions (`Buses`), `BusBookingScreen`, `ServicesHubScreen` |
| `airplane.png` | `GarudaFlight` | Quick Actions (`Flights`), `FlightBookingScreen`, `ServicesHubScreen` |
| `tour-guide.png` | `ShrineGuide` | Quick Actions (`Guides`), Guide marketplace |
| `sparkling.png` | `TransportSpark` | Trip optimization badges & highlights |
| `people.png` | `CrowdDevotees` | Crowd indicators, Co-Traveler cards |
| `sos.png` | `SosBeacon` | `CommunityScreen` emergency SOS cards |
| `warninig.png` | `SafetyAdvisory` | High crowd / closure alerts |
| `health_aid.png` | `HealthLotus` | Medical helpline & senior assistance cards |
| `bookmark.png` | `SaveBookmark` | `SmartItineraryScreen` save toolbar button |
| `location_pin.png` | `MapPin` | Itinerary stop rows, Shrine detail address |
| `edit.png` | `EditQuill` | Edit leg button (`SmartItineraryScreen`), Profile edit |
| `trash.png` | `RemoveCircle` | Delete itinerary stop, remove cart item |
| `dark-mode.png` | `DiyaMoonDarkMode` | `ProfileSheet` Dark Mode toggle |
| `accessability.png` | `SeniorAccessibility` | `ProfileSheet` Large Text accessibility toggle |
| `verified_badge.png` | `VerifiedSeal` | Profile Aadhaar verification badge & confirmed tickets |
| `language_globe.png` | `GlobeLanguage` | Language selection chips (`WelcomeSplashScreen`, `ProfileSheet`) |
| `upi_wallet.png` | `UpiWallet` | `UpiPaymentSection`, `CheckoutCartScreen` |
| `phonepay.webp` | Direct Asset (`FeaturedUpiApps`) | PhonePe UPI tile |
| `gpay.webp` | Direct Asset (`FeaturedUpiApps`) | Google Pay UPI tile |
| `paytm.webp` | Direct Asset (`FeaturedUpiApps`) | Paytm UPI tile |
| `bhim.webp` | Direct Asset (`FeaturedUpiApps`) | BHIM UPI tile |
| `cloud-export.png` | `CloudDataExport` | Profile Firestore catalog sync control |
| `faq.png` | `FaqHelp` | Profile FAQ dialog |
| `feedback.png` | `FeedbackScroll` | Profile feedback composer |
| `logout.png` | `LogoutDoor` | Profile sign-out button |
| `back.png` | `BackArrow` | Top navigation back buttons across detail/booking/checkout screens |
| `close.png` | `CloseCross` | Modal close buttons (`DigitalPassDialog`, Alerts) |
| `search.png` | `SearchLens` | Home search bar, Train/Community filters |
| `info.png` | `InfoChakra` | Info badges & tooltips |
| `foward-arrow.png` | `ArrowForward` | Service Hub & navigation arrows |
| `cart.png` | `BookingCart` | Header Cart icon (`ExploreScreen`, `ServicesHubScreen`) |
| `services.png` | `AllServicesHub` | Header Services hub shortcut (`ExploreScreen`) |
| `gmail.png` | `MailScroll` | Email input fields & contact details |
| `lock.png` | `SacredLock` | Password fields & locked unpaid QR notice |
| `clock.png` | `ClockSandglass` | `CheckoutCartScreen` 5-minute countdown timer & timings |
| `apparel.png` | `VastraAttire` | `TempleDetailScreen` dress code section |
| `skyline.png` | `CityMandapam` | Origin city input field (`AiYatraWizardScreen`) |
| `swap.png` | `SwapArrows` | Origin <-> Destination swap (`TrainBookingScreen`) |

### 28.2 Control Room CCTV Asset Directory (`cctv/electron/src/assets/icons/` — All 12 Files)
`cctv-camera.png`, `diya.mp4` (animated diya loop), `entry.png`, `exit.png`, `hall.png`, `padlock.png`, `people.png`, `praying-hands.png`, `security-guard.png`, `tasbih.png`, `temple.png`, `ticket.png`.

---

## Chapter 29 — Real-World Scenario Playbooks (Pilgrim Family & Control Room Operator)

### 29.1 Playbook A — Complete Family Pilgrimage Story (Phone End-to-End)
1. **Install & Welcome (`WelcomeSplashScreen`):** Grandpa installs **Pilgrim** (`com.example.piligrimage`). Four clean visual slides greet him; on Slide 4 he selects **తెలుగు (Telugu)** or **English** and taps **Get Started**.
2. **One-Tap Google Sign-In (`AuthScreen` + `GoogleSignInHelper`):** He taps **Continue with Google**; Credential Manager fills his name, email, phone number, and Google profile photo cleanly into `users/{uid}`.
3. **Crowd Checking (`ExploreScreen` -> `TempleDetailScreen`):** Searching *"Tirupati"* shows Sri Venkateswara Temple. Tapping it reveals today's live CCTV wait minutes, plus tapping **"Tomorrow"** vs festival dates previews predicted crowd spikes (`crowdForecast`).
4. **Customizing the Family Plan (`AiYatraWizardScreen` -> `SmartItineraryScreen`):** Adding `Tirupati -> Srikalahasti -> Kanipakam` for 4 family members (with Seniors checked), Grandpa drags stops vertically on `SmartItineraryScreen` to place rest time first, checks `BudgetBar`, and taps **Add Trip to Cart & Checkout**.
5. **Booking Cart & Strict UPI Check (`CheckoutCartScreen` + `UpiPaymentSection`):**
   - Step 1 (`Cart`) shows all legs + `3%` platform fees (`₹18–₹240`).
   - Step 2 (`Details`) collects traveler names/ages (`>= 60` flagged for senior priority) and Lower Berth preference.
   - Step 3 (`Pay`) starts the **`05:00` clock** payable to `+91 9381254685`. If Grandpa accidentally cancels inside PhonePe (`RESULT_CANCELED`), Checkout stays blocked cleanly (`markPaymentFailed`, QR locked!). When Mom completes PhonePe (`Status=SUCCESS`), Checkout flips all bookings to `CONFIRMED` / `PAID`, unlocks crisp matrix QR passes in **My Bookings**, and updates Tirupati's admin slot database immediately!

### 29.2 Playbook B — Temple Control Room Shift (Desktop End-to-End)
1. **Operator Sign-In (`main.js` + `TempleLoginScreen.jsx`):** Opening the desktop Electron app automatically boots Python FastAPI (`127.0.0.1:8765`), loads `yolo26n_openvino_model`, and verifies salted SHA-256 credentials for the temple workspace.
2. **Calibrating Entry Gates (`CameraFormModal` + `LineCalibrationCanvas`):** Operator adds an RTSP camera or DroidCam IP URL, grabs a calibration snapshot (`POST /api/cameras/probe-snapshot`), and drags `L1` (outer yellow line) & `L2` (inner green line) smoothly across the doorway.
3. **Monitoring Live Tickets (`SlotsTicketsPage.jsx`):** Seconds after Grandpa's family confirms Payment on Android, the guard sees **`Booked` count rise by `+4`** and the new `mobile-app` ticket appear in the control room table — ready to mark **`Checked-In`** at the gate!
4. **Preventing Overcrowding (`DashboardPage` + `SecurityAlertsPage`):** When live hall occupancy passes `criticalPct`, Electron raises a `Critical` alert and syncs `High` crowd status directly onto Pilgrim phones!

---

## Chapter 30 — Developer Extension Recipes (How to Safely Add New Shrines, Services & AI Rules)

### 30.1 Recipe 1 — Adding a New Sacred Shrine to Cloud & Mobile
1. Add the new temple document inside `temples/{newTempleId}` (via `FirestoreSeeder.kt` or Electron `TempleSelectorModal.jsx`) ensuring non-empty `name`, `city`, `state`, `hubStation`, `lat`, `lng`, `capacity`, `maxCapacity`, and `crowdForecast` map.
2. Open `DarshanBookingScreen` or Electron `SlotsTicketsPage` — `seedStarterTimeSlotsIfEmpty()` automatically generates 4 balanced starter slots if none exist yet, while preserving full admin editing!

### 30.2 Recipe 2 — Extending `ServiceType` or Cart Checkout Fields
1. Add the enum value in `Models.kt` (`ServiceType`), icon mapping in `PilgrimAssetIcon.kt`, and UI booking screen in `ui/services/`.
2. Push items through `CartRepository.addCartItem(BookingCartItem)` with `serviceDetails` map entries; `CheckoutViewModel`, `CheckoutCartScreen`, `BookingRepository.createCheckoutSession`, and `MyTripsScreen` pick up the new service automatically.

### 30.3 Recipe 3 — Adding New FastAPI Admin Bridge Endpoints Safely
1. Define the privileged Firestore mutation inside `cctv/python/firebase_admin_bridge.py`.
2. Expose a clean `/api/fs/...` Pydantic route in `cctv/python/backend.py`.
3. Wrap the client call in `cctv/electron/src/firebase/templeService.js` via `runWrite(clientFn, "/api/fs/...")` so the desktop console works seamlessly across both direct web permissions and Admin Bridge mode.

## Chapter 31 — Complete Kotlin Method & Symbol Reference Across Repositories & ViewModels

This quick-lookup matrix lists the exact public classes, UI states, and entry methods verified across every ViewModel and Repository in `mobile/app/src/main/java/com/yatrasetu/app/`.

### 31.1 Data Repositories & Core Infrastructure Symbols

| Class Name | File Location | Primary Public Methods & Properties |
|---|---|---|
| `AppConfig` | `config/AppConfig.kt` | `BASE_URL`, `FULL_ENDPOINT_URL`, `HTTP_TIMEOUT_SECONDS`, `ensureFirestorePersistence()` |
| `AppContainer` | `di/AppContainer.kt` | `preferencesManager`, `firestoreSeeder`, `authRepository`, `catalogRepository`, `bookingRepository`, `cartRepository`, `communityRepository`, `tripPlannerApi`, `aiPlannerRepository` |
| `PreferencesManager` | `data/local/PreferencesManager.kt` | `languageCode`, `lambdaEndpointUrl`, `demoSession`, `appUiSettings`, `communityCacheJson`, `cartCacheJson(uid)`, `hasAutoSeededOnce`, `hasCompletedOnboarding`, `setLanguage()`, `setDarkMode()`, `setAccessibilityLargeText()`, `markOnboardingCompleted()` |
| `TripPlannerApi` | `data/remote/TripPlannerApi.kt` | `planYatra(url, request)`, `TripPlannerApi.create()` |
| `AuthRepository` | `data/repository/AuthRepository.kt` | `userSession`, `selectedLanguageCode`, `signInWithEmail()`, `signUpWithEmail()`, `signInWithGoogleIdToken()`, `observeUserProfile()`, `updateUserProfile()`, `addCoTraveler()`, `removeCoTraveler()`, `signOut()` |
| `CatalogRepository` | `data/repository/CatalogRepository.kt` | `observeTemples()`, `observeLiveCrowdMap()`, `observeTempleTimeSlots(templeId)`, `observeTrains()`, `observeBuses()`, `observeFlights()`, `observeStays()`, `observeGuides()`, `observeCabPricing()`, `seedStarterTimeSlotsIfEmpty()` |
| `CartRepository` | `data/repository/CartRepository.kt` | `observeCart(uid)`, `addCartItem()`, `addAllCartItems()`, `removeCartItem()`, `clearCart()` |
| `BookingRepository` | `data/repository/BookingRepository.kt` | `MERCHANT_UPI_NUMBER`, `MERCHANT_UPI_ID`, `PAYMENT_TIMER_DURATION_MS`, `observeUserBookings()`, `observeUserPayments()`, `observeUserTrips()`, `createCheckoutSession()`, `markPaymentRedirected()`, `markPaymentFailed()`, `completePaymentTransaction()`, `markPaymentExpired()`, `advanceBookingStage()`, `cancelBooking()`, `saveTripItinerary()`, `syncTempleDarshanTicketToDb()` |
| `AiPlannerRepository` | `data/repository/AiPlannerRepository.kt` | `generatePlan()`, `bookItineraryLeg()`, `advanceBookingStage()`, `cancelBooking()`, `saveCompleteYatra()` |
| `CommunityRepository` | `data/repository/CommunityRepository.kt` | `posts`, `publishPost()`, `toggleLike()`, `addComment()`, `submitFeedback()` |
| `FirestoreSeeder` | `data/seed/FirestoreSeeder.kt` | `seedAll()`, `temples`, `trains`, `buses`, `flights`, `stays`, `guides` |

### 31.2 ViewModel State Holders (`ui/`)

| ViewModel | UI State Type | Managed Navigation / Feature Scope |
|---|---|---|
| `AuthViewModel` | `AuthUiState` | Onboarding language, Login/Signup validation, Credential Manager Google sign-in |
| `ProfileViewModel` | `ProfileUiState` | Profile & Co-Travelers CRUD, Dark Mode, Large Text, Seed trigger, Feedback |
| `ExploreViewModel` | `ExploreUiState` | Home search, `ExploreFilter` chips, Live Crowd, Alerts dialog, Active Tickets |
| `ServicesViewModel` | `ServicesUiState` | All 6 booking catalogs + live `darshanTimeSlots` + `seedStarterTimeSlotsIfEmpty()` |
| `CheckoutViewModel` | `CheckoutUiState` | 4-Step Cart/Details/Pay/Done pipeline, 5-min timer, strict `handleUpiPaymentResult()` |
| `AiPlannerViewModel` | `AiPlannerUiState` | Pre-gen & post-gen drag reordering, edit/add/remove legs, AWS/offline plan generation |
| `MyTripsViewModel` | `MyTripsUiState` | 4 category tabs (`BookingCategoryTab`), 3 status pills (`BookingStatusFilter`), QR Pass Dialog |
| `CommunityViewModel` | `CommunityUiState` | Search & `CommunitySort`, live posts, comments, likes, SOS helpline directory |

---

## Chapter 32 — Mobile XML Resources, Adaptive Launcher Icons & R8 Release Optimization

### 32.1 Adaptive Launcher Icons & Visual Identity (`res/`)
- **`res/mipmap-anydpi-v26/ic_launcher.xml` & `ic_launcher_round.xml`:** Point Android 8.0+ launchers to the layered vector background (`@drawable/ic_launcher_background`) and full-resolution custom Pilgrim emblem foreground (`@drawable/ic_launcher_foreground`, located in `res/drawable-nodpi/ic_launcher_foreground.png`).
- **Legacy Density Buckets (`mipmap-mdpi` through `mipmap-xxxhdpi`):** Store pre-scaled WebP standard & round app icons (`ic_launcher.webp`, `ic_launcher_round.webp`) so Android 7.0–7.1 (`minSdk 24–25`) devices display crisp sharp icons cleanly.

### 32.2 App Configuration XML Files
- **`res/values/strings.xml`:** Defines `app_name = "Pilgrim"` rendered under the launcher icon and system Recents switcher.
- **`res/values/colors.xml`, `themes.xml`, `font_certs.xml`:** Configures initial window frame colors before Compose draws, Material window styles, and Google Play Services font verification certificates.
- **`res/xml/backup_rules.xml` & `data_extraction_rules.xml`:** Controls Android Auto-Backup behavior cleanly across Android 12+ and legacy releases.

### 32.3 R8 Shrinking & Keep Rules (`app/build.gradle.kts` & `keepRules/rules.keep`)
In release builds (`buildTypes.release`), AGP `9.5.3` enables targeted R8 optimization (`packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")`) while `keepRules/rules.keep` preserves Gson field names (`LambdaPlanRequest`, `LambdaPlanResponse`, `BookingCartItem`, `TravelerInfo`) and Firebase reflection deserializers so shrinking never breaks JSON or Firestore parsing.

---

## Chapter 33 — Production Deployment, Physical Device Verification & Firebase Operations Guide

### 33.1 Testing on Physical Devices vs Emulators

| Feature | Android Emulator | Physical Android Device | Notes |
|---|---|---|---|
| **Google Sign-In (`CredentialManager`)** | Requires Google Play Store system image + logged-in Google account | Works natively with device accounts | `GoogleSignInHelper` falls back automatically between `GetSignInWithGoogleOption` & `GetGoogleIdOption`. |
| **Strict UPI App Handoff (`PhonePe`/`GPay`/`Paytm`)** | Fails with `"Not installed"` unless UPI apks installed | **Launches real UPI app cleanly and returns `ActivityResult` status!** | Always validate full UPI `RESULT_OK` vs `RESULT_CANCELED` flows on a physical phone. |
| **Live Two-Way CCTV <-> Mobile Sync** | Reaches real Cloud Firestore `piligrimage-b1e49` | Reaches real Cloud Firestore `piligrimage-b1e49` | Ensure phone & Electron PC point to Firebase project `piligrimage-b1e49`. |
| **100 MB Offline Ticket Vault** | Supported via `PersistentCacheSettings` | Supported via `PersistentCacheSettings` | Toggle Airplane Mode after viewing bookings to confirm offline QR & trip access! |

### 33.2 Firebase Console & Rules Checklist Before Production Rollout
1. **Authentication Providers:** Enable **Google** and **Email/Password** providers inside Firebase Console (`piligrimage-b1e49`) and register debug/release SHA-1 & SHA-256 signing fingerprints.
2. **Firestore Security Rules Deployment:** Deploy `cctv/firestore.rules` via `firebase deploy --only firestore:rules` whenever rule edits occur; verify `serviceAccountKey.json` stays safely ignored in Git on operator workstations.
3. **Cloud Catalog Readiness:** Verify `temples`, `trains`, `buses`, `flights`, `stays`, `guides`, and `config/cab_pricing` are populated via `python ingest.py` or Android Profile's manual seed button.

## Chapter 34 — Line-by-Line Transaction Walkthroughs (UPI Verification, Google Sync & Live Video Loop)

### 34.1 Walkthrough 1 — How Strict UPI Payment Verification Executes Step by Step
1. **Preparing Order (`CheckoutViewModel.proceedToPaymentTimer`):** Invokes `BookingRepository.createCheckoutSession()`, computing `3%` taxes (`(baseFare * 0.03).roundToInt().coerceIn(18, 240)`), creating `PaymentTransaction` (`status = "PENDING_TIMER"`) linked to `+91 9381254685` (`9381254685@ybl`), and saving `BookingRecord` entries with `status = "PENDING_PAYMENT"`, `paymentStatus = "UNPAID_PENDING"`, and `liveStage = "PAYMENT_PENDING"`. QR rendering inside `DigitalTicketPassCard` remains locked (`isQrUnlocked == false`).
2. **Starting 5-Minute Countdown:** Launches a coroutine counting down `300 -> 0` seconds cleanly formatted as `"MM:SS"`. If `00:00` arrives unpaid, `markPaymentExpired()` automatically cancels pending bookings and expires the transaction.
3. **Launching External UPI App (`UpiPaymentSection.buildDirectUpiPaymentActivityIntent`):** Builds a standard UPI URI pre-filled with `pa=9381254685@ybl`, `pn=Pilgrim`, `am=grandTotal`, `cu=INR`, and explicit package name (`com.phonepe.app`, `com.google.android.apps.nbu.paisa.user`, `net.one97.paytm`, `in.org.npci.upiapp`) — **never adding `Intent.FLAG_ACTIVITY_NEW_TASK`** so Android delivers the real activity result back to `CheckoutCartScreen`.
4. **Parsing Bank Receipt (`parseUpiPaymentResponse`):**
   - Decodes URL-encoded response keys case-insensitively (`status`, `responsecode`, `approvalrefno`, `txnref`, `txnid`).
   - Grants `isSuccess = true` **only** when `resultCode == Activity.RESULT_OK` AND (`Status == "SUCCESS"` / `"COMPLETED"` OR `responseCode == "00"`).
   - Rejects `FAILURE`, `FAILED`, `DECLINED`, `SUBMITTED`, `PENDING`, `RESULT_CANCELED`, and empty `RESULT_OK` strings (`isSuccess = false`), calling `markPaymentFailed()` while keeping tickets locked!
5. **Confirming Tickets & Syncing Control Room (`BookingRepository.completePaymentTransaction`):**
   - Marks `payments/{id}` -> `"PAID"` with verified `txnRef`.
   - Flips linked bookings -> `"CONFIRMED"` / `"PAID"` and unlocks QR matrices.
   - Mirrors latest receipt details onto `users/{uid}` and calls `syncTempleDarshanTicketToDb()` to increment `bookedCount` on `temples/{templeId}/time_slots/{slotId}` and insert `temples/{templeId}/tickets/{bookingId}` (`source = "mobile-app"`).

### 34.2 Walkthrough 2 — How Google Sign-In Populates Your Profile Vault
1. User taps **Continue with Google** on `AuthScreen.kt`.
2. `GoogleSignInHelper.requestGoogleAccount(context)` queries Jetpack `CredentialManager` with `GetSignInWithGoogleOption` (automatically retrying with `GetGoogleIdOption` if needed).
3. Android returns a `GoogleIdTokenCredential` containing the JWT `idToken`, display name, email, and `profilePictureUri` (`photoUrl`).
4. `AuthRepository.signInWithGoogleIdToken(...)` signs into Firebase Auth via `GoogleAuthProvider.getCredential` and merges `name`, `email`, `photoUrl`, `phoneNumber`, and default `homeStation` into Cloud Firestore `users/{uid}`.
5. `ProfileSheet.kt` renders the synced profile photo via Coil alongside editable age, emergency contact, Aadhaar badge, and co-traveler cards!

### 34.3 Walkthrough 3 — One CCTV Frame Traveling From Lens to Guard Screen & Pilgrim App
1. **Capture (`_grab_loop`):** OpenCV reads a crisp frame via Windows `CAP_DSHOW`, RTSP TCP, or HTTP DroidCam stream, stamps `_latest_frame_seq`, and stores it atomically.
2. **Detection & Tracking (`_infer_loop`):** Every `frame_stride` frames, `YOLO.predict(classes=[0], imgsz=imgsz, conf=conf)` locates humans, passes boxes directly to `BYTETracker`, updates `CounterEngine.process_tracks(...)`, and updates gate entries/exits/ROI occupancy.
3. **Render & Binary Push (`_render_loop`):** Draws bounding boxes, `#track_id`, normalized `L1`/`L2` lines, directional entry arrows, and ROI zone rectangles, encodes JPEG bytes at `preview_fps` (`18 Hz`), and packs `[4B uint32 | UTF-8 JSON | JPEG]` onto `WS /ws/stream`.
4. **Electron & Mobile Sync (`App.jsx` -> `templeService.js` -> Firestore):** Electron renders the smooth JPEG feed via `URL.createObjectURL`, raises automated `Critical` overcrowding alerts if occupancy exceeds `criticalPct`, and publishes dual-schema telemetry (`temples/{id}/crowd_telemetry/live_status` + `live_crowd/{id}`) so pilgrims see wait times live!

---

## Chapter 35 — Physical Temple Rollout Handbook (CCTV Placement, Hardware Sizing & Localization)

### 35.1 Camera Placement & Hysteresis Calibration Guidelines
- **Overhead / 30°–45° Angled Doorway Placement:** Mount cameras looking slightly downward across queue corridors and archways so shoulders/heads separate cleanly for `YOLO26n`.
- **Mandatory `L1` / `L2` Separation:** Always place `line_outer (L1)` and `line_inner (L2)` roughly **`15%–25%` normalized frame height/width apart** inside `LineCalibrationCanvas.jsx`. Putting lines closer than `10%` eliminates the hysteresis cushion and risks double-counting people turning slightly inside narrow gates.
- **Hall Presence Monitoring (`count_present`):** Draw a rectangular `RoiConfig` enclosing only the active sanctum/queue hall interior while excluding outside walkways so waiting beggars or external traffic do not inflate hall occupancy warnings.

### 35.2 Control Room Hardware & OpenVINO Tuning Recommendations

| Temple Setup Scale | Recommended Hardware | Recommended `SettingsModal` Tuning |
|---|---|---|
| **1–2 Cameras (Small/Medium Shrine)** | Intel i3 / i5 Laptop (`8 GB RAM`), Windows 10/11 | `yolo26n_openvino_model`, `imgsz = 480`, `conf = 0.40`, `frame_stride = 2`, `preview_fps = 18` |
| **3–4 Cameras (Multi-Gate Corridor)** | Intel i5 / i7 Desktop/Laptop (`16 GB RAM`) | `yolo26n_openvino_model`, `imgsz = 320` or `480`, `frame_stride = 3`, `preview_fps = 15`, RTSP TCP streams |
| **Dry Run / Demo Workstation** | Any dev laptop (`no physical IP cams needed`) | Loop `.mp4` video profiles (`2cam_gate_setup.json`, `3cam_temple_setup.json`) or Android DroidCam Wi-Fi HTTP stream |

### 35.3 Android Compatibility & Multilingual Support (`AppLanguage`)

- **Android Version Range:** `minSdk = 24` (Android 7.0 Nougat) cleanly up through `targetSdk = 37` & `compileSdk = 37`, supporting 99%+ of active Android handsets across India while honoring modern edge-to-edge bars (`enableEdgeToEdge()`) and Android 11+ `<queries>` package visibility for UPI apps.
- **Native Language Support (`Models.kt` -> `AppLanguage`):**

| Language Enum | ISO Code | Display Label | Localized Greeting (`greeting`) |
|---|---|---|---|
| `AppLanguage.ENGLISH` | `"en"` | `English` | `"Namaste"` |
| `AppLanguage.TELUGU` | `"te"` | `తెలుగు` | `"నమస్కారం"` |
| `AppLanguage.HINDI` | `"hi"` | `हिन्दी` | `"नमस्ते"` |
| `AppLanguage.TAMIL` | `"ta"` | `தமிழ்` | `"வணக்கம்"` |

## Chapter 36 — Complete Reviewer & Viva FAQ (Common Architectural Questions Answered Clearly)

### Q1. Why can't a user fake a paid ticket by tapping Confirm or pressing Back inside the UPI app?
In `CheckoutCartScreen.kt` + `UpiPaymentSection.kt`, external UPI apps launch cleanly via `ActivityResultContracts.StartActivityForResult()` **without** `FLAG_ACTIVITY_NEW_TASK`, so Android pauses Checkout until PhonePe/GPay/Paytm/BHIM finishes and hands back an explicit response string. `parseUpiPaymentResponse` only returns `isSuccess = true` when `resultCode == Activity.RESULT_OK` AND `Status` is `"SUCCESS"`/`"COMPLETED"` or `responseCode == "00"`. Cancelled, declined, pending, or empty results trigger `markPaymentFailed()` and keep `BookingRecord.isQrUnlocked == false`.

### Q2. How do Android phones and the Temple Desktop Console share Darshan slots in real time?
Both clients read and write the exact same Cloud Firestore subcollection `temples/{templeId}/time_slots/{slotId}`:
- Temple admins create, edit, open, or close slots inside Electron `SlotsTicketsPage.jsx`.
- Pilgrim phones listen live via `CatalogRepository.observeTempleTimeSlots(templeId)` and disable `Closed`/`Full` windows immediately.
- Once a mobile user completes verified UPI checkout for `N` devotees, `BookingRepository.syncTempleDarshanTicketToDb` executes a Firestore transaction incrementing `bookedCount += N`, recalculating `"Filling Fast"` / `"Full"` status, and writing a `source = "mobile-app"` pass under `temples/{templeId}/tickets`.

### Q3. What happens inside thick stone temple corridors when mobile signal drops completely?
1. `AppConfig.ensureFirestorePersistence()` enables a **`100 MB` offline cache**, allowing already synced temples, bookings, and confirmed QR passes to render without network access.
2. `PreferencesManager` caches cart items (`cartCacheJson(uid)`) and community posts (`communityCacheJson`) locally via Jetpack DataStore.
3. `AiPlannerRepository.buildOfflineFallbackPlan()` generates realistic multi-day itineraries locally if AWS Lambda cannot be reached.

### Q4. Why does `cctv/` use 3 threads per camera and OpenVINO + direct `BYTETracker`?
On modest office laptops without Nvidia GPUs, running AI synchronously inside the camera frame-reading loop drops display rates to 3–5 FPS. Separating frame reading (`_grab_loop`), strided inference (`_infer_loop` behind `YOLO.predict` + direct `BYTETracker` without heavy optical flow), and 18 FPS HUD JPEG encoding (`_render_loop`) keeps guard feeds fluid while Intel OpenVINO IR (`yolo26n_openvino_model/`) accelerates CPU inference ~2×–3×.

### Q5. Why does `counter_engine.py` require TWO crossing lines (`L1` & `L2`) instead of one?
A single line double-counts anyone pausing or turning slightly right on top of the pixel threshold. Placing `line_outer (L1)` and `line_inner (L2)` with a middle **hysteresis dead-band** holds each tracked devotee's state stable inside the doorway until they walk cleanly out the opposite side, plus a `1.2s` cooldown prevents noisy re-triggers.

### Q6. What if Firestore Web Client rules reject a write from Electron?
`cctv/electron/src/firebase/templeService.js` probes `http://127.0.0.1:8765/api/health` (`firebase_admin_ready`) and automatically wraps mutations with `runWrite(...)`: if client Firestore rules return `permission-denied` or an Admin key (`serviceAccountKey.json`) is active, writes route transparently through Python's privileged `FirebaseAdminBridge` REST API (`/api/fs/*`).

## Chapter 37 — Master Quick-Reference Cheat Sheet (Endpoints, Firestore Paths & Key Constants)

### 37.1 Critical Constants, Ports & Cloud Endpoints

| Identifier | Exact Configured Value | Defined Inside |
|---|---|---|
| Firebase Project ID | `piligrimage-b1e49` | `mobile/app/google-services.json`, `cctv/electron/src/firebase/config.js` |
| Android Package & App ID | `com.example.piligrimage` (`Pilgrim`) | `mobile/app/build.gradle.kts`, `AndroidManifest.xml`, `strings.xml` |
| Android SDK Range | `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37` | `mobile/app/build.gradle.kts` |
| Firestore Offline Cache | `100 MB` (`100L * 1024L * 1024L`) | `AppConfig.kt` (`ensureFirestorePersistence()`) |
| AWS Optimizer Base URL | `https://88yhba6bgl.execute-api.ap-southeast-2.amazonaws.com/default/` | `AppConfig.kt` (`BASE_URL`) |
| AWS Optimizer Route | `POST .../default/piligrim` (`20L` second timeout) | `AppConfig.kt`, `TripPlannerApi.kt` |
| Verified UPI Merchant Payee | `+91 9381254685` / `9381254685@ybl` | `BookingRepository.kt`, `UpiPaymentSection.kt` |
| Checkout Timer Window | `5 minutes` (`300 seconds` = `300_000L ms`) | `BookingRepository.kt`, `CheckoutViewModel.kt` |
| Checkout Platform Taxes | `3%` (`(base * 0.03).coerceIn(18, 240)`) when paid; `₹0` if free | `BookingRepository.kt`, `CheckoutViewModel.kt` |
| Senior Citizen Priority Age | `age >= 60` (`TravelerInfo`, `CoTraveler`) | `Models.kt`, `CheckoutViewModel.kt` |
| Local FastAPI AI Server | `http://127.0.0.1:8765` (`WS /ws/stream`, Swagger `/docs`) | `cctv/python/backend.py`, `cctv/electron/main.js` |
| Vite Dev Server | `http://127.0.0.1:5173` | `cctv/electron/package.json` |
| Hysteresis Track Lock | `cooldown_sec = 1.2s`, `stale_ttl_sec = 8.0s` | `cctv/python/counter_engine.py` |
| Default AI Model Weights | `yolo26n_openvino_model` (fallback `yolo26n.pt`) | `cctv/python/models_manager.py` |

### 37.2 One-Glance Cloud Firestore Collection Cheat Sheet

- **Shrine Root & Live Ops:** `temples/{templeId}`, `temples/{id}/cameras/{camId}`, `temples/{id}/time_slots/{slotId}`, `temples/{id}/tickets/{ticketId}`, `temples/{id}/crowd_telemetry/live_status`, `temples/{id}/security_alerts/{alertId}`, `temples/{id}/operator_auth/credentials`
- **Public Mobile Telemetry & Travel Catalogs:** `live_crowd/{templeId}`, `trains/{id}`, `buses/{id}`, `flights/{id}`, `stays/{id}`, `guides/{id}`, `config/cab_pricing`
- **Personal Account, Cart, Checkout & Community:** `users/{uid}`, `cart_items/{itemId}`, `bookings/{bookingId}`, `payments/{paymentId}`, `trips/{tripId}`, `community_posts/{postId}`, `feedback/{feedbackId}`
