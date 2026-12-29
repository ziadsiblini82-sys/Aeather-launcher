package com.aether.os.core.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

object AetherColorMath {
    fun parseHex(hex: String, fallback: Color = Color(0xFF0B1220)): Color {
        val cleaned = hex.trim().removePrefix("#")
        return try {
            when (cleaned.length) {
                6 -> {
                    val rgb = cleaned.toLong(16)
                    Color(0xFF000000L or rgb)
                }
                8 -> {
                    val argb = cleaned.toLong(16)
                    Color(argb)
                }
                else -> fallback
            }
        } catch (_: IllegalArgumentException) {
            fallback
        }
    }

    fun relativeLuminanceHex(hex: String): Double {
        val cleaned = hex.trim().removePrefix("#")
        if (cleaned.length != 6 && cleaned.length != 8) return 0.0
        val offset = if (cleaned.length == 8) 2 else 0
        val r = cleaned.substring(offset, offset + 2).toInt(16) / 255.0
        val g = cleaned.substring(offset + 2, offset + 4).toInt(16) / 255.0
        val b = cleaned.substring(offset + 4, offset + 6).toInt(16) / 255.0

        fun linearize(channel: Double): Double =
            if (channel <= 0.03928) channel / 12.92
            else ((channel + 0.055) / 1.055).pow(2.4)

        return 0.2126 * linearize(r) + 0.7152 * linearize(g) + 0.0722 * linearize(b)
    }

    fun contrastRatioHex(foregroundHex: String, backgroundHex: String): Double {
        val l1 = relativeLuminanceHex(foregroundHex)
        val l2 = relativeLuminanceHex(backgroundHex)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    fun contrastRatio(foreground: Color, background: Color): Double {
        val l1 = foreground.luminance().toDouble()
        val l2 = background.luminance().toDouble()
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    fun pickReadableOnColor(background: Color): Color {
        val darkText = Color(0xFF0B1120)
        val lightText = Color(0xFFF8FAFC)
        val darkContrast = contrastRatio(darkText, background)
        val lightContrast = contrastRatio(lightText, background)
        return if (darkContrast >= lightContrast) darkText else lightText
    }
}
