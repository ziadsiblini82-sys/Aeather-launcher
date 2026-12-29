package com.aether.os.core.theme

import com.aether.os.core.model.AetherThemeDefinition
import com.aether.os.core.model.AetherThemeSettings
import com.aether.os.core.model.AppearanceMode

object AetherThemeEngine {
    fun resolveTheme(
        settings: AetherThemeSettings,
        isSystemDark: Boolean,
        currentHourOfDay: Int,
        availableThemes: List<AetherThemeDefinition> = AetherThemeCatalog.allThemes
    ): AetherThemeDefinition {
        val byId = { id: String ->
            availableThemes.firstOrNull { it.id == id }
                ?: AetherThemeCatalog.findById(id)
        }

        val resolved = when (settings.appearanceMode) {
            AppearanceMode.MANUAL -> byId(settings.activeThemeId)
            AppearanceMode.AMOLED -> byId("obsidian")
            AppearanceMode.SYSTEM_DEFAULT -> {
                val active = byId(settings.activeThemeId)
                if (active.isDark == isSystemDark) active
                else byId(if (isSystemDark) settings.nightThemeId else settings.dayThemeId)
            }
            AppearanceMode.SCHEDULED -> {
                val hour = currentHourOfDay.coerceIn(0, 23)
                val isDay = if (settings.dayStartHour <= settings.nightStartHour) {
                    hour in settings.dayStartHour until settings.nightStartHour
                } else {
                    hour >= settings.dayStartHour || hour < settings.nightStartHour
                }
                byId(if (isDay) settings.dayThemeId else settings.nightThemeId)
            }
        }
        return resolved
    }
}
