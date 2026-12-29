package com.aether.os.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AetherGlassConfigTest {

    @Test
    fun disablesEffectsWhenMasterSwitchIsOff() {
        val config = AetherGlassConfig(effectsEnabled = false)
        val effective = config.resolveEffectiveMode(
            sdkInt = 35,
            isBatterySaverActive = false,
            isHighContrastActive = false,
            supportsRenderEffectBlur = true
        )
        assertEquals(GlassRenderMode.SOLID_ACCESSIBLE, effective)
    }

    @Test
    fun fallsBackToFrostedBelowApi31() {
        val config = AetherGlassConfig(renderMode = GlassRenderMode.AUTO)
        val effective = config.resolveEffectiveMode(
            sdkInt = 30,
            isBatterySaverActive = false,
            isHighContrastActive = false,
            supportsRenderEffectBlur = false
        )
        assertEquals(GlassRenderMode.FROSTED_FALLBACK, effective)
    }

    @Test
    fun usesLiquidBlurOnApi31PlusWhenSupported() {
        val config = AetherGlassConfig(renderMode = GlassRenderMode.AUTO)
        val effective = config.resolveEffectiveMode(
            sdkInt = 34,
            isBatterySaverActive = false,
            isHighContrastActive = false,
            supportsRenderEffectBlur = true
        )
        assertEquals(GlassRenderMode.LIQUID_BLUR, effective)
    }

    @Test
    fun clampsOutOfRangeValuesSafely() {
        val config = AetherGlassConfig(
            transparency = 2.0f,
            blurRadiusDp = -10f,
            cornerRadiusDp = 100f
        ).clamped()
        assertTrue(config.transparency <= 0.90f)
        assertEquals(0f, config.blurRadiusDp, 0.001f)
        assertEquals(36f, config.cornerRadiusDp, 0.001f)
    }
}
