package com.aether.os.core.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.dp

object AetherSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val screenHorizontal = 20.dp
    val sectionGap = 24.dp
}

object AetherRadii {
    val xs = 10.dp
    val sm = 14.dp
    val md = 20.dp
    val lg = 24.dp
    val xl = 30.dp
    val pill = 999.dp
}

object AetherElevation {
    val none = 0.dp
    val subtle = 4.dp
    val card = 10.dp
    val floating = 18.dp
    val modal = 24.dp
}

object AetherMotion {
    const val FAST_MS = 180
    const val STANDARD_MS = 280
    const val RELAXED_MS = 420

    fun <T> fluidSpring() = spring<T>(
        dampingRatio = 0.80f,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> gentleTween(durationMs: Int = STANDARD_MS) = tween<T>(
        durationMillis = durationMs
    )
}
