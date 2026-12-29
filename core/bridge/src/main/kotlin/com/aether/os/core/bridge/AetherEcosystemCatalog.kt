package com.aether.os.core.bridge

enum class AetherAppGroup(val label: String) {
    CORE("Core OS"),
    EXISTING("Existing Apps"),
    MEDIA_WEB("Media & Web"),
    PRODUCTIVITY("Productivity"),
    UTILITIES("Utilities"),
    SYSTEM("System & Security"),
    PERSONALIZATION("Personalization")
}

enum class AetherAppLifecycle {
    ACTIVE,
    SUSPENDED,
    DISABLED
}

data class AetherAppDescriptor(
    val moduleKey: String,
    val displayName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Int,
    val group: AetherAppGroup,
    val summary: String,
    val permissionsSummary: String,
    val platformNote: String,
    val optional: Boolean = true,
    val preservedLegacy: Boolean = false
)

object AetherEcosystemCatalog {
    const val ECOSYSTEM_VERSION = "3.0.0"

    val allApps: List<AetherAppDescriptor> = listOf(
        AetherAppDescriptor("aether-home", "Aether Home", "com.aether.home", "3.0.0", 300, AetherAppGroup.CORE, "Default launcher with pages, grids, dock, folders, widgets, app drawer, search & gestures.", "Installed apps query, optional wallpaper & widget bind.", "Genuine CATEGORY_HOME launcher; no root required.", optional = false),
        AetherAppDescriptor("aether-settings", "Aether Settings", "com.aether.settings", "3.0.0", 300, AetherAppGroup.CORE, "Centralized searchable settings hub detecting every installed Aether APK gracefully.", "Package visibility for com.aether.* apps only.", "Missing Aether apps are shown as Not Installed without errors.", optional = false),
        AetherAppDescriptor("aether-lock", "Aether Lock", "com.aether.lock", "3.0.0", 300, AetherAppGroup.CORE, "Lock-screen customization with clocks, typography, weather strip, depth & glass.", "Optional notification access for weather/glance cards.", "Preserves native Android Keyguard, PIN, password & biometrics."),
        AetherAppDescriptor("aether-control", "Aether Control", "com.aether.control", "3.0.0", 300, AetherAppGroup.CORE, "Customizable control-center tiles, brightness/volume sliders & media controls.", "Optional write settings & audio control.", "Does not replace protected system Quick Settings shade."),
        AetherAppDescriptor("aether-notifications", "Aether Notifications", "com.aether.notifications", "3.0.0", 300, AetherAppGroup.CORE, "Notification grouping, filtering, local history, and opt-in Aether Inbox.", "Notification Listener access (explicit user opt-in).", "Never silently reads private chats; stops capture when disabled."),
        AetherAppDescriptor("aether-files", "Aether Files", "com.aether.files", "3.0.0", 300, AetherAppGroup.UTILITIES, "Dual-pane file manager, previews, sorting, favorites, archives & storage breakdown.", "Storage Access Framework / user-selected folders.", "Uses scoped storage; no unrestricted hidden data claims."),
        AetherAppDescriptor("aether-gallery", "Aether Gallery", "com.aether.gallery", "3.0.0", 300, AetherAppGroup.MEDIA_WEB, "Albums, photo/video browsing, editing, filters, trimming, hidden albums & duplicate review.", "READ_MEDIA_IMAGES / READ_MEDIA_VIDEO.", "Duplicates are never deleted without explicit confirmation."),
        AetherAppDescriptor("aether-media", "Aether Media", "com.aether.media", "3.0.0", 300, AetherAppGroup.MEDIA_WEB, "Local music & video library, playlists, playback queue, artwork & equalizer controls.", "READ_MEDIA_AUDIO / READ_MEDIA_VIDEO.", "AudioFX equalizer depends on device hardware/HAL support."),
        AetherAppDescriptor("aether-browser", "Aether Browser", "com.aether.browser", "3.0.0", 300, AetherAppGroup.MEDIA_WEB, "Tabs, groups, bookmarks, reading list, private mode, reader view & search engine picker.", "INTERNET only.", "Tracker rules apply inside Aether Browser WebView."),
        AetherAppDescriptor("aether-reader", "Aether Reader", "com.aether.reader", "3.0.0", 300, AetherAppGroup.MEDIA_WEB, "PDF & EPUB reader with themes, typography, bookmarks, highlights & progress.", "Storage Access Framework (picked documents).", "Local rendering; no cloud upload by default."),
        AetherAppDescriptor("aether-translate", "Aether Translate", "com.aether.translate", "3.0.0", 300, AetherAppGroup.UTILITIES, "Text translation, image OCR handoff, side-by-side layout & optional offline packs.", "Optional CAMERA for OCR scans.", "Offline language packs require explicit download."),
        AetherAppDescriptor("aether-print", "Aether Print", "com.aether.print", "3.0.0", 300, AetherAppGroup.UTILITIES, "Print preview, paper size, orientation, PDF export & Android PrintManager integration.", "No special runtime permissions.", "Uses native Android PrintManager framework."),
        AetherAppDescriptor("aether-security-center", "Aether Security Center", "com.aether.securitycenter", "3.0.0", 300, AetherAppGroup.SYSTEM, "Permission overview, privacy dashboard, local data controls & security shortcuts.", "None required.", "Links to native Android Security settings; no fake AV claims."),
        AetherAppDescriptor("aether-weather", "Aether Weather", "com.aether.weather", "3.0.0", 300, AetherAppGroup.EXISTING, "Preserved weather app integrated with Aether design system & theme bridge.", "Optional location & INTERNET.", "Existing standalone codebase preserved without rewrite.", optional = false, preservedLegacy = true),
        AetherAppDescriptor("aether-notes", "Aether Notes", "com.aether.notes", "3.0.0", 300, AetherAppGroup.EXISTING, "Preserved notes app with notebooks, tags, rich text, checklists, tables & export.", "None required for local notes.", "Existing standalone codebase preserved; originated 16-theme engine.", optional = false, preservedLegacy = true),
        AetherAppDescriptor("aether-flow", "Aether Flow", "com.aether.flow", "3.0.0", 300, AetherAppGroup.EXISTING, "Preserved Aether Flow app with full theme support & luminance-aware accents.", "None required.", "Existing standalone codebase preserved without rewrite.", optional = false, preservedLegacy = true),
        AetherAppDescriptor("aether-calendar", "Aether Calendar", "com.aether.calendar", "3.0.0", 300, AetherAppGroup.PRODUCTIVITY, "Month/agenda views, events, reminders, recurring rules & optional sync.", "Optional READ_CALENDAR / WRITE_CALENDAR.", "Works offline locally if Calendar permission is declined."),
        AetherAppDescriptor("aether-tasks", "Aether Tasks", "com.aether.tasks", "3.0.0", 300, AetherAppGroup.PRODUCTIVITY, "To-do lists, categories, priorities, recurring tasks & completion tracking.", "Optional POST_NOTIFICATIONS for reminders.", "Local-first storage; zero unsolicited nudges."),
        AetherAppDescriptor("aether-focus", "Aether Focus", "com.aether.focus", "3.0.0", 300, AetherAppGroup.PRODUCTIVITY, "Manually controlled focus sessions, timers & distraction-free screens.", "Optional POST_NOTIFICATIONS.", "Zero behavioral monitoring or automatic lockouts."),
        AetherAppDescriptor("aether-calculator", "Aether Calculator", "com.aether.calculator", "3.0.0", 300, AetherAppGroup.UTILITIES, "Standard & scientific calculator with history and unit converters.", "None.", "100% offline, minimal RAM footprint."),
        AetherAppDescriptor("aether-recorder", "Aether Recorder", "com.aether.recorder", "3.0.0", 300, AetherAppGroup.UTILITIES, "User-controlled audio recording, playback, folders & export.", "RECORD_AUDIO (when recording only).", "Zero background recording without explicit user tap."),
        AetherAppDescriptor("aether-scanner", "Aether Scanner", "com.aether.scanner", "3.0.0", 300, AetherAppGroup.UTILITIES, "QR, barcode & document capture with crop and PDF/image export.", "CAMERA (when scanning only).", "Processed locally on device."),
        AetherAppDescriptor("aether-clock", "Aether Clock", "com.aether.clock", "3.0.0", 300, AetherAppGroup.UTILITIES, "Alarms, timers, stopwatch, world clocks & customizable clock faces.", "Optional POST_NOTIFICATIONS / SCHEDULE_EXACT_ALARM.", "Respects Android 12+ exact alarm user permission."),
        AetherAppDescriptor("aether-connect", "Aether Connect", "com.aether.connect", "3.0.0", 300, AetherAppGroup.SYSTEM, "Nearby device pairing, file/theme transfers, clipboard sync & tablet continuity.", "Optional Nearby Devices / Bluetooth / Wi-Fi.", "All transfers require explicit user approval."),
        AetherAppDescriptor("aether-studio", "Aether Studio", "com.aether.studio", "3.0.0", 300, AetherAppGroup.PERSONALIZATION, "Central theme editor, icon creator, icon packs, wallpapers, blur & ThemeProvider.", "None required for local editing.", "Publishes themes via content://com.aether.studio.theme/active.", optional = false),
        AetherAppDescriptor("aether-device-center", "Aether Device Center", "com.aether.devicecenter", "3.0.0", 300, AetherAppGroup.SYSTEM, "Real storage, RAM, battery, network & CPU info with manual scan & graphs.", "None required for baseline stats.", "Continuous monitoring OFF by default; no fake boosters."),
        AetherAppDescriptor("aether-automation-studio", "Aether Automation Studio", "com.aether.automationstudio", "3.0.0", 300, AetherAppGroup.PRODUCTIVITY, "Explicit user-authored trigger/condition/action rules for Aether settings.", "Depends on chosen actions.", "Never acts outside explicit user-configured rules."),
        AetherAppDescriptor("aether-vault", "Aether Vault", "com.aether.vault", "3.0.0", 300, AetherAppGroup.SYSTEM, "Protected local vault for user-selected private files with authentication.", "Optional BiometricPrompt.", "Uses Android Keystore where hardware-backed."),
        AetherAppDescriptor("aether-backup", "Aether Backup", "com.aether.backup", "3.0.0", 300, AetherAppGroup.SYSTEM, "Export/restore compatible Aether settings, themes & launcher layouts.", "Storage Access Framework.", "Cannot access protected third-party Android app data."),
        AetherAppDescriptor("aether-sync", "Aether Sync", "com.aether.sync", "3.0.0", 300, AetherAppGroup.SYSTEM, "User-authorized configuration sync across devices with transparent network state.", "INTERNET (when explicitly enabled).", "Disabled by default until paired."),
        AetherAppDescriptor("aether-ambient", "Aether Ambient", "com.aether.ambient", "3.0.0", 300, AetherAppGroup.PERSONALIZATION, "Customizable ambient clocks, charging screens & subtle visual effects.", "None required.", "Does not replace protected OEM Always-On Display."),
        AetherAppDescriptor("aether-shelf", "Aether Shelf", "com.aether.shelf", "3.0.0", 300, AetherAppGroup.PERSONALIZATION, "Quick-access panel for pinned apps, shortcuts, notes & supported widgets.", "None required.", "On-demand overlay only; no intrusive edge popups."),
        AetherAppDescriptor("aether-search", "Aether Search", "com.aether.search", "3.0.0", 300, AetherAppGroup.UTILITIES, "Unified search across installed apps, settings, files & selected web engines.", "Optional Contacts/Files when toggled.", "Zero background indexing unless enabled."),
        AetherAppDescriptor("aether-live-capsule", "Aether Live Capsule", "com.aether.livecapsule", "3.0.0", 300, AetherAppGroup.PERSONALIZATION, "Compact pill showing ongoing media, timers & permitted live activities.", "Optional Notification access.", "Falls back cleanly when overlay/listener not granted."),
        AetherAppDescriptor("aether-widgets-studio", "Aether Widgets Studio", "com.aether.widgetsstudio", "3.0.0", 300, AetherAppGroup.PERSONALIZATION, "Create, preview, customize & save widgets using standard AppWidget APIs.", "None required.", "Uses native Android AppWidgetManager."),
        AetherAppDescriptor("aether-canvas", "Aether Canvas", "com.aether.canvas", "3.0.0", 300, AetherAppGroup.PRODUCTIVITY, "Freeform spatial board for notes, photos, documents, widgets & shortcuts.", "Storage Access Framework.", "Lightweight hardware-accelerated Compose canvas."),
        AetherAppDescriptor("aether-profiles", "Aether Profiles", "com.aether.profiles", "3.0.0", 300, AetherAppGroup.PERSONALIZATION, "Manually switch between complete Aether environments (Work, Minimal, Focus).", "None required.", "No automatic location/behavior-based switching."),
        AetherAppDescriptor("aether-time-machine", "Aether Time Machine", "com.aether.timemachine", "3.0.0", 300, AetherAppGroup.SYSTEM, "Save, compare & restore lightweight Aether configuration snapshots.", "None required.", "Stores JSON diffs only; avoids duplicating media."),
        AetherAppDescriptor("aether-companion", "Aether Companion", "com.aether.companion", "3.0.0", 300, AetherAppGroup.SYSTEM, "Tablet & large-screen adaptive layouts and continuity companion.", "None required.", "Uses WindowSizeClass / responsive Compose grids."),
        AetherAppDescriptor("aether-diagnostics", "Aether Diagnostics", "com.aether.diagnostics", "3.0.0", 300, AetherAppGroup.SYSTEM, "User-initiated performance reports, frame pacing & error log viewer.", "None required.", "Zero background telemetry or automatic uploads."),
        AetherAppDescriptor("aether-accessibility-studio", "Aether Accessibility Studio", "com.aether.accessibilitystudio", "3.0.0", 300, AetherAppGroup.PERSONALIZATION, "High-contrast palettes, text scaling, reduced motion & simplified layouts.", "None required.", "Works alongside TalkBack & system font scale."),
        AetherAppDescriptor("aether-developer-mode", "Aether Developer Mode", "com.aether.developermode", "3.0.0", 300, AetherAppGroup.SYSTEM, "Advanced Aether flags, theme bridge inspector & module diagnostics.", "None required.", "Does not bypass Android OS security or SELinux."),
        AetherAppDescriptor("aether-recovery", "Aether Recovery", "com.aether.recovery", "3.0.0", 300, AetherAppGroup.SYSTEM, "Safe recovery utility for resetting Aether configs & troubleshooting apps.", "None required.", "Aether-only recovery; never touches system partitions."),
        AetherAppDescriptor("aether-personalization-lab", "Aether Personalization Lab", "com.aether.personalizationlab", "3.0.0", 300, AetherAppGroup.PERSONALIZATION, "Folder styles, drawer layouts, notification cards, spacing, glass & sound lab.", "None required.", "All experiments exportable to Aether Studio."),
        AetherAppDescriptor("aether-share", "Aether Share", "com.aether.share", "3.0.0", 300, AetherAppGroup.UTILITIES, "Consistent share sheet, favorite destinations & user-controlled sharing rules.", "None required.", "Uses standard Android ACTION_SEND intents.")
    )

    fun findByKey(moduleKey: String): AetherAppDescriptor? =
        allApps.firstOrNull { it.moduleKey == moduleKey }

    fun findByPackage(packageName: String): AetherAppDescriptor? =
        allApps.firstOrNull { it.packageName == packageName }
}
