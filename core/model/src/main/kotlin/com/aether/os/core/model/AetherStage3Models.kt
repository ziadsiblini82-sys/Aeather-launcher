package com.aether.os.core.model

import kotlinx.serialization.Serializable

// -------------------- AETHER ENGINE --------------------

@Serializable
enum class PerformanceProfile {
    LITE,
    BALANCED,
    ULTRA
}

@Serializable
data class AetherEngineConfig(
    val profile: PerformanceProfile = PerformanceProfile.BALANCED,
    val allowLiveBlur: Boolean = true,
    val allowReflections: Boolean = true,
    val allowRefraction: Boolean = true,
    val allowAmbientBackdrop: Boolean = true,
    val allowRichAnimations: Boolean = true,
    val widgetRefreshIntervalMinutes: Int = 30,
    val maxCacheSizeMb: Int = 32,
    val throttleInBackground: Boolean = true
) {
    fun clamped(): AetherEngineConfig = copy(
        widgetRefreshIntervalMinutes = widgetRefreshIntervalMinutes.coerceIn(5, 180),
        maxCacheSizeMb = maxCacheSizeMb.coerceIn(4, 128)
    )
}

@Serializable
data class AetherEngineRuntimeBudget(
    val profile: PerformanceProfile,
    val effectiveGlassMode: GlassRenderMode,
    val effectiveBlurRadiusDp: Float,
    val effectiveReflectionStrength: Float,
    val effectiveRefractionIntensity: Float,
    val ambientAnimationEnabled: Boolean,
    val animationScale: Float,
    val widgetRefreshMinutes: Int,
    val cacheBudgetMb: Int,
    val lazyLoadPrefetchCount: Int,
    val backgroundWorkAllowed: Boolean
)

// -------------------- AETHER CONTROL --------------------

@Serializable
enum class ControlTileType(val label: String, val isSystemProtected: Boolean) {
    WIFI("Wi-Fi", true),
    BLUETOOTH("Bluetooth", true),
    AIRPLANE("Airplane", true),
    DND("Do Not Disturb", true),
    BATTERY_SAVER("Battery Saver", true),
    ROTATE("Auto-Rotate", true),
    FLASHLIGHT("Flashlight", false),
    AETHER_STUDIO("Studio", false),
    AETHER_NOTES("Notes", false),
    AETHER_FLOW("Flow", false),
    AETHER_WEATHER("Weather", false),
    LOCK_PREVIEW("Lock", false),
    SETTINGS("Settings", false)
}

@Serializable
data class AetherControlConfig(
    val columns: Int = 3,
    val showBrightnessSlider: Boolean = true,
    val showVolumeSlider: Boolean = true,
    val showMediaCard: Boolean = true,
    val expandSystemSection: Boolean = true,
    val expandEcosystemSection: Boolean = true,
    val enabledTiles: List<ControlTileType> = ControlTileType.entries.toList()
) {
    fun clamped(): AetherControlConfig = copy(
        columns = columns.coerceIn(2, 4),
        enabledTiles = enabledTiles.distinct()
    )
}

// -------------------- AETHER NOTIFICATIONS --------------------

@Serializable
enum class AetherNotificationStyle {
    GLASS_BANNER,
    COMPACT_PILL,
    GROUPED_STACK,
    MINIMAL
}

@Serializable
data class NotificationHistoryEntry(
    val key: String,
    val packageName: String,
    val appLabel: String,
    val title: String,
    val text: String,
    val postedAtMs: Long,
    val isOngoing: Boolean = false
)

@Serializable
data class AetherNotificationConfig(
    val presentationStyle: AetherNotificationStyle = AetherNotificationStyle.GLASS_BANNER,
    val groupByApp: Boolean = true,
    val hideSensitivePreviews: Boolean = false,
    val keepLocalHistory: Boolean = true,
    val maxHistoryItems: Int = 60,
    val prioritizeEcosystemApps: Boolean = true,
    val mutedPackages: Set<String> = emptySet()
) {
    fun clamped(): AetherNotificationConfig = copy(
        maxHistoryItems = maxHistoryItems.coerceIn(10, 200)
    )
}

// -------------------- ABOUT AETHER --------------------

object AetherAboutInfo {
    const val APP_NAME = "Aether OS"
    const val VERSION_NAME = "2.1.0"
    const val BUILD_NUMBER = 7
    const val RELEASE_CHANNEL = "Inbox & Device Center (v2.1.0)"
    const val REPO_URL = "https://github.com/aether-os/aether-os"
    const val ISSUES_URL = "https://github.com/aether-os/aether-os/issues"

    val changelog: List<Pair<String, String>> = listOf(
        "Stage 3" to "Integrated Aether Settings (14 searchable categories), Aether Control, Aether Notifications, Aether Engine (Lite / Balanced / Ultra), About Aether, and Ecosystem Theme Bridge.",
        "Stage 2" to "Added Aether Home launcher (CATEGORY_HOME), Aether Icons & Icon Creator, Aether Studio Theme Bundle Editor, and Aether Lock.",
        "Stage 1" to "Established modular architecture, 16-theme engine, Liquid/Frosted Glass system, DataStore persistence, permissions, error buffer, and frame-time monitoring."
    )

    val credits: List<String> = listOf(
        "Aether Core Architecture & Design Language",
        "Aether Weather, Aether Notes & Aether Flow standalone ecosystems",
        "Material Design 3 & Jetpack Compose Open Source Teams"
    )

    val licenses: List<Pair<String, String>> = listOf(
        "Kotlin & Coroutines" to "Apache License 2.0",
        "AndroidX / Jetpack Compose / DataStore" to "Apache License 2.0",
        "kotlinx.serialization" to "Apache License 2.0",
        "Material Icons Extended" to "Apache License 2.0",
        "JUnit 4" to "Eclipse Public License 1.0"
    )
}
