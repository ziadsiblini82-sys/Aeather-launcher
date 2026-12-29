package com.aether.os.core.system

import com.aether.os.core.model.AetherEngineConfig
import com.aether.os.core.model.AetherEngineRuntimeBudget
import com.aether.os.core.model.AetherGlassConfig
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.model.GlassRenderMode
import com.aether.os.core.model.PerformanceProfile
import com.aether.os.core.model.PlatformCapabilitiesSnapshot

/**
 * Aether Engine translates the active PerformanceProfile (Lite, Balanced, Ultra)
 * and individual effect toggles into concrete runtime rendering, caching,
 * animation, widget refresh, and background throttling budgets.
 */
object AetherEngine {

    fun computeBudget(
        settings: AetherSettings,
        capabilities: PlatformCapabilitiesSnapshot,
        isInForeground: Boolean
    ): AetherEngineRuntimeBudget {
        val engine: AetherEngineConfig = settings.engine.clamped()
        val glass: AetherGlassConfig = settings.glass.clamped()

        val rawGlassMode = glass.resolveEffectiveMode(
            sdkInt = capabilities.sdkInt,
            isBatterySaverActive = capabilities.isBatterySaverActive,
            isHighContrastActive = settings.theme.highContrast,
            supportsRenderEffectBlur = capabilities.supportsRenderEffectBlur
        )

        val backgroundAllowed = isInForeground || !engine.throttleInBackground

        return when (engine.profile) {
            PerformanceProfile.LITE -> AetherEngineRuntimeBudget(
                profile = PerformanceProfile.LITE,
                effectiveGlassMode = if (glass.effectsEnabled && !settings.theme.highContrast) {
                    GlassRenderMode.SOLID_ACCESSIBLE
                } else rawGlassMode,
                effectiveBlurRadiusDp = 0f,
                effectiveReflectionStrength = 0f,
                effectiveRefractionIntensity = 0f,
                ambientAnimationEnabled = false,
                animationScale = if (settings.theme.reducedMotion) 0f else 0.45f,
                widgetRefreshMinutes = maxOf(engine.widgetRefreshIntervalMinutes, 60),
                cacheBudgetMb = minOf(engine.maxCacheSizeMb, 12),
                lazyLoadPrefetchCount = 1,
                backgroundWorkAllowed = false
            )

            PerformanceProfile.BALANCED -> {
                val blurEnabled = engine.allowLiveBlur && rawGlassMode == GlassRenderMode.LIQUID_BLUR
                AetherEngineRuntimeBudget(
                    profile = PerformanceProfile.BALANCED,
                    effectiveGlassMode = when {
                        rawGlassMode == GlassRenderMode.SOLID_ACCESSIBLE -> GlassRenderMode.SOLID_ACCESSIBLE
                        blurEnabled -> GlassRenderMode.LIQUID_BLUR
                        else -> GlassRenderMode.FROSTED_FALLBACK
                    },
                    effectiveBlurRadiusDp = if (blurEnabled) minOf(glass.blurRadiusDp, 14f) else 0f,
                    effectiveReflectionStrength = if (engine.allowReflections) minOf(glass.reflectionStrength, 0.38f) else 0f,
                    effectiveRefractionIntensity = if (engine.allowRefraction) minOf(glass.refractionIntensity, 0.35f) else 0f,
                    ambientAnimationEnabled = engine.allowAmbientBackdrop &&
                        settings.ambientBackdropEnabled &&
                        !settings.theme.reducedMotion &&
                        !capabilities.isBatterySaverActive &&
                        isInForeground,
                    animationScale = if (!engine.allowRichAnimations || settings.theme.reducedMotion) 0.5f else 0.85f,
                    widgetRefreshMinutes = engine.widgetRefreshIntervalMinutes,
                    cacheBudgetMb = engine.maxCacheSizeMb,
                    lazyLoadPrefetchCount = 2,
                    backgroundWorkAllowed = backgroundAllowed
                )
            }

            PerformanceProfile.ULTRA -> {
                val blurEnabled = engine.allowLiveBlur && rawGlassMode == GlassRenderMode.LIQUID_BLUR
                AetherEngineRuntimeBudget(
                    profile = PerformanceProfile.ULTRA,
                    effectiveGlassMode = when {
                        rawGlassMode == GlassRenderMode.SOLID_ACCESSIBLE -> GlassRenderMode.SOLID_ACCESSIBLE
                        blurEnabled -> GlassRenderMode.LIQUID_BLUR
                        else -> GlassRenderMode.FROSTED_FALLBACK
                    },
                    effectiveBlurRadiusDp = if (blurEnabled) glass.blurRadiusDp.coerceAtLeast(24f) else 0f,
                    effectiveReflectionStrength = if (engine.allowReflections) glass.reflectionStrength.coerceAtLeast(0.55f) else 0f,
                    effectiveRefractionIntensity = if (engine.allowRefraction) glass.refractionIntensity.coerceAtLeast(0.50f) else 0f,
                    ambientAnimationEnabled = engine.allowAmbientBackdrop &&
                        settings.ambientBackdropEnabled &&
                        !settings.theme.reducedMotion &&
                        isInForeground,
                    animationScale = if (!engine.allowRichAnimations || settings.theme.reducedMotion) 0.5f else 1.0f,
                    widgetRefreshMinutes = minOf(engine.widgetRefreshIntervalMinutes, 15),
                    cacheBudgetMb = maxOf(engine.maxCacheSizeMb, 64),
                    lazyLoadPrefetchCount = 4,
                    backgroundWorkAllowed = backgroundAllowed
                )
            }
        }
    }

    fun applyBudgetToGlass(
        base: AetherGlassConfig,
        budget: AetherEngineRuntimeBudget
    ): AetherGlassConfig = base.copy(
        blurRadiusDp = budget.effectiveBlurRadiusDp,
        reflectionStrength = budget.effectiveReflectionStrength,
        refractionIntensity = budget.effectiveRefractionIntensity,
        renderMode = budget.effectiveGlassMode
    ).clamped()
}

class AetherMemoryCache<K, V>(private val maxEntries: Int = 64) {
    private val map = LinkedHashMap<K, V>(16, 0.75f, true)

    @Synchronized
    fun get(key: K): V? = map[key]

    @Synchronized
    fun put(key: K, value: V) {
        map[key] = value
        while (map.size > maxEntries) {
            val eldest = map.entries.iterator()
            if (eldest.hasNext()) {
                eldest.next()
                eldest.remove()
            } else break
        }
    }

    @Synchronized
    fun size(): Int = map.size

    @Synchronized
    fun clear() = map.clear()
}
