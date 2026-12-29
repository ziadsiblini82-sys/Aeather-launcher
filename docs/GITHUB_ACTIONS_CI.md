# GitHub Actions CI/CD — Multi-APK Build Pipeline

## Workflows
1. **`.github/workflows/build-apk.yml`** — Builds all **45 individual Aether APKs** as separate GitHub Actions artifacts via a matrix strategy (`fail-fast: false`).
   - **Manual Dispatch (`workflow_dispatch`):** Choose `build_type` (`debug` or `release`) and `target_app` (`all` or any single module key such as `aether-home`).
   - **Selective Change Detection (`push` / `pull_request`):**
     - Edits to `core/**`, `gradle/**`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, or `build-apk.yml` rebuild **all 45 APKs**.
     - Edits to `feature/<name>/**` rebuild **only the exact dependent APKs** (for example, `feature/icons/` rebuilds `aether-home` and `aether-studio`).
     - Edits to `apps/<module>/**` rebuild **only that single APK**.
   - **Strict Verification:** Fails explicitly if the module directory is missing, Gradle exits non-zero, or the expected `.apk` under `apps/<module>/build/outputs/apk/<build_type>/` is absent. Uploads `build-<module>.log` automatically on failure.
   - **Artifact Naming:** `<module>-v3.0.0-<build_type>` (one separate downloadable artifact per APK).

2. **`.github/workflows/release-app.yml`** — Independent per-app release workflow.
   - Trigger via Git tag matching `aether-*-v*` (e.g., `aether-home-v3.0.1`) or manual `workflow_dispatch`.
   - Builds, signs, verifies, and publishes a GitHub Release **only for that one application** without rebuilding the other 44 APKs.

## Required GitHub Secrets (for signed release builds)
Never commit keystores or passwords to the repository. Configure these Repository Secrets:
- `AETHER_KEYSTORE_BASE64` — Base64-encoded release `.jks` keystore file
- `AETHER_KEYSTORE_PASSWORD` — Keystore password
- `AETHER_KEY_ALIAS` — Signing key alias
- `AETHER_KEY_PASSWORD` — Key password

## Local CLI Build Examples
```bash
# Build a single APK
gradle :apps:aether-home:assembleDebug

# Build a single signed release APK (with env vars set)
gradle :apps:aether-settings:assembleRelease
```
