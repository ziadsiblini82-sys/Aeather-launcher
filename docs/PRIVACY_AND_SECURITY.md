# Aether OS v1.0.0 — Privacy & Security Policy

## Core Guarantee
Aether OS runs 100% locally on-device with **zero cloud accounts, zero telemetry, zero ads, and zero analytics tracking**.

## Permissions & Rationale

| Permission | Required? | Purpose | Fallback if Denied |
| --- | --- | --- | --- |
| `POST_NOTIFICATIONS` (API 33+) | Optional | Ecosystem reminders & status alerts | App works fully without notifications |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | Optional (manual toggle) | On-device bounded notification history & grouping in **Aether Notifications** | Local history remains empty; zero data read |
| `PackageManager <queries>` | Manifest visibility | Lists installed apps for **Aether Home**, icon packs, and Aether ecosystem launch | Only visible apps appear |
| `content://com.aether.os.theme/active` | Read-only provider | Shares non-sensitive color/glass/clock theme tokens with **Aether Weather**, **Aether Notes**, and **Aether Flow** | All writes return `null`/`0` |

## Security Boundaries
1. **Lock Screen Integrity:** `LockPreviewActivity` uses `setShowWhenLocked(true)` only for optional ambient presentation and delegates unlocking to Android's native `KeyguardManager`. It **never** disables, bypasses, or stores PINs, passwords, patterns, or biometrics.
2. **Release Signing:** Production signing reads credentials exclusively from CI environment variables (`AETHER_KEYSTORE_PATH`, `AETHER_KEYSTORE_PASSWORD`, `AETHER_KEY_ALIAS`, `AETHER_KEY_PASSWORD`). No keystores or passwords are committed to source control.
3. **Code Shrinking:** Release builds enable R8 (`isMinifyEnabled = true`, `isShrinkResources = true`) with explicit keep rules only for Kotlinx Serialization models and exported Android components.
