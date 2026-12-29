# Aether Ecosystem v3.0.0 — Multi-APK Architecture & Catalog

## 1. Architecture Overview
Aether v3.0.0 transforms the ecosystem from a single monolithic app into **45 individually installable, independently maintainable, independently updateable Android APKs** built on a shared **Aether Core** layer. Every app runs on top of standard Android (API 26–35) with **zero root, zero bootloader unlock, zero custom ROM, and zero device wipe**.

### Shared Core Libraries
- `:core:model` — Data models, settings schema, module lifecycle models (`ACTIVE` / `SUSPENDED` / `DISABLED`), performance profiles (`LITE` / `BALANCED` / `ULTRA`).
- `:core:theme` — 16 themes, 5 visual profiles, WCAG contrast math, luminance-aware accents.
- `:core:designsystem` — Liquid Glass / Frosted Glass surfaces, typography, spacing, reusable Compose components.
- `:core:data` — DataStore persistence and app registry.
- `:core:system` — OEM detection (Samsung One UI, Xiaomi HyperOS, HONOR MagicOS), permissions, lifecycle, error buffer, `AetherEngine`.
- `:core:bridge` — `AetherEcosystemCatalog` (all 45 APKs) and `AetherEcosystemBridge` (safe package inspection, safe launch, non-crashing ThemeProvider reads).
- `:core:appkit` — `AetherStandaloneShell` giving every optional standalone APK built-in **Aether On Demand** lifecycle controls (Active / Suspended / Disabled), performance profile selector, permission summary, and safe links to Aether Settings / Aether Home.

### Preserved Existing Feature Modules
All working v2.1.0 feature modules remain intact and power the flagship standalone APKs directly:
`:feature:home`, `:feature:icons`, `:feature:studio`, `:feature:lock`, `:feature:control`, `:feature:notifications`, `:feature:settings`, `:feature:modules`, `:feature:devicecenter`.

### Preserved Legacy Standalone Apps
- **Aether Weather** (`com.aether.weather`) — `:apps:aether-weather`
- **Aether Notes** (`com.aether.notes`) — `:apps:aether-notes`
- **Aether Flow** (`com.aether.flow`) — `:apps:aether-flow`

These modules preserve the standalone app boundaries and theme-bridge integration so existing working codebases drop in cleanly without rewriting working features.

## 2. All 45 Individually Buildable APKs

