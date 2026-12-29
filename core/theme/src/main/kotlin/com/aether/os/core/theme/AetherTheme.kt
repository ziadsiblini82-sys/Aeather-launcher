package com.aether.os.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.aether.os.core.model.AetherGlassConfig
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.model.AetherThemeDefinition
import com.aether.os.core.model.GlassRenderMode
import java.util.Calendar

@Immutable
data class AetherPalette(
    val id: String,
    val name: String,
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSecondary: Color,
    val onAccent: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val contrastRatio: Double
)

fun AetherThemeDefinition.toPalette(highContrast: Boolean): AetherPalette {
    val bg = AetherColorMath.parseHex(backgroundHex, Color(0xFF070D19))
    val surface = AetherColorMath.parseHex(surfaceHex, Color(0xFF0F1A2E))
    val surfaceElevated = AetherColorMath.parseHex(surfaceElevatedHex, Color(0xFF162440))
    val rawBorder = AetherColorMath.parseHex(borderHex, Color(0xFF2A3F66))
    val textPrimary = if (highContrast) {
        if (isDark) Color(0xFFFFFFFF) else Color(0xFF020617)
    } else {
        AetherColorMath.parseHex(textPrimaryHex, Color(0xFFF1F5F9))
    }
    val textSecondary = if (highContrast) {
        if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)
    } else {
        AetherColorMath.parseHex(textSecondaryHex, Color(0xFF94A3B8))
    }
    val border = if (highContrast) {
        if (isDark) Color(0xFF94A3B8) else Color(0xFF334155)
    } else rawBorder
    val accent = AetherColorMath.parseHex(accentHex, Color(0xFF60A5FA))
    val accentSecondary = AetherColorMath.parseHex(accentSecondaryHex, Color(0xFF818CF8))
    val onAccent = AetherColorMath.pickReadableOnColor(accent)
    val gradientStart = AetherColorMath.parseHex(gradientStartHex, accent)
    val gradientEnd = AetherColorMath.parseHex(gradientEndHex, accentSecondary)

    val success = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val warning = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val error = if (isDark) Color(0xFFFB7185) else Color(0xFFE11D48)

    return AetherPalette(
        id = id,
        name = name,
        isDark = isDark,
        background = bg,
        surface = surface,
        surfaceElevated = surfaceElevated,
        border = border,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        accent = accent,
        accentSecondary = accentSecondary,
        onAccent = onAccent,
        gradientStart = gradientStart,
        gradientEnd = gradientEnd,
        success = success,
        warning = warning,
        error = error,
        contrastRatio = AetherColorMath.contrastRatio(textPrimary, bg)
    )
}

fun buildAetherTypography(largeText: Boolean): Typography {
    val scale = if (largeText) 1.15f else 1.0f
    return Typography(
        displayLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = (36 * scale).sp,
            lineHeight = (42 * scale).sp,
            letterSpacing = (-1.0).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (28 * scale).sp,
            lineHeight = (34 * scale).sp,
            letterSpacing = (-0.5).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (22 * scale).sp,
            lineHeight = (28 * scale).sp,
            letterSpacing = (-0.25).sp
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18 * scale).sp,
            lineHeight = (24 * scale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * scale).sp,
            lineHeight = (22 * scale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = (15 * scale).sp,
            lineHeight = (22 * scale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = (13.5 * scale).sp,
            lineHeight = (19 * scale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13 * scale).sp,
            lineHeight = (18 * scale).sp,
            letterSpacing = 0.2.sp
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = (11.5 * scale).sp,
            lineHeight = (16 * scale).sp,
            letterSpacing = 0.35.sp
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = (10.5 * scale).sp,
            lineHeight = (14 * scale).sp,
            letterSpacing = 0.4.sp
        )
    )
}

@Immutable
data class AetherRuntimeVisualConfig(
    val glass: AetherGlassConfig = AetherGlassConfig(),
    val effectiveGlassMode: GlassRenderMode = GlassRenderMode.FROSTED_FALLBACK,
    val reducedMotion: Boolean = false,
    val highContrast: Boolean = false,
    val ambientBackdropEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
)

val LocalAetherPalette = staticCompositionLocalOf {
    AetherThemeCatalog.findById("midnight").toPalette(highContrast = false)
}

val LocalAetherVisualConfig = staticCompositionLocalOf {
    AetherRuntimeVisualConfig()
}

object AetherThemeDefaults {
    val palette: AetherPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalAetherPalette.current

    val visual: AetherRuntimeVisualConfig
        @Composable
        @ReadOnlyComposable
        get() = LocalAetherVisualConfig.current
}

@Composable
fun AetherTheme(
    settings: AetherSettings,
    effectiveGlassMode: GlassRenderMode = GlassRenderMode.AUTO,
    currentHourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val themeDef = AetherThemeEngine.resolveTheme(
        settings = settings.theme,
        isSystemDark = isSystemDark,
        currentHourOfDay = currentHourOfDay
    )
    val palette = themeDef.toPalette(highContrast = settings.theme.highContrast)
    val typography = buildAetherTypography(largeText = settings.theme.largeText)
    val runtimeVisual = AetherRuntimeVisualConfig(
        glass = settings.glass.clamped(),
        effectiveGlassMode = effectiveGlassMode,
        reducedMotion = settings.theme.reducedMotion,
        highContrast = settings.theme.highContrast,
        ambientBackdropEnabled = settings.ambientBackdropEnabled,
        hapticsEnabled = settings.hapticsEnabled
    )

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            secondary = palette.accentSecondary,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border,
            error = palette.error
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            secondary = palette.accentSecondary,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border,
            error = palette.error
        )
    }

    CompositionLocalProvider(
        LocalAetherPalette provides palette,
        LocalAetherVisualConfig provides runtimeVisual
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
