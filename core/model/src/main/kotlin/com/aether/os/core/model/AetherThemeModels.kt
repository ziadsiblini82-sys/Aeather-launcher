package com.aether.os.core.model

import kotlinx.serialization.Serializable

@Serializable
data class AetherThemeDefinition(
    val id: String,
    val name: String,
    val description: String,
    val isDark: Boolean,
    val isBuiltIn: Boolean = true,
    val backgroundHex: String,
    val surfaceHex: String,
    val surfaceElevatedHex: String,
    val borderHex: String,
    val textPrimaryHex: String,
    val textSecondaryHex: String,
    val accentHex: String,
    val accentSecondaryHex: String,
    val gradientStartHex: String,
    val gradientEndHex: String
)

@Serializable
data class AetherThemeProfile(
    val id: String,
    val name: String,
    val moodTag: String,
    val themeId: String,
    val cardStyle: AetherCardStyle,
    val glassEffectsEnabled: Boolean,
    val visualIntensity: Float,
    val cornerRadiusDp: Float,
    val highContrast: Boolean = false
)
