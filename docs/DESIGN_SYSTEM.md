# Aether OS — Design System Specification

## Visual Identity
Aether OS pairs **spacious, fluid motion** with **deep customization** while preserving an original Aether identity: calm deep atmospheres, layered liquid glass, sharp typography, and effortless readability.

## Signature Glass Material Stack
1. **Ambient Backdrop (`AetherAmbientBackdrop`)** — Soft radial atmospheric orbs drifting gently when motion is enabled.
2. **Depth Shadow** — Tinted ambient/spot shadow scaled by `depthElevationDp`.
3. **Refraction Border** — Diagonal linear gradient blending a crisp specular white top-left highlight into theme accent refraction and base border.
4. **Isolated Blur Layer** — API 31+ `Modifier.blur` applied **only** to the background fill layer.
5. **Specular Reflection Sheen** — Subtle top-edge vertical sheen controlled by `reflectionStrength`.
6. **Foreground Content** — Unblurred, high-contrast typography and iconography.

## Core Tokens (`AetherTokens.kt`)
- **Spacing:** `4 / 8 / 12 / 16 / 20 / 24 / 32 dp` (screen horizontal: `20.dp`, section gap: `24.dp`).
- **Corner Radii:** `10 / 14 / 20 / 24 / 30 / pill (999 dp)`.
- **Elevation:** `0 / 4 / 10 / 18 / 24 dp`.
- **Motion:** Fluid spring (`damping 0.80`, `stiffness MediumLow`), Snappy spring (`damping 0.72`, `stiffness Medium`), Tween (`180ms` fast, `280ms` standard, `420ms` relaxed).
- **Typography:** Spacious sans-serif hierarchy (`36sp` Display Large down to `10.5sp` Label Small) with a `1.15×` Large Text accessibility multiplier.

## Theme Catalog (16 Built-in Themes)
- **Dark (8):** Midnight, Obsidian (AMOLED), Graphite, Aurora, Cyberpunk, Deep Ocean, Violet Night, Crimson.
- **Light (8):** Pure White, Arctic, Soft Cloud, Lavender, Sage, Sandstone, Rose, Minimal Grey.
- **Starter Profiles (5):** Midnight Workspace, Lavender Dreams, Arctic Minimal, Nature Mode, Pure AMOLED.
