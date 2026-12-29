package com.aether.os.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class AetherModuleCategory(val label: String) {
    EXPERIENCE("Experience"),
    PRODUCTIVITY("Productivity"),
    DATA_SECURITY("Data & Security"),
    CONNECTIVITY("Connectivity"),
    SYSTEM("System")
}

@Serializable
enum class ModuleResourceImpact(val label: String, val estimatedRamMb: Int) {
    MINIMAL("Minimal", 2),
    LOW("Low", 6),
    MODERATE("Moderate", 14),
    HIGH("High", 28)
}

@Serializable
enum class AetherModuleId {
    AMBIENT,
    SEARCH,
    SHELF,
    AUTOMATION_STUDIO,
    APP_PROFILES,
    CALENDAR,
    TASKS,
    FOCUS,
    VAULT,
    BACKUP,
    SYNC,
    COMPANION,
    CONNECT,
    LIVE_CAPSULE,
    TRANSITIONS,
    SOUNDS,
    HAPTICS,
    EDGE_LIGHTING,
    WIDGETS_STUDIO,
    DIAGNOSTICS,
    ACCESSIBILITY_STUDIO,
    DEVELOPER_MODE,
    RECOVERY,
    INBOX,
    DEVICE_CENTER
}

data class AetherModuleDefinition(
    val id: AetherModuleId,
    val name: String,
    val summary: String,
    val category: AetherModuleCategory,
    val resourceImpact: ModuleResourceImpact,
    val defaultEnabled: Boolean,
    val permissionsInfo: String,
    val limitationNote: String,
    val dependencies: List<AetherModuleId> = emptyList(),
    val keywords: String = ""
)

@Serializable
data class AetherModuleState(
    val enabled: Boolean,
    val intensity: Float = 0.7f,
    val autoStart: Boolean = false,
    val styleVariant: String = "Default",
    val syncIntervalMinutes: Int = 30,
    val privacyLocked: Boolean = false,
    val lifecycleMode: ModuleLifecycleMode = if (enabled) ModuleLifecycleMode.ACTIVE else ModuleLifecycleMode.DISABLED
) {
    fun clamped(): AetherModuleState = copy(
        intensity = intensity.coerceIn(0f, 1f),
        syncIntervalMinutes = syncIntervalMinutes.coerceIn(5, 180)
    )
}

@Serializable
data class AetherModulesConfig(
    val states: Map<AetherModuleId, AetherModuleState> = AetherModuleCatalog.defaultStates()
) {
    fun stateOf(id: AetherModuleId): AetherModuleState =
        (states[id] ?: AetherModuleState(enabled = AetherModuleCatalog.find(id).defaultEnabled)).clamped()

    fun isEnabled(id: AetherModuleId): Boolean = stateOf(id).enabled

    fun activeCount(): Int = AetherModuleId.entries.count { isEnabled(it) }

    fun estimatedRamMb(): Int =
        AetherModuleId.entries.filter { isEnabled(it) }.sumOf { AetherModuleCatalog.find(it).resourceImpact.estimatedRamMb }

    fun dependentsOf(id: AetherModuleId): List<AetherModuleDefinition> =
        AetherModuleCatalog.all.filter { def -> isEnabled(def.id) && def.dependencies.contains(id) }

    fun lifecycleOf(id: AetherModuleId): ModuleLifecycleMode {
        val st = stateOf(id)
        return if (!st.enabled) ModuleLifecycleMode.DISABLED else st.lifecycleMode
    }

    fun isActivelyRunning(id: AetherModuleId): Boolean =
        lifecycleOf(id) == ModuleLifecycleMode.ACTIVE

    fun withLifecycle(id: AetherModuleId, mode: ModuleLifecycleMode): AetherModulesConfig {
        val current = stateOf(id)
        return copy(
            states = states + (id to current.copy(
                enabled = mode != ModuleLifecycleMode.DISABLED,
                lifecycleMode = mode
            ))
        )
    }

    fun withEnabled(id: AetherModuleId, enabled: Boolean): AetherModulesConfig =
        withLifecycle(id, if (enabled) ModuleLifecycleMode.ACTIVE else ModuleLifecycleMode.DISABLED)

    fun updateState(id: AetherModuleId, transform: (AetherModuleState) -> AetherModuleState): AetherModulesConfig =
        copy(states = states + (id to transform(stateOf(id)).clamped()))

    fun enableAll(): AetherModulesConfig =
        copy(states = AetherModuleId.entries.associateWith { stateOf(it).copy(enabled = true) })

    fun disableAllOptional(): AetherModulesConfig =
        copy(states = AetherModuleId.entries.associateWith { stateOf(it).copy(enabled = false) })

    fun restoreDefaultsPreservingData(): AetherModulesConfig =
        copy(
            states = AetherModuleId.entries.associateWith { id ->
                val def = AetherModuleCatalog.find(id)
                val existing = stateOf(id)
                existing.copy(
                    enabled = def.defaultEnabled,
                    intensity = 0.7f,
                    autoStart = false,
                    syncIntervalMinutes = 30
                )
            }
        )

    fun clamped(): AetherModulesConfig =
        copy(states = states.mapValues { it.value.clamped() })
}

