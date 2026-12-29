package com.aether.os.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AetherStage2ModelsTest {

    @Test
    fun homeConfigClampsGridMarginsAndPages() {
        val clamped = AetherHomeConfig(
            gridColumns = 12,
            gridRows = 1,
            horizontalMarginDp = 120f,
            itemSpacingDp = 1f,
            pageCount = 9,
            dockMaxItems = 20
        ).clamped()

        assertEquals(6, clamped.gridColumns)
        assertEquals(4, clamped.gridRows)
        assertEquals(36f, clamped.horizontalMarginDp, 0.001f)
        assertEquals(6f, clamped.itemSpacingDp, 0.001f)
        assertEquals(5, clamped.pageCount)
        assertEquals(6, clamped.dockMaxItems)
    }

    @Test
    fun iconsAllowMixedPerAppOverrides() {
        val global = IconStyleSpec(shape = AetherIconShape.SQUIRCLE, style = AetherIconStyle.LIQUID_GLASS)
        val override = IconStyleSpec(shape = AetherIconShape.CIRCLE, style = AetherIconStyle.MONOCHROME, scale = 1.5f)
        val cfg = AetherIconsConfig(
            globalStyle = global,
            perAppOverrides = mapOf("com.aether.notes" to override)
        ).clamped()

        assertEquals(AetherIconStyle.MONOCHROME, cfg.effectiveStyleFor("com.aether.notes").style)
        assertEquals(AetherIconShape.CIRCLE, cfg.effectiveStyleFor("com.aether.notes").shape)
        assertTrue(cfg.effectiveStyleFor("com.aether.notes").scale <= 1.25f)
        assertEquals(AetherIconStyle.LIQUID_GLASS, cfg.effectiveStyleFor("com.aether.weather").style)
    }

    @Test
    fun lockConfigClampsScaleAndGlassIntensity() {
        val clamped = AetherLockConfig(clockScale = 3.0f, glassIntensity = -2.0f).clamped()
        assertEquals(1.35f, clamped.clockScale, 0.001f)
        assertEquals(0.1f, clamped.glassIntensity, 0.001f)
    }

    @Test
    fun wallpaperPresetsLookupFallsBackSafely() {
        val fallback = AetherWallpaperPresets.findById("non_existent_id")
        assertEquals("aurora_drift", fallback.id)
    }
}
