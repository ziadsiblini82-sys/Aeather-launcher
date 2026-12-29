package com.aether.os.core.designsystem

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.aether.os.core.theme.AetherThemeDefaults

@Composable
fun AetherAmbientBackdrop(
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = AetherThemeDefaults.palette
    val visual = AetherThemeDefaults.visual
    val shouldAnimate = animate &&
        !visual.reducedMotion &&
        visual.ambientBackdropEnabled &&
        !visual.highContrast

    val drift = if (shouldAnimate) {
        val transition = rememberInfiniteTransition(label = "aether_ambient_drift")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "drift_phase"
        )
        value
    } else {
        0.35f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        if (visual.ambientBackdropEnabled && !visual.highContrast) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val orbAlpha = if (palette.isDark) 0.34f else 0.24f

                // Primary top-left luminous orb
                val centerA = Offset(
                    x = w * (0.18f + 0.14f * drift),
                    y = h * (0.14f + 0.08f * drift)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.gradientStart.copy(alpha = orbAlpha),
                            Color.Transparent
                        ),
                        center = centerA,
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = centerA
                )

                // Secondary mid-right refraction orb
                val centerB = Offset(
                    x = w * (0.86f - 0.16f * drift),
                    y = h * (0.42f + 0.12f * drift)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.gradientEnd.copy(alpha = orbAlpha * 0.9f),
                            Color.Transparent
                        ),
                        center = centerB,
                        radius = w * 0.68f
                    ),
                    radius = w * 0.68f,
                    center = centerB
                )

                // Accent depth glow near bottom-left
                val centerC = Offset(
                    x = w * (0.30f + 0.20f * (1f - drift)),
                    y = h * (0.84f - 0.08f * drift)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.accentSecondary.copy(alpha = orbAlpha * 0.65f),
                            Color.Transparent
                        ),
                        center = centerC,
                        radius = w * 0.62f
                    ),
                    radius = w * 0.62f,
                    center = centerC
                )
            }
        }
        content()
    }
}