object AetherModuleCatalog {
    val all: List<AetherModuleDefinition> = listOf(
        AetherModuleDefinition(
            AetherModuleId.AMBIENT, "Aether Ambient",
            "Atmospheric drifting backdrop orbs & glass depth lighting.",
            AetherModuleCategory.EXPERIENCE, ModuleResourceImpact.MODERATE, true,
            "No permissions required.",
            "Automatically paused on Lite profile, battery saver, or when app is backgrounded.",
            keywords = "orbs glow backdrop atmosphere"
        ),
        AetherModuleDefinition(
            AetherModuleId.LIVE_CAPSULE, "Aether Live Capsule",
            "Floating pill status capsule for focus timers, notices & quick context.",
            AetherModuleCategory.EXPERIENCE, ModuleResourceImpact.LOW, true,
            "Optional Notification Access for live third-party status.",
            "Renders inside Aether OS surfaces; system-wide status bar overlay requires explicit user permission.",
            keywords = "island pill dynamic capsule status"
        ),
        AetherModuleDefinition(
            AetherModuleId.TRANSITIONS, "Aether Transitions",
            "Fluid spring screen transitions and shared-element pacing.",
            AetherModuleCategory.EXPERIENCE, ModuleResourceImpact.LOW, true,
            "No permissions required.",
            "Respects system Reduce Animations and Aether Reduced Motion settings.",
            keywords = "motion animation spring curve"
        ),
        AetherModuleDefinition(
            AetherModuleId.EDGE_LIGHTING, "Aether Edge Lighting",
            "Subtle glowing border aura for ambient accent feedback.",
            AetherModuleCategory.EXPERIENCE, ModuleResourceImpact.MODERATE, false,
            "No permissions inside Aether; cross-app border requires overlay permission.",
            "Disabling stops edge-lighting rendering completely and frees GPU passes.",
            keywords = "glow border edge light"
        ),
        AetherModuleDefinition(
            AetherModuleId.WIDGETS_STUDIO, "Aether Widgets Studio",
            "Design & configure glass glance cards and pinned AppWidget styling.",
            AetherModuleCategory.EXPERIENCE, ModuleResourceImpact.LOW, true,
            "Standard Android AppWidget host binding.",
            "Third-party widget refresh rates are managed by their own provider apps.",
            keywords = "widget card glance clock"
        ),
        AetherModuleDefinition(
            AetherModuleId.SOUNDS, "Aether Sounds",
            "Subtle UI acoustic cues & focus ambience presets.",
            AetherModuleCategory.EXPERIENCE, ModuleResourceImpact.MINIMAL, false,
            "No special permissions required.",
            "Respects Android Do Not Disturb and ringer silent mode.",
            keywords = "audio chime sound ambience"
        ),
        AetherModuleDefinition(
            AetherModuleId.HAPTICS, "Aether Haptics",
            "Crisp tactile feedback on buttons, sliders, and gestures.",
            AetherModuleCategory.EXPERIENCE, ModuleResourceImpact.MINIMAL, true,
            "Standard haptic feedback API.",
            "Intensity varies by device linear-resonant vs eccentric vibration motor.",
            keywords = "vibration tactile buzz"
        ),
        AetherModuleDefinition(
            AetherModuleId.SEARCH, "Aether Search",
            "Universal in-app search across apps, settings, modules & themes.",
            AetherModuleCategory.PRODUCTIVITY, ModuleResourceImpact.LOW, true,
            "Uses existing PackageManager visibility only.",
            "Does not index private third-party app databases.",
            keywords = "find spotlight universal search"
        ),
        AetherModuleDefinition(
            AetherModuleId.SHELF, "Aether Shelf",
            "Pinned quick-access card deck for tools, notes & shortcuts.",
            AetherModuleCategory.PRODUCTIVITY, ModuleResourceImpact.LOW, true,
            "No special permissions required.",
            "Disabling frees Shelf state listeners while preserving pinned items.",
            keywords = "deck cards shortcuts shelf"
        ),
        AetherModuleDefinition(
            AetherModuleId.CALENDAR, "Aether Calendar",
            "Lightweight agenda summary and day schedule cards.",
            AetherModuleCategory.PRODUCTIVITY, ModuleResourceImpact.LOW, false,
            "Optional Read Calendar permission for system events.",
            "Operates locally with sample/internal agenda when system calendar access is denied.",
            keywords = "events schedule agenda"
        ),
        AetherModuleDefinition(
            AetherModuleId.TASKS, "Aether Tasks",
            "Quick daily task checklists synced with Focus sessions.",
            AetherModuleCategory.PRODUCTIVITY, ModuleResourceImpact.MINIMAL, true,
            "No special permissions required.",
            "All tasks stored locally on-device unless Aether Sync is configured.",
            keywords = "todo checklist reminder"
        ),
        AetherModuleDefinition(
            AetherModuleId.FOCUS, "Aether Focus",
            "Distraction-free focus timer sessions paired with Live Capsule.",
            AetherModuleCategory.PRODUCTIVITY, ModuleResourceImpact.LOW, true,
            "Optional Notifications / DND settings link.",
            "Cannot force-kill third-party apps without root; uses soft focus guidance.",
            dependencies = listOf(AetherModuleId.TASKS),
            keywords = "pomodoro timer deep work"
        ),
        AetherModuleDefinition(
            AetherModuleId.APP_PROFILES, "Aether App Profiles",
            "Per-app visual intensity, icon style & motion profile presets.",
            AetherModuleCategory.PRODUCTIVITY, ModuleResourceImpact.MINIMAL, false,
            "No special permissions required.",
            "Applies within Aether Home & ecosystem surfaces without modifying third-party APKs.",
            keywords = "per-app preset profile"
        ),
        AetherModuleDefinition(
            AetherModuleId.AUTOMATION_STUDIO, "Aether Automation Studio",
            "Rule-based local routines (e.g., Lite mode on low battery, evening theme).",
            AetherModuleCategory.PRODUCTIVITY, ModuleResourceImpact.MODERATE, false,
            "Optional Exact Alarms & unrestricted battery for precise schedules.",
            "Subject to One UI / HyperOS / MagicOS background power rules.",
            dependencies = listOf(AetherModuleId.FOCUS),
            keywords = "routine automation trigger rule"
        ),
        AetherModuleDefinition(
            AetherModuleId.VAULT, "Aether Vault",
            "Private on-device stash for hidden items, notes & exported keys.",
            AetherModuleCategory.DATA_SECURITY, ModuleResourceImpact.LOW, false,
            "Optional BiometricPrompt authentication.",
            "Uses app-internal private storage; never replaces Android secure lock screen.",
            keywords = "private lock encrypted stash"
        ),
        AetherModuleDefinition(
            AetherModuleId.BACKUP, "Aether Backup",
            "Full JSON export/import of settings, themes, folders & module prefs.",
            AetherModuleCategory.DATA_SECURITY, ModuleResourceImpact.MINIMAL, true,
            "Uses Android Storage Access Framework / Share sheet.",
            "Stores zero data in the cloud unless user chooses a cloud folder.",
            keywords = "export import snapshot"
        ),
        AetherModuleDefinition(
            AetherModuleId.SYNC, "Aether Sync",
            "Local/manual sync envelope for keeping Aether devices aligned.",
            AetherModuleCategory.DATA_SECURITY, ModuleResourceImpact.MODERATE, false,
            "No background network traffic when disabled.",
            "Requires Aether Backup format; cloud endpoint is user-supplied.",
            dependencies = listOf(AetherModuleId.BACKUP),
            keywords = "sync cloud devices"
        ),
        AetherModuleDefinition(
            AetherModuleId.RECOVERY, "Aether Recovery",
            "One-tap safe-mode reset of optional modules & UI glitches without wiping data.",
            AetherModuleCategory.DATA_SECURITY, ModuleResourceImpact.MINIMAL, true,
            "No special permissions required.",
            "Recovers Aether OS configuration only; never touches Android system partitions.",
            keywords = "safe mode repair reset"
        ),
        AetherModuleDefinition(
            AetherModuleId.COMPANION, "Aether Companion",
            "Contextual tips, battery hints & Galaxy A07 / low-RAM tuning suggestions.",
            AetherModuleCategory.CONNECTIVITY, ModuleResourceImpact.LOW, true,
            "No special permissions required.",
            "Runs strictly on-device with zero external AI/cloud calls.",
            keywords = "assistant tips helper"
        ),
        AetherModuleDefinition(
            AetherModuleId.CONNECT, "Aether Connect",
            "Local device handoff readiness & Theme Bridge status monitor.",
            AetherModuleCategory.CONNECTIVITY, ModuleResourceImpact.LOW, false,
            "Optional Nearby/Wi-Fi settings shortcuts.",
            "Zero active radio scanning while disabled.",
            keywords = "handoff bridge share nearby"
        ),
        AetherModuleDefinition(
            AetherModuleId.DIAGNOSTICS, "Aether Diagnostics",
            "Live frame-time, RAM, error ring buffer & OEM capability inspector.",
            AetherModuleCategory.SYSTEM, ModuleResourceImpact.LOW, true,
            "No special permissions required.",
            "Choreographer frame sampling pauses immediately when disabled or backgrounded.",
            keywords = "fps jank memory debug stats"
        ),
        AetherModuleDefinition(
            AetherModuleId.ACCESSIBILITY_STUDIO, "Aether Accessibility Studio",
            "Centralized Large Text, High Contrast, Reduced Motion & focus helpers.",
            AetherModuleCategory.SYSTEM, ModuleResourceImpact.MINIMAL, true,
            "No special permissions required.",
            "Works alongside Android TalkBack and system display scaling.",
            keywords = "a11y contrast text talkback"
        ),
        AetherModuleDefinition(
            AetherModuleId.DEVELOPER_MODE, "Aether Developer Mode",
            "Advanced runtime flags, cache stats, module graph & JSON inspector.",
            AetherModuleCategory.SYSTEM, ModuleResourceImpact.MINIMAL, false,
            "No special permissions required.",
            "Exposes internal Aether diagnostics only — does not unlock Android bootloader/ADB.",
            keywords = "dev debug flags json"
        ),
        AetherModuleDefinition(
            AetherModuleId.INBOX, "Aether Inbox",
            "User-selected notifications, reminders & saved messages in one calm inbox.",
            AetherModuleCategory.PRODUCTIVITY, ModuleResourceImpact.LOW, false,
            "Explicit opt-in Notification Access required for notifications; zero private chat scraping.",
            "Suspending or disabling stops notification listener capture immediately while keeping saved items.",
            keywords = "inbox notifications reminders saved messages archive"
        ),
        AetherModuleDefinition(
            AetherModuleId.DEVICE_CENTER, "Aether Device Center",
            "On-demand device info, storage breakdown, battery, RAM, network & diagnostics.",
            AetherModuleCategory.SYSTEM, ModuleResourceImpact.MINIMAL, true,
            "Standard Android read-only APIs; no background optimization or app-killing permissions.",
            "Continuous monitoring is OFF by default. CPU clock & GPU load are restricted by Android on non-root devices.",
            keywords = "storage battery ram cpu gpu network diagnostics scan"
        )
    )

    fun find(id: AetherModuleId): AetherModuleDefinition =
        all.firstOrNull { it.id == id } ?: all.first()

    fun defaultStates(): Map<AetherModuleId, AetherModuleState> =
        all.associate { def ->
            def.id to AetherModuleState(enabled = def.defaultEnabled)
        }
}
