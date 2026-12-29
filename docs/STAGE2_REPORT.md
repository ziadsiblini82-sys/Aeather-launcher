# Aether OS — Stage 2 Report (Core Experience)

## Built in Stage 2 (Preserving 100% of Stage 1)

### 1. `:feature:home` — Aether Home (Real Android Launcher)
- Registered with `ACTION_MAIN` + `CATEGORY_LAUNCHER` + `CATEGORY_HOME` + `CATEGORY_DEFAULT` in `AndroidManifest.xml` so Android lists **Aether Home** as a selectable default home app.
- Customizable multi-page `HorizontalPager` (1–5 pages), grid columns (3–6), horizontal margins, spacing, labels, persistent glass dock (3–6 items), built-in Aether Glance card, folders (create/open/delete/add apps), wallpaper modes (Ambient Theme / Gradient Preset / Custom URI slot), gestures (swipe up, swipe down, double tap), and full **App Drawer** (search, auto-classified categories, sorting `A–Z`, `Z–A`, `Category`, `Recent`, long-press shortcuts: Pin to Home, Add to Folder, Customize Icon, App Info, Uninstall).
- Includes one-tap **Default Launcher / Switch Back** button (`Settings.ACTION_HOME_SETTINGS`) so users can switch to or return to their original launcher anytime without reinstalling Android.

### 2. `:feature:icons` — Aether Icons & Icon Creator
- Mixable **global + per-app** icon overrides (`IconStyleSpec`).
- Shapes: `Rounded Square`, `Squircle`, `Circle`, `Teardrop`, `Hexagon`, `Pill`.
- Styles: `Original`, `Flat`, `Glossy`, `Monochrome`, `Translucent`, `Liquid Glass`, `Gradient`.
- Interactive **Icon Creator**: primary/secondary color swatches, 12 built-in glyphs, custom 1–2 letter monogram, scale (`0.75×–1.25×`), drop shadow, and label visibility.
- **External Icon Pack Discovery**: queries installed ADW / Nova / GO compatible icon packs via `PackageManager`.

### 3. `:feature:studio` — Aether Studio (Central Theme Editor & Bridge)
- Create, live-preview, save, duplicate, rename, delete, **import JSON**, and **export/share JSON** complete `AetherThemeBundle` packages.
- Controls base color palette (all 16 themes), wallpaper preset, card & folder styles, default icon shape & style, lock-screen clock style, transparency, blur radius, Large Text, and Reduced Motion.
- Read-only **Theme Bridge `ContentProvider`** (`content://com.aether.os.theme/active`) publishes the active theme bundle so standalone **Aether Weather**, **Aether Notes**, and **Aether Flow** can sync without root.

### 4. `:feature:lock` — Aether Lock (Security-Preserving)
- Live interactive lock-screen preview + optional full-screen `LockPreviewActivity` using `setShowWhenLocked(true)`.
- Clock styles (`Stacked Minimal`, `Liquid Glass`, `Editorial`, `Compact Left`), position (`Top`, `Center`, `Bottom`), scale, bold toggle, date formats, weather bridge strip, quick ecosystem widgets, depth aura, glass intensity, wallpapers, and real Camera/Flashlight/Notes/Flow shortcuts.
- **Explicit Android API Boundary:** Ordinary third-party apps **cannot** replace Android's secure `KeyguardManager`, PIN, password, pattern, or biometric prompt, nor intercept the Power button. Aether Lock preserves native authentication 100% of the time.

## Real-Device Test Checklist
Because this cloud sandbox does not have the Android SDK or physical devices attached, execute the following after downloading `aether-os-stage2-debug-apk` from GitHub Actions:
1. Install side-by-side with **Aether Weather**, **Aether Notes**, and **Aether Flow**.
2. Press Home → select **Aether OS** as Default Home → verify pages, dock, gestures, folders, app drawer search/sort/categories, and app launches.
3. Open **Icons** → set a global style, then customize 2 individual apps differently → verify mixed styles render on Home and in the App Drawer.
4. Open **Studio** → create, save, rename, duplicate, share JSON, and re-import a theme bundle → confirm live updates across Home, Icons, and Lock.
5. Open **Lock** → test `Full Preview`, flashlight/camera shortcuts, and native Unlock → verify PIN/biometric prompt stays intact.
6. Open **Home Settings → Default Launcher / Switch Back** → confirm seamless return to original launcher.
