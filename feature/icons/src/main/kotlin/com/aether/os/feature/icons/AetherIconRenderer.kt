package com.aether.os.feature.icons

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.os.core.model.AetherIconShape
import com.aether.os.core.model.AetherIconStyle
import com.aether.os.core.model.IconStyleSpec
import com.aether.os.core.theme.AetherColorMath
import com.aether.os.core.theme.AetherThemeDefaults
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

data class InstalledIconPack(
    val packageName: String,
    val label: String
)

object IconPackScanner {
    private val packActions = listOf(
        "org.adw.launcher.THEMES",
        "com.novalauncher.THEME",
        "com.gau.go.launcherex.theme"
    )

    fun discover(context: Context): List<InstalledIconPack> {
        val pm = context.packageManager
        val found = LinkedHashMap<String, InstalledIconPack>()
        packActions.forEach { action ->
            val resolved = try {
                pm.queryIntentActivities(Intent(action), PackageManager.MATCH_DEFAULT_ONLY)
            } catch (_: Exception) {
                emptyList()
            }
            resolved.forEach { info ->
                val pkg = info.activityInfo?.packageName ?: return@forEach
                if (!found.containsKey(pkg)) {
                    val label = info.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
                    found[pkg] = InstalledIconPack(pkg, label)
                }
            }
        }
        return found.values.sortedBy { it.label.lowercase() }
    }
}

object AetherGlyphCatalog {
    val entries: List<Pair<String, ImageVector>> = listOf(
        "spark" to Icons.Rounded.AutoAwesome,
        "cloud" to Icons.Rounded.Cloud,
        "note" to Icons.Rounded.Description,
        "clock" to Icons.Rounded.Schedule,
        "bolt" to Icons.Rounded.Bolt,
        "star" to Icons.Rounded.Star,
        "heart" to Icons.Rounded.Favorite,
        "music" to Icons.Rounded.MusicNote,
        "camera" to Icons.Rounded.CameraAlt,
        "folder" to Icons.Rounded.Folder,
        "home" to Icons.Rounded.Home,
        "settings" to Icons.Rounded.Settings
    )

    fun glyphFor(key: String?): ImageVector =
        entries.firstOrNull { it.first == key }?.second ?: Icons.Rounded.Apps
}

fun AetherIconShape.toComposeShape(): Shape = when (this) {
    AetherIconShape.ROUNDED_SQUARE -> RoundedCornerShape(24)
    AetherIconShape.SQUIRCLE -> RoundedCornerShape(34)
    AetherIconShape.CIRCLE -> CircleShape
    AetherIconShape.TEARDROP -> RoundedCornerShape(topStart = 50, topEnd = 50, bottomEnd = 50, bottomStart = 12)
    AetherIconShape.PILL -> RoundedCornerShape(44)
    AetherIconShape.HEXAGON -> HexagonShape
}

private val HexagonShape = object : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = min(size.width, size.height) / 2f
        for (i in 0 until 6) {
            val angle = Math.toRadians((60 * i - 30).toDouble())
            val x = (cx + r * cos(angle)).toFloat()
            val y = (cy + r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

@Composable
fun AetherStyledIcon(
    spec: IconStyleSpec,
    label: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
    fallbackGlyph: ImageVector? = null
) {
    val palette = AetherThemeDefaults.palette
    val resolvedSize = size * spec.scale.coerceIn(0.75f, 1.25f)
    val shape = spec.shape.toComposeShape()
    val primary = AetherColorMath.parseHex(spec.primaryColorHex, palette.accent)
    val secondary = AetherColorMath.parseHex(spec.secondaryColorHex, palette.accentSecondary)
    val monogram = spec.customMonogram?.trim()?.take(2)?.uppercase()
    val glyph = if (!spec.customGlyph.isNullOrBlank()) {
        AetherGlyphCatalog.glyphFor(spec.customGlyph)
    } else {
        fallbackGlyph
    }

    val shadowDp = (spec.shadowIntensity * 14f).dp
    val bgBrush = when (spec.style) {
        AetherIconStyle.ORIGINAL -> Brush.linearGradient(listOf(primary, secondary))
        AetherIconStyle.FLAT -> Brush.linearGradient(listOf(primary, primary))
        AetherIconStyle.GLOSSY -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.55f),
                primary,
                secondary
            )
        )
        AetherIconStyle.MONOCHROME -> Brush.linearGradient(
            listOf(
                if (palette.isDark) Color(0xFF272C3A) else Color(0xFFE2E8F0),
                if (palette.isDark) Color(0xFF171B24) else Color(0xFFCBD5E1)
            )
        )
        AetherIconStyle.TRANSLUCENT -> Brush.linearGradient(
            listOf(
                primary.copy(alpha = 0.34f),
                secondary.copy(alpha = 0.24f)
            )
        )
        AetherIconStyle.LIQUID_GLASS -> Brush.linearGradient(
            listOf(
                palette.surface.copy(alpha = if (palette.isDark) 0.62f else 0.78f),
                primary.copy(alpha = 0.30f),
                secondary.copy(alpha = 0.24f)
            )
        )
        AetherIconStyle.GRADIENT -> Brush.linearGradient(
            colors = listOf(primary, secondary, palette.gradientEnd),
            start = Offset.Zero,
            end = Offset(180f, 180f)
        )
    }

    val borderBrush = when (spec.style) {
        AetherIconStyle.LIQUID_GLASS, AetherIconStyle.TRANSLUCENT -> Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (palette.isDark) 0.45f else 0.85f),
                primary.copy(alpha = 0.35f),
                palette.border.copy(alpha = 0.5f)
            )
        )
        AetherIconStyle.GLOSSY -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.75f), Color.Transparent)
        )
        else -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.04f))
        )
    }

    val contentTint = when (spec.style) {
        AetherIconStyle.MONOCHROME -> if (palette.isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
        AetherIconStyle.LIQUID_GLASS, AetherIconStyle.TRANSLUCENT -> palette.textPrimary
        else -> AetherColorMath.pickReadableOnColor(primary)
    }

    Box(
        modifier = modifier
            .size(resolvedSize)
            .shadow(
                elevation = shadowDp,
                shape = shape,
                ambientColor = primary.copy(alpha = 0.32f),
                spotColor = secondary.copy(alpha = 0.28f)
            )
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, borderBrush, shape),
        contentAlignment = Alignment.Center
    ) {
        if (spec.style == AetherIconStyle.GLOSSY || spec.style == AetherIconStyle.LIQUID_GLASS) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (spec.style == AetherIconStyle.GLOSSY) 0.42f else 0.18f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.48f
                    )
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.14f),
                    radius = size.minDimension * 0.46f,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }

        if (!monogram.isNullOrBlank()) {
            Text(
                text = monogram,
                color = contentTint,
                fontSize = (resolvedSize.value * 0.36f).sp,
                fontWeight = FontWeight.Bold
            )
        } else if (glyph != null) {
            Icon(
                imageVector = glyph,
                contentDescription = label,
                tint = contentTint,
                modifier = Modifier.size(resolvedSize * 0.50f)
            )
        } else {
            val fallback = label.trim().take(1).uppercase().ifBlank { "A" }
            Text(
                text = fallback,
                color = contentTint,
                fontSize = (resolvedSize.value * 0.40f).sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

fun grayscaleColorFilter(): ColorFilter =
    ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