| # | Module | App Name | Application ID | Gradle Task | Artifact Name (Debug) |
|---|---|---|---|---|---|
| 1 | `aether-home` | Aether Home | `com.aether.home` | `:apps:aether-home:assembleDebug` | `aether-home-v3.0.0-debug` |
| 2 | `aether-settings` | Aether Settings | `com.aether.settings` | `:apps:aether-settings:assembleDebug` | `aether-settings-v3.0.0-debug` |
| 3 | `aether-lock` | Aether Lock | `com.aether.lock` | `:apps:aether-lock:assembleDebug` | `aether-lock-v3.0.0-debug` |
| 4 | `aether-control` | Aether Control | `com.aether.control` | `:apps:aether-control:assembleDebug` | `aether-control-v3.0.0-debug` |
| 5 | `aether-notifications` | Aether Notifications | `com.aether.notifications` | `:apps:aether-notifications:assembleDebug` | `aether-notifications-v3.0.0-debug` |
| 6 | `aether-files` | Aether Files | `com.aether.files` | `:apps:aether-files:assembleDebug` | `aether-files-v3.0.0-debug` |
| 7 | `aether-gallery` | Aether Gallery | `com.aether.gallery` | `:apps:aether-gallery:assembleDebug` | `aether-gallery-v3.0.0-debug` |
| 8 | `aether-media` | Aether Media | `com.aether.media` | `:apps:aether-media:assembleDebug` | `aether-media-v3.0.0-debug` |
| 9 | `aether-browser` | Aether Browser | `com.aether.browser` | `:apps:aether-browser:assembleDebug` | `aether-browser-v3.0.0-debug` |
| 10 | `aether-reader` | Aether Reader | `com.aether.reader` | `:apps:aether-reader:assembleDebug` | `aether-reader-v3.0.0-debug` |
| 11 | `aether-translate` | Aether Translate | `com.aether.translate` | `:apps:aether-translate:assembleDebug` | `aether-translate-v3.0.0-debug` |
| 12 | `aether-print` | Aether Print | `com.aether.print` | `:apps:aether-print:assembleDebug` | `aether-print-v3.0.0-debug` |
| 13 | `aether-security-center` | Aether Security Center | `com.aether.securitycenter` | `:apps:aether-security-center:assembleDebug` | `aether-security-center-v3.0.0-debug` |
| 14 | `aether-weather` | Aether Weather | `com.aether.weather` | `:apps:aether-weather:assembleDebug` | `aether-weather-v3.0.0-debug` |
| 15 | `aether-notes` | Aether Notes | `com.aether.notes` | `:apps:aether-notes:assembleDebug` | `aether-notes-v3.0.0-debug` |
| 16 | `aether-flow` | Aether Flow | `com.aether.flow` | `:apps:aether-flow:assembleDebug` | `aether-flow-v3.0.0-debug` |
| 17 | `aether-calendar` | Aether Calendar | `com.aether.calendar` | `:apps:aether-calendar:assembleDebug` | `aether-calendar-v3.0.0-debug` |
| 18 | `aether-tasks` | Aether Tasks | `com.aether.tasks` | `:apps:aether-tasks:assembleDebug` | `aether-tasks-v3.0.0-debug` |
| 19 | `aether-focus` | Aether Focus | `com.aether.focus` | `:apps:aether-focus:assembleDebug` | `aether-focus-v3.0.0-debug` |
| 20 | `aether-calculator` | Aether Calculator | `com.aether.calculator` | `:apps:aether-calculator:assembleDebug` | `aether-calculator-v3.0.0-debug` |
| 21 | `aether-recorder` | Aether Recorder | `com.aether.recorder` | `:apps:aether-recorder:assembleDebug` | `aether-recorder-v3.0.0-debug` |
| 22 | `aether-scanner` | Aether Scanner | `com.aether.scanner` | `:apps:aether-scanner:assembleDebug` | `aether-scanner-v3.0.0-debug` |
| 23 | `aether-clock` | Aether Clock | `com.aether.clock` | `:apps:aether-clock:assembleDebug` | `aether-clock-v3.0.0-debug` |
| 24 | `aether-connect` | Aether Connect | `com.aether.connect` | `:apps:aether-connect:assembleDebug` | `aether-connect-v3.0.0-debug` |
| 25 | `aether-studio` | Aether Studio | `com.aether.studio` | `:apps:aether-studio:assembleDebug` | `aether-studio-v3.0.0-debug` |
| 26 | `aether-device-center` | Aether Device Center | `com.aether.devicecenter` | `:apps:aether-device-center:assembleDebug` | `aether-device-center-v3.0.0-debug` |
| 27 | `aether-automation-studio` | Aether Automation Studio | `com.aether.automationstudio` | `:apps:aether-automation-studio:assembleDebug` | `aether-automation-studio-v3.0.0-debug` |
| 28 | `aether-vault` | Aether Vault | `com.aether.vault` | `:apps:aether-vault:assembleDebug` | `aether-vault-v3.0.0-debug` |
| 29 | `aether-backup` | Aether Backup | `com.aether.backup` | `:apps:aether-backup:assembleDebug` | `aether-backup-v3.0.0-debug` |
| 30 | `aether-sync` | Aether Sync | `com.aether.sync` | `:apps:aether-sync:assembleDebug` | `aether-sync-v3.0.0-debug` |
| 31 | `aether-ambient` | Aether Ambient | `com.aether.ambient` | `:apps:aether-ambient:assembleDebug` | `aether-ambient-v3.0.0-debug` |
| 32 | `aether-shelf` | Aether Shelf | `com.aether.shelf` | `:apps:aether-shelf:assembleDebug` | `aether-shelf-v3.0.0-debug` |
| 33 | `aether-search` | Aether Search | `com.aether.search` | `:apps:aether-search:assembleDebug` | `aether-search-v3.0.0-debug` |
| 34 | `aether-live-capsule` | Aether Live Capsule | `com.aether.livecapsule` | `:apps:aether-live-capsule:assembleDebug` | `aether-live-capsule-v3.0.0-debug` |
| 35 | `aether-widgets-studio` | Aether Widgets Studio | `com.aether.widgetsstudio` | `:apps:aether-widgets-studio:assembleDebug` | `aether-widgets-studio-v3.0.0-debug` |
| 36 | `aether-canvas` | Aether Canvas | `com.aether.canvas` | `:apps:aether-canvas:assembleDebug` | `aether-canvas-v3.0.0-debug` |
| 37 | `aether-profiles` | Aether Profiles | `com.aether.profiles` | `:apps:aether-profiles:assembleDebug` | `aether-profiles-v3.0.0-debug` |
| 38 | `aether-time-machine` | Aether Time Machine | `com.aether.timemachine` | `:apps:aether-time-machine:assembleDebug` | `aether-time-machine-v3.0.0-debug` |
| 39 | `aether-companion` | Aether Companion | `com.aether.companion` | `:apps:aether-companion:assembleDebug` | `aether-companion-v3.0.0-debug` |
| 40 | `aether-diagnostics` | Aether Diagnostics | `com.aether.diagnostics` | `:apps:aether-diagnostics:assembleDebug` | `aether-diagnostics-v3.0.0-debug` |
| 41 | `aether-accessibility-studio` | Aether Accessibility Studio | `com.aether.accessibilitystudio` | `:apps:aether-accessibility-studio:assembleDebug` | `aether-accessibility-studio-v3.0.0-debug` |
| 42 | `aether-developer-mode` | Aether Developer Mode | `com.aether.developermode` | `:apps:aether-developer-mode:assembleDebug` | `aether-developer-mode-v3.0.0-debug` |
| 43 | `aether-recovery` | Aether Recovery | `com.aether.recovery` | `:apps:aether-recovery:assembleDebug` | `aether-recovery-v3.0.0-debug` |
| 44 | `aether-personalization-lab` | Aether Personalization Lab | `com.aether.personalizationlab` | `:apps:aether-personalization-lab:assembleDebug` | `aether-personalization-lab-v3.0.0-debug` |
| 45 | `aether-share` | Aether Share | `com.aether.share` | `:apps:aether-share:assembleDebug` | `aether-share-v3.0.0-debug` |

## 3. Compatibility & Verification Status
- **Minimum SDK:** Android 8.0 (API 26)
- **Target / Compile SDK:** Android 15 (API 35)
- **Low-End Focus:** Samsung Galaxy A07 (3–4 GB RAM) — use **Lite** profile (`ambientBackdropEnabled = false`, reduced blur, minimal animation).
- **OEM Notes:** Samsung One UI, Xiaomi HyperOS, and HONOR MagicOS may restrict background listeners, exact alarms, or protected Quick Settings/Keyguard surfaces. All apps explain these boundaries and fall back cleanly.
- **Sandbox Verification Note:** Static code checks (XML, bracket balance, package paths, Gradle wiring, zero `!!`) run inside the Linux sandbox. **Actual APK compilation, signing, and physical-device benchmarks must run in GitHub Actions or Android Studio** because no Android SDK or Gradle daemon is installed in this sandbox.
