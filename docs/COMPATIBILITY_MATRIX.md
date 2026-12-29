# Aether OS v1.0.0 — Compatibility Matrix

Legend: **Full** = works natively without root · **Partial** = works with documented fallback or manual permission · **Restricted** = Android/OEM blocks silent automation; opens official system panel/settings · **Not Supported** = impossible for unprivileged apps without root/custom ROM.

| Feature | Android 8–11 (API 26–30) | Android 12–15 (API 31–35) | Samsung One UI (incl. Galaxy A07 3–4 GB RAM) | Xiaomi HyperOS | HONOR MagicOS |
| --- | --- | --- | --- | --- | --- |
| Aether Home Launcher (`CATEGORY_HOME`) | Full | Full | Full | Full | Full |
| Multi-Page Grid, Dock, Folders, Drawer | Full | Full | Full | Full | Full |
| Liquid Glass Live Blur (`RenderEffect`) | Partial (`FROSTED_FALLBACK`) | Full (non-low-RAM) | Partial (use **Lite** on Galaxy A07) | Partial (throttled on midrange) | Partial |
| Frosted Glass & Solid Accessible Mode | Full | Full | Full | Full | Full |
| Aether Icons & Icon Creator (Mixed Styles) | Full | Full | Full | Full | Full |
| External ADW/Nova Icon Packs | Full | Full | Full | Full | Full |
| Aether Studio (Create/Import/Export/Share) | Full | Full | Full | Full | Full |
| Theme Bridge (`content://com.aether.os.theme/active`) | Full | Full | Full | Full | Full |
| Aether Lock Ambient Preview (`showWhenLocked`) | Full (API 27+) | Full | Partial (OEM lock policies vary) | Partial (requires pop-up toggle) | Partial |
| Replace Native PIN / Biometric Keyguard | Not Supported | Not Supported | Not Supported | Not Supported | Not Supported |
| Aether Control — Volume / Brightness / Media | Full | Full | Full | Full | Full |
| Aether Control — Flashlight | Full | Full | Full | Full | Full |
| Aether Control — Wi-Fi / BT / Airplane / DND | Restricted (opens panel) | Restricted (opens panel) | Restricted (opens panel) | Restricted (opens panel) | Restricted (opens panel) |
| Aether Notifications (Local History & Grouping) | Partial (requires access) | Partial (requires access) | Partial (allow unrestricted battery) | Partial (enable Autostart) | Partial (manual app launch) |
| Background Theme Scheduling / Refresh | Full | Full | Partial (disable Sleeping Apps) | Partial (disable MIUI Saver) | Partial (Power Genius rule) |

## Low-End Hardware Guidance (3–4 GB RAM, e.g. Samsung Galaxy A07)
- Select the **Lite** performance profile during onboarding or under **Settings → Performance**.
- **Lite** disables GPU blur, reflections, refraction, and ambient backdrop animations, trims cache budgets to `≤12 MB`, lowers animation scale to `0.45×`, extends widget refresh cadence to `≥60 min`, and throttles background work.
- Enable **Reduced Motion** in **Settings → Accessibility** for maximum responsiveness during rapid drawer/page scrolling.
