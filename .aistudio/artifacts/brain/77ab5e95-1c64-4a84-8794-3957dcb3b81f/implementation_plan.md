# CareRoute — Indian Govt OPD & Doctor Booking Redesign

Rebrand the application to **CareRoute** and transform its visual identity around the uploaded CareRoute lotus-and-routing emblem, pairing a calm warm-ivory, Indian navy, saffron, and emerald palette with a simple, clutter-free Indian government hospital OPD workflow.

## User Review & Critical Decisions

> [!IMPORTANT]
> All core branding, theme, and logo placement choices below were confirmed directly by you and govern the implementation.

- **Confirmed Decision 1 (Brand Identity)**: Rename the app from MedTriage to **CareRoute** across the Android launcher label, platform metadata, build project name, top bar wordmark (`Care` in Indian Navy + `Route` in Saffron), and Java CLI header—while preserving the internal package namespace and application ID so existing installs remain compatible.
- **Confirmed Decision 2 (Visual Theme)**: Replace the retro 8-bit dark theme with a **Clean Ivory, Indian Navy, Saffron, and Emerald** civic healthcare aesthetic drawn directly from the uploaded CareRoute emblem, defaulting to Warm Ivory light mode with an optional Navy Dark mode toggle.
- **Confirmed Decision 3 (Logo Integration)**: Embed the uploaded CareRoute artwork across four touchpoints: the **Android Adaptive Launcher Icon**, the **App Top Header**, the **Triage Hero Card**, and the **OPD Parchee Receipt** modal.

## 1. Overview & Core Concept

- **What It Does**: Provides an Indian District Government Hospital OPD Triage & Doctor Booking experience powered by a pure-Java OOP core (`Doctor` and `Appointment` inheritance hierarchies, runtime polymorphism for `₹` fee subsidies and patient eligibility, method overloading, ward bed & casualty bay tracking, and an interactive Java CLI drawer).
- **Target Audience / Persona**: Indian public-hospital OPD receptionists, triage nurses, and citizens checking department routing, PM-JAY / BPL waivers, Senior Citizen concessions, CGHS coverage, and open ward beds.
- **Key Value**: Pairs authentic Indian civic hospital clarity (simple Parchee intake, `₹` tariffs, Indian doctor roster, Hinglish symptom matching) with a cohesive, trustworthy brand identity anchored by the CareRoute emblem.

## 2. User Experience & Visual Design

- **Key User Flows**:
  1. **OPD Triage & Parchee Booking**: User sees a clean CareRoute hero card with the lotus-routing emblem, live open ward beds, and casualty bay readiness -> taps a quick Indian OPD preset or fills `OPD No.`, `Name`, `Age`, `Gender`, `Symptom`, `Govt Scheme`, `Urgency`, and `Time Slot` -> confirms or changes the auto-assigned department -> taps a single primary Saffron/Navy CTA or picks an eligible doctor slot to generate the **CareRoute OPD Parchee**.
  2. **Wards & Doctors Roster**: Displays live Casualty Bays (`TRAUMA-BAY-1..3`), clean rounded ward capacity progress bars (`WARD-CARD`, `WARD-ORTH`, `WARD-GENM`, `WARD-DERM`, `WARD-PEDI`), department filter pills, and Indian specialist cards with `₹` tariffs.
  3. **OPD Tokens & Parchee Receipts**: Lists issued `StandardAppointment` tokens and `PriorityEmergencyAppointment` casualty dispatches with `₹` subsidy savings, official CareRoute-branded Parchee preview dialog, and one-tap cancellation restoring slots, beds, and bays.
  4. **Slide-Over CLI & OOP Drawer**: Accessible from the top bar `CLI` pill, offering the interactive pure-Java `ConsoleSession` and live `List<Doctor>` polymorphism probe without cluttering the primary hospital workflow.

- **Visual Identity & Theme**:
  - *Aesthetic Direction*: Clean Indian civic editorial healthcare—calm, high-legibility, warm paper cards with crisp rounded corners (`16.dp`–`22.dp`) and `1.dp` hairline borders instead of heavy notched pixel frames.
  - *Color Palette & Mood*:
    - `--background`: Warm Ivory `#FAF8F4` (echoing the logo backdrop)
    - `--surface`: Crisp White `#FFFFFF` with Soft Stone `#F1EDE4` recessed chips/trays and `#E4DEC9` hairlines
    - `--primary`: Deep Indian Navy `#142645` (matching `Care` and cross arms)
    - `--accent`: Saffron Orange `#F59326` (matching `Route` and cardiology/triage arrows)
    - `--secondary`: Lotus Emerald `#0A8754` (matching pediatric/waiver lotus leaves & `FREE` badges)
    - `--tertiary`: Marigold Gold `#D09B3E` (matching decorative lotus petals & medium urgency)
    - `--error`: Casualty Red `#C62828` (emergency trauma dispatches)
    - Optional Dark Navy mode (`#0C1524` background, `#132038` surface, `#F59326` saffron, `#FAF8F4` ink) selectable via the top-bar toggle.
  - *Typography & Hierarchy*: Modern geometric sans **Space Grotesk** / **Plus Jakarta Sans** for clean headings (matching the CareRoute wordmark) paired with **Plus Jakarta Sans** body copy and **JetBrains Mono** for OPD numbers, time slots, tariffs, and CLI logs.
  - *Component Styling & Layout*: Material 3 rounded cards (`RoundedCornerShape(18.dp)`), soft pill filter chips (`48.dp` accessible height), segmented clean ward bars, subtle CareRoute lotus/cross accents, and full `WindowInsets.safeDrawing` edge-to-edge padding.

