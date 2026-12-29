# Aether OS v1.0.0

A complete, non-root Android experience layer built with **Kotlin**, **Jetpack Compose**, and **Material 3** — zero custom ROM, zero bootloader unlocking, zero rooting, and zero device wipe required.

## Included Modules (13)
- `:app` — Experience shell, onboarding, launcher entry, `LockPreviewActivity`, and `AetherThemeProvider`
- `:core:model`, `:core:theme`, `:core:designsystem`, `:core:data`, `:core:system`, `:core:bridge`
- `:feature:home`, `:feature:icons`, `:feature:studio`, `:feature:lock`, `:feature:control`, `:feature:notifications`, `:feature:settings`

## Build & Release
- Debug CI: `.github/workflows/build-apk.yml` (`gradle test :app:assembleDebug`)
- Release CI: `.github/workflows/release-apk.yml` (R8-minified + env-driven signing)

## Documentation
- [Final Engineering Report](docs/FINAL_REPORT.md)
- [Compatibility Matrix (incl. Samsung Galaxy A07 / One UI / HyperOS / MagicOS)](docs/COMPATIBILITY_MATRIX.md)
- [Privacy & Security](docs/PRIVACY_AND_SECURITY.md)
- [User Guide (Install / Update / Switch Back / Uninstall)](docs/USER_GUIDE.md)
- [Release Notes](docs/RELEASE_NOTES.md)
- [Architecture](docs/ARCHITECTURE.md)
