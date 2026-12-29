# Android Version & OEM Compatibility Matrix

## SDK Targets

| Setting | Value | Rationale |
| --- | --- | --- |
| `minSdk` | **26 (Android 8.0 Oreo)** | Realistic floor supporting adaptive icons, modern notification channels, `Color` APIs, Jetpack Compose, and DataStore across virtually all active devices. |
| Full Glass Tier | **31 (Android 12+)** | Enables hardware-accelerated `RenderEffect` blur (`Modifier.blur`) inside Compose glass layers. |
| `targetSdk` / `compileSdk` | **35 (Android 15)** | Edge-to-edge enforcement, predictive back readiness, modern Play/platform compatibility. |

## Non-Root Rendering Strategy

| Device Capability | Effective Mode | Behavior |
| --- | --- | --- |
| API 31+, non-low-RAM, Battery Saver off | `LIQUID_BLUR` | Layered background blur + gradient tint + specular reflection + refraction border. |
| API 26–30, low-RAM, or Battery Saver active | `FROSTED_FALLBACK` | Multi-stop translucent frosted tint + specular highlight + refraction border (no GPU blur cost). |
| Glass disabled or High Contrast enabled | `SOLID_ACCESSIBLE` | Clean opaque surface with strong borders and guaranteed WCAG legibility. |

## OEM Compatibility Notes

### Samsung One UI
- **Visual effects:** Third-party apps cannot blur live behind system panels or the wallpaper dynamically across windows; Aether renders layered blur cleanly inside its own shell surfaces.
- **Background limits:** One UI *Sleeping Apps* and *Deep Sleeping Apps* can pause scheduled theme switches or widget refreshes unless Aether is set to **Unrestricted** battery usage.
- **Insets:** Floating bottom navigation respects gesture pill / 3-button insets via `navigationBarsPadding()` and `statusBarsPadding()`.

### Xiaomi HyperOS
- **Background limits:** HyperOS aggressively kills background services and restricts pop-up overlays. Users must manually enable **Autostart** and battery **No restrictions** for persistent features.
- **Blur throttling:** Mid-range HyperOS devices sometimes disable cross-window blur; `AetherGlassSurface` automatically falls back to `FROSTED_FALLBACK` when jank rises or hardware blur is unavailable.
- **Permissions:** Overlay (`SYSTEM_ALERT_WINDOW`) requires explicit navigation to HyperOS App Info special permissions.

### HONOR MagicOS
- **Power management:** MagicOS Power Genius can terminate background services unless configured under **App launch → Manage manually**.
- **System boundaries:** Lock screen, Quick Settings, and notification shade cannot be replaced without root. Aether focuses on shell UI, floating glass navigation, widgets, and ecosystem cohesion.
- **Display edges:** Curved displays benefit from generous horizontal screen padding (`20.dp`).

### Pixel / AOSP
- Closest to reference Android behavior with predictable `RenderEffect` blur on API 31+.
- SystemUI remains owner of status bar, Quick Settings, and lock screen (non-root limitation).

## Universal Non-Root Limitations (All Manufacturers)
Without root, bootloader unlock, or a custom ROM, Aether OS **cannot**:
1. Replace the OS kernel, SystemUI notification shade, Quick Settings internals, or native system lock screen security.
2. Intercept arbitrary protected app windows or inject blur directly into another app's process.
3. Grant itself special permissions (`SYSTEM_ALERT_WINDOW`, `POST_NOTIFICATIONS`, `EXACT_ALARMS`, battery exemption) without explicit user approval.
