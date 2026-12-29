package com.aether.os.core.theme

import com.aether.os.core.model.AetherThemeSettings
import com.aether.os.core.model.AppearanceMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AetherThemeEngineTest {

    @Test
    fun catalogContainsSixteenThemes() {
        assertEquals(16, AetherThemeCatalog.allThemes.size)
        assertEquals(8, AetherThemeCatalog.allThemes.count { it.isDark })
        assertEquals(8, AetherThemeCatalog.allThemes.count { !it.isDark })
    }

    @Test
    fun amoledModeResolvesToObsidian() {
        val resolved = AetherThemeEngine.resolveTheme(
            settings = AetherThemeSettings(
                activeThemeId = "lavender",
                appearanceMode = AppearanceMode.AMOLED
            ),
            isSystemDark = false,
            currentHourOfDay = 12
        )
        assertEquals("obsidian", resolved.id)
    }

    @Test
    fun scheduledModeSwitchesBetweenDayAndNight() {
        val settings = AetherThemeSettings(
            appearanceMode = AppearanceMode.SCHEDULED,
            dayThemeId = "arctic",
            nightThemeId = "midnight",
            dayStartHour = 7,
            nightStartHour = 19
        )
        assertEquals("arctic", AetherThemeEngine.resolveTheme(settings, true, 10).id)
        assertEquals("midnight", AetherThemeEngine.resolveTheme(settings, false, 22).id)
    }

    @Test
    fun allBuiltInThemesMaintainReadablePrimaryContrast() {
        AetherThemeCatalog.allThemes.forEach { theme ->
            val ratio = AetherColorMath.contrastRatioHex(theme.textPrimaryHex, theme.backgroundHex)
            assertTrue("Expected AA+ contrast for ${theme.name}, got $ratio", ratio >= 7.0)
        }
    }
}
