package com.aether.os.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class AppearanceMode {
    MANUAL,
    SYSTEM_DEFAULT,
    SCHEDULED,
    AMOLED
}

@Serializable
enum class GlassRenderMode {
    AUTO,
    LIQUID_BLUR,
    FROSTED_FALLBACK,
    SOLID_ACCESSIBLE
}

@Serializable
enum class AetherCardStyle {
    LIQUID_GLASS,
    FROSTED,
    SOLID,
    OUTLINED,
    ELEVATED
}

@Serializable
data class AetherGlassConfig(
    val effectsEnabled: Boolean = true,
    val renderMode: GlassRenderMode = GlassRenderMode.AUTO,
    val transparency: Float = 0.22f,
    val blurRadiusDp: Float = 24f,
    val refractionIntensity: Float = 0.45f,
    val reflectionStrength: Float = 0.50f,
    val depthElevationDp: Float = 16f,
    val cornerRadiusDp: Float = 24f,
    val disableOnBatterySaver: Boolean = true,
    val disableOnHighContrast: Boolean = true
) {
    fun clamped(): AetherGlassConfig = copy(
        transparency = transparency.coerceIn(0.05f, 0.90f),
        blurRadiusDp = blurRadiusDp.coerceIn(0f, 48f),
        refractionIntensity = refractionIntensity.coerceIn(0f, 1f),
        reflectionStrength = reflectionStrength.coerceIn(0f, 1f),
        depthElevationDp = depthElevationDp.coerceIn(0f, 32f),
        cornerRadiusDp = cornerRadiusDp.coerceIn(8f, 36f)
    )

    fun resolveEffectiveMode(
        sdkInt: Int,
        isBatterySaverActive: Boolean,
        isHighContrastActive: Boolean,
        supportsRenderEffectBlur: Boolean
    ): GlassRenderMode {
        if (!effectsEnabled) return GlassRenderMode.SOLID_ACCESSIBLE
        if (disableOnHighContrast && isHighContrastActive) return GlassRenderMode.SOLID_ACCESSIBLE
        if (disableOnBatterySaver && isBatterySaverActive) return GlassRenderMode.FROSTED_FALLBACK

        return when (renderMode) {
            GlassRenderMode.SOLID_ACCESSIBLE -> GlassRenderMode.SOLID_ACCESSIBLE
            GlassRenderMode.FROSTED_FALLBACK -> GlassRenderMode.FROSTED_FALLBACK
            GlassRenderMode.LIQUID_BLUR -> {
                if (sdkInt >= 31 && supportsRenderEffectBlur) GlassRenderMode.LIQUID_BLUR
                else GlassRenderMode.FROSTED_FALLBACK
            }
            GlassRenderMode.AUTO -> {
                if (sdkInt >= 31 && supportsRenderEffectBlur) GlassRenderMode.LIQUID_BLUR
                else GlassRenderMode.FROSTED_FALLBACK
            }
        }
    }
}

@Serializable
data class AetherThemeSettings(
    val activeThemeId: String = "midnight",
    val appearanceMode: AppearanceMode = AppearanceMode.MANUAL,
    val dayThemeId: String = "arctic",
    val nightThemeId: String = "midnight",
    val dayStartHour: Int = 7,
    val nightStartHour: Int = 19,
    val cardStyle: AetherCardStyle = AetherCardStyle.LIQUID_GLASS,
    val visualIntensity: Float = 0.85f,
    val interfaceContrast: Float = 1.0f,
    val largeText: Boolean = false,
    val highContrast: Boolean = false,
    val reducedMotion: Boolean = false,
    val activeProfileId: String? = null
) {
    fun clamped(): AetherThemeSettings = copy(
        dayStartHour = dayStartHour.coerceIn(0, 23),
        nightStartHour = nightStartHour.coerceIn(0, 23),
        visualIntensity = visualIntensity.coerceIn(0.2f, 1.0f),
        interfaceContrast = interfaceContrast.coerceIn(0.8f, 1.4f)
    )
}

@Serializable
data class AetherSettings(
    val schemaVersion: Int = 6,
    val onboardingCompleted: Boolean = false,
    val theme: AetherThemeSettings = AetherThemeSettings(),
    val glass: AetherGlassConfig = AetherGlassConfig(),
    val home: AetherHomeConfig = AetherHomeConfig(),
    val icons: AetherIconsConfig = AetherIconsConfig(),
    val studio: AetherStudioConfig = AetherStudioConfig(),
    val lock: AetherLockConfig = AetherLockConfig(),
    val engine: AetherEngineConfig = AetherEngineConfig(),
    val control: AetherControlConfig = AetherControlConfig(),
    val notifications: AetherNotificationConfig = AetherNotificationConfig(),
    val modules: AetherModulesConfig = AetherModulesConfig(),
    val inbox: AetherInboxConfig = AetherInboxConfig(),
    val deviceCenter: AetherDeviceCenterConfig = AetherDeviceCenterConfig(),
    val hapticsEnabled: Boolean = true,
    val performanceMonitoringEnabled: Boolean = true,
    val ambientBackdropEnabled: Boolean = true
) {
    fun clamped(): AetherSettings = copy(
        theme = theme.clamped(),
        glass = glass.clamped(),
        home = home.clamped(),
        icons = icons.clamped(),
        lock = lock.clamped(),
        engine = engine.clamped(),
        control = control.clamped(),
        notifications = notifications.clamped(),
        modules = modules.clamped()
    )
}