- **Interactive Feedback & Motion**: Smooth spring card expansion (`animateContentSize`), animated slide-over drawer with `BackHandler`, instant department re-routing while typing symptoms, and clear inline validation banners + CareRoute OPD Parchee modal on booking.

## 3. Key Product Decisions & Trade-Offs

- **Decision 1 — Asset Processing for Launcher & In-App Use**:
  - *Chosen Approach*: Convert the uploaded `.webp` CareRoute logo cleanly into PNG drawable assets (keeping the full emblem + wordmark for the OPD Parchee / splash showcase and cropping a centered mandala emblem version for the compact top bar and `66.dp` adaptive launcher foreground on a matching `#FAF8F4` ivory background).
  - *Why*: The full square graphic includes small subtitle text that becomes illegible at `34.dp` in a top bar or small launcher icon; extracting the central lotus-cross mandala for compact slots while showing the full CareRoute lockup in larger hero/receipt slots keeps every placement razor-sharp.
  - *Alternatives Considered*: Scaling the entire text-heavy square down into a `34.dp` icon, which would make the small tagline unreadable.

- **Decision 2 — Transition from 8-Bit Pixel Framing to Clean Civic Editorial Cards**:
  - *Chosen Approach*: Replace `Silkscreen` pixel typography and notched pixel borders with rounded editorial surfaces and Space Grotesk / Plus Jakarta Sans typography while preserving all simplified Indian OPD screens and state logic.
  - *Why*: Matches the clean, authoritative civic healthcare feel of the CareRoute logo and keeps the UI calm and easy to read on mobile counters.
  - *Alternatives Considered*: Keeping heavy pixel borders around a modern rounded lotus logo, which would create visual friction.

- **Decision 3 — Preserving Pure-Java OOP Core & Existing Unit Test Contracts**:
  - *Chosen Approach*: Keep all `com.hospital.*` OOP classes framework-free and preserve existing test keys/messages while updating the CLI banner text to `CAREROUTE GOVT HOSPITAL OPD CLI`.
  - *Why*: Guarantees `javac` CLI compilation and all 5 unit tests continue passing with zero regressions.

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

```
┌──────────────────────────────────────────────────────────────────────┐
│                       CareRoute Android UI (Compose)                 │
│  TopBar (Mandala Logo + "CareRoute" + Theme Toggle + CLI Pill)       │
├──────────────────────┬───────────────────────┬───────────────────────┤
│   OPD Triage Screen  │  Wards & MDs Screen   │   OPD Tokens Screen   │
│  • CareRoute Hero    │  • Casualty Bays      │  • Parchee List       │
│  • Indian Presets    │  • Ward Bed Bars      │  • CareRoute Parchee  │
│  • Parchee Form      │  • Dept Filter        │    Receipt Modal      │
│  • Auto-Route & Book │  • Indian MD Roster   │  • Cancel & Free Slot │
└──────────┬───────────┴───────────┬───────────┴───────────┬───────────┘
           │                       │                       │
           ▼                       ▼                       ▼
┌──────────────────────────────────────────────────────────────────────┐
│                 HospitalViewModel (MVVM StateFlow)                   │
│       + Slide-Over Developer Drawer (ConsoleOopDrawerContent)        │
└──────────────────────────────────┬───────────────────────────────────┘
                                   │
                                   ▼
┌──────────────────────────────────────────────────────────────────────┐
│               Pure Java OOP Core (com.hospital.*)                    │
│  • DepartmentTriageService (Auto-routing + Hinglish/English tags)    │
│  • BookingService (List<Doctor>, Map<String, Doctor>, Overloads)     │
│  • Doctor Hierarchy (Cardio, Ortho, GP, Pediatric, Derm + ₹ Subsidy) │
│  • Appointment Hierarchy (Standard vs PriorityEmergency + Wards/Bays)│
│  • ConsoleSession (Shared CLI state machine)                         │
└──────────────────────────────────────────────────────────────────────┘
```

- **Data Model & State**: `HospitalViewModel` continues managing `HospitalUiState` (`patientId`, `patientName`, `ageText`, `gender`, `subsidyCategory`, `primarySymptom`, `severityLevel`, `preferredSlot`, `manualOverrideDepartment`, `wards`, `emergencyBays`, `doctors`, `appointments`, `dispatchLogs`, `terminalEntries`) synchronously backed by `BookingService`.
- **Asset & Branding Sync**: Synchronize `"CareRoute"` across platform metadata, Gradle project name, Android string resources, adaptive launcher mipmaps/drawables, and `Main.java` / `ConsoleSession.java` banner output.
- **Verification**: Verify Android build compilation (`compile_applet`), run `HospitalOopSystemTest` via Gradle unit tests, and run `javac` + `java com.hospital.app.Main` CLI verification after implementation.
