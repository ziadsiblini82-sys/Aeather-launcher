package com.aether.os.core.designsystem

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aether.os.core.model.AetherGlassConfig
import com.aether.os.core.model.GlassRenderMode
import com.aether.os.core.theme.AetherThemeDefaults

/**
 * Signature Aether OS Liquid Glass / Frosted Glass container.
 *
 * Important rendering detail:
 * Blur is applied exclusively to the internal atmospheric layer — NEVER to foreground content —
 * guaranteeing crisp typography and high contrast across all Android API levels.
 */
@Composable
fun AetherGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp? = null,
    overrideConfig: AetherGlassConfig? = null,
    overrideMode: GlassRenderMode? = null,
    tintOverride: Color? = null,
    contentPadding: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = AetherThemeDefaults.palette
    val visual = AetherThemeDefaults.visual
    val config = (overrideConfig ?: visual.glass).clamped()
    val effectiveMode = overrideMode ?: visual.effectiveGlassMode
    val resolvedRadius = cornerRadius ?: config.cornerRadiusDp.dp
    val shape: Shape = RoundedCornerShape(resolvedRadius)

    val baseTint = tintOverride ?: palette.surface
    val shadowDp = if (effectiveMode == GlassRenderMode.SOLID_ACCESSIBLE) {
        (config.depthElevationDp * 0.35f).dp
    } else {
        config.depthElevationDp.dp
    }

    val borderBrush = buildRefractionBorderBrush(
        isDark = palette.isDark,
        accent = palette.accent,
        accentSecondary = palette.accentSecondary,
        borderBase = palette.border,
        refraction = config.refractionIntensity,
        effectiveMode = effectiveMode
    )

    val borderWidth = if (visual.highContrast) 1.5.dp else 1.dp

    Box(
        modifier = modifier
            .shadow(
                elevation = shadowDp,
                shape = shape,
                ambientColor = palette.gradientStart.copy(alpha = if (palette.isDark) 0.35f else 0.14f),
                spotColor = palette.accent.copy(alpha = if (palette.isDark) 0.28f else 0.12f)
            )
            .clip(shape)
            .border(BorderStroke(borderWidth, borderBrush), shape)
    ) {
        // Dedicated glass background layer (blur is isolated here so foreground stays sharp)
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    if (effectiveMode == GlassRenderMode.LIQUID_BLUR &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        config.blurRadiusDp > 0f
                    ) {
                        Modifier.blur(radius = (config.blurRadiusDp * 0.45f).dp)
                    } else {
                        Modifier
                    }
                )
                .background(
                    brush = buildGlassFillBrush(
                        baseTint = baseTint,
                        isDark = palette.isDark,
                        transparency = config.transparency,
                        reflectionStrength = config.reflectionStrength,
                        effectiveMode = effectiveMode,
                        gradientStart = palette.gradientStart,
                        gradientEnd = palette.gradientEnd,
                        refractionIntensity = config.refractionIntensity
                    )
                )
                .drawBehind {
                    if (effectiveMode != GlassRenderMode.SOLID_ACCESSIBLE &&
                        config.reflectionStrength > 0.02f
                    ) {
                        val sheenHeight = size.height * 0.42f
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(
                                        alpha = (if (palette.isDark) 0.16f else 0.42f) *
                                            config.reflectionStrength
                                    ),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = sheenHeight
                            ),
                            topLeft = Offset.Zero,
                            size = size.copy(height = sheenHeight),
                            cornerRadius = CornerRadius(resolvedRadius.toPx(), resolvedRadius.toPx())
                        )
                    }
                }
        )

        // Foreground content remains unblurred and high-contrast
        Box(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

private fun buildGlassFillBrush(
    baseTint: Color,
    isDark: Boolean,
    transparency: Float,
    reflectionStrength: Float,
    effectiveMode: GlassRenderMode,
    gradientStart: Color,
    gradientEnd: Color,
    refractionIntensity: Float
): Brush {
    return when (effectiveMode) {
        GlassRenderMode.SOLID_ACCESSIBLE -> {
            Brush.verticalGradient(listOf(baseTint, baseTint))
        }
        GlassRenderMode.FROSTED_FALLBACK -> {
            val baseAlpha = (1f - transparency * 0.65f).coerceIn(0.68f, 0.96f)
            val topColor = baseTint.copy(alpha = (baseAlpha + 0.05f * reflectionStrength).coerceAtMost(0.97f))
            val bottomColor = baseTint.copy(alpha = baseAlpha)
            Brush.linearGradient(
                colors = listOf(topColor, bottomColor)
            )
        }
        GlassRenderMode.LIQUID_BLUR, GlassRenderMode.AUTO -> {
            val opacity = (1f - transparency).coerceIn(0.28f, 0.92f)
            val tintStrength = if (isDark) 0.14f else 0.10f
            val c1 = blendColor(
                baseTint.copy(alpha = (opacity + 0.06f * reflectionStrength).coerceAtMost(0.95f)),
                gradientStart.copy(alpha = tintStrength * refractionIntensity)
            )
            val c2 = baseTint.copy(alpha = opacity)
            val c3 = blendColor(
                baseTint.copy(alpha = (opacity + 0.04f).coerceAtMost(0.95f)),
                gradientEnd.copy(alpha = tintStrength * 0.8f * refractionIntensity)
            )
            Brush.linearGradient(colors = listOf(c1, c2, c3))
        }
    }
}

private fun buildRefractionBorderBrush(
    isDark: Boolean,
    accent: Color,
    accentSecondary: Color,
    borderBase: Color,
    refraction: Float,
    effectiveMode: GlassRenderMode
): Brush {
    if (effectiveMode == GlassRenderMode.SOLID_ACCESSIBLE) {
        return Brush.linearGradient(listOf(borderBase, borderBase))
    }
    val highlightAlpha = (if (isDark) 0.42f else 0.72f) * (0.4f + 0.6f * refraction)
    val refractionAlpha = (if (isDark) 0.30f else 0.25f) * refraction
    return Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = highlightAlpha),
            accent.copy(alpha = refractionAlpha),
            borderBase.copy(alpha = if (isDark) 0.55f else 0.75f),
            accentSecondary.copy(alpha = refractionAlpha * 0.9f)
        )
    )
}

private fun blendColor(base: Color, overlay: Color): Color {
    val a = overlay.alpha
    return Color(
        red = base.red * (1f - a) + overlay.red * a,
        green = base.green * (1f - a) + overlay.green * a,
        blue = base.blue * (1f - a) + overlay.blue * a,
        alpha = base.alpha
    )
}
