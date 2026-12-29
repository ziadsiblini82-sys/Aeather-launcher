package com.aether.os.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class AetherAppCategory {
    WEATHER,
    NOTES,
    PRODUCTIVITY,
    SYSTEM
}

@Serializable
data class AetherAppRegistration(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val packageName: String,
    val deepLinkScheme: String,
    val category: AetherAppCategory,
    val capabilities: List<String>,
    val accentHex: String,
    val stageNote: String
)

@Serializable
data class AetherAppRuntimeState(
    val registration: AetherAppRegistration,
    val isInstalled: Boolean,
    val installedVersion: String? = null
)

object AetherEcosystemDefaults {
    val coreApps: List<AetherAppRegistration> = listOf(
        AetherAppRegistration(
            id = "aether_weather",
            displayName = "Aether Weather",
            subtitle = "Atmospheric forecasts & live glass cards",
            packageName = "com.aether.weather",
            deepLinkScheme = "aetherweather://home",
            category = AetherAppCategory.WEATHER,
            capabilities = listOf("ambient_backdrop", "widget_sync", "theme_tokens"),
            accentHex = "#38BDF8",
            stageNote = "Kept standalone; ready for shared theme token bridge in Stage 2."
        ),
        AetherAppRegistration(
            id = "aether_notes",
            displayName = "Aether Notes",
            subtitle = "Knowledge graph, living notes & Theme Studio",
            packageName = "com.aether.notes",
            deepLinkScheme = "aethernotes://home",
            category = AetherAppCategory.NOTES,
            capabilities = listOf("quick_capture", "share_target", "theme_studio", "widget_sync"),
            accentHex = "#A78BFA",
            stageNote = "Origin of the 16-theme Theme Studio engine unified in :core:theme."
        ),
        AetherAppRegistration(
            id = "aether_flow",
            displayName = "Aether Flow",
            subtitle = "Timeline, focus sessions & routines",
            packageName = "com.aether.flow",
            deepLinkScheme = "aetherflow://home",
            category = AetherAppCategory.PRODUCTIVITY,
            capabilities = listOf("focus_timer", "routines", "theme_studio", "widget_sync"),
            accentHex = "#2DD4BF",
            stageNote = "Standalone side-by-side install; luminance-aware onAccent carried into :core:theme."
        )
    )
}
