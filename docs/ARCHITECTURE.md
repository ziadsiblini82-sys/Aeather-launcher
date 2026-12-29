# Aether OS — Architecture & Decisions

## Core Design Principle
Aether OS operates as an **unprivileged user-space experience layer** on top of existing Android installations. It never requires root, bootloader unlocking, flashing a custom ROM, wiping user data, or replacing SystemUI.

## Module Dependency Graph

```
:app
 ├── :core:designsystem
 │    ├── :core:theme
 │    │    └── :core:model
 │    └── :core:model
 ├── :core:data
 │    └── :core:model
 ├── :core:system
 │    └── :core:model
 └── :core:theme / :core:model
```

## Key Architectural Decisions (ADRs)

### ADR-01: Keep Existing Aether Apps Standalone During Stage 1
- **Decision:** Keep **Aether Weather** (`com.aether.weather`), **Aether Notes** (`com.aether.notes`), and **Aether Flow** (`com.aether.flow`) as standalone installable APKs. Connect them through `AetherAppRegistry` and `<queries>` package visibility in `AndroidManifest.xml`.
- **Rationale:** Zero risk of breaking currently working apps, clean side-by-side testing, and an incremental migration path in Stage 2 (shared theme token bridge via ContentProvider / Intent extras or Gradle module extraction).

### ADR-02: Isolate Blur to the Glass Background Layer
- **Decision:** Inside `AetherGlassSurface`, `Modifier.blur(...)` is applied **only** to an internal background `Box`, never to the container holding foreground text or icons.
- **Rationale:** Applying blur to a parent blurs foreground typography. Layering preserves sharp text, WCAG legibility, and allows instant fallback to frosted gradients on API < 31 or low-RAM hardware.

### ADR-03: Pure Kotlin `:core:model` Module
- **Decision:** `:core:model` uses `kotlin-jvm` with zero Android dependencies.
- **Rationale:** Fast JVM unit tests without Robolectric or emulators, strict separation of business rules from framework APIs, and easy reuse across future modules or companion tools.

### ADR-04: Centralized Settings with Safe Corruption Recovery
- **Decision:** `DataStoreAetherSettingsRepository` stores versioned JSON (`schemaVersion = 1`) via Jetpack Preferences DataStore with range clamping on read/write and silent fallback to defaults on corrupt payloads.

### ADR-05: Luminance-Aware Contrast Guardrails
- **Decision:** Every theme palette computes `contrastRatio` and `onAccent` dynamically using WCAG relative luminance math (`AetherColorMath`), fixing the low-contrast white-on-bright-accent issue identified during the Aether Flow audit.
