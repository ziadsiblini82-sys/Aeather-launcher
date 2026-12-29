package com.aether.os.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.designsystem.AetherGlassSurface
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherSliderRow
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.designsystem.AetherSwitchRow
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.model.GlassRenderMode
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeDefaults

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlassLabScreen(
    settings: AetherSettings,
    effectiveGlassMode: GlassRenderMode,
    onUpdateSettings: ((AetherSettings) -> AetherSettings) -> Unit,
    onResetGlass: () -> Unit
) {
    val palette = AetherThemeDefaults.palette
    val glass = settings.glass

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = AetherSpacing.screenHorizontal,
            end = AetherSpacing.screenHorizontal,
            top = AetherSpacing.lg,
            bottom = 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(AetherSpacing.lg)
    ) {
        item {
            AetherSectionHeader(
                title = "Glass Lab",
                subtitle = "Tune transparency, blur, refraction, reflections, and depth live",
                trailing = {
                    AetherStatusBadge(text = effectiveGlassMode.name.replace('_', ' '))
                }
            )
        }

        // Live preview card
        item {
            AetherGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = AetherSpacing.lg
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Live Layered Glass Surface",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Background blur never touches foreground text, keeping typography crisp even at high transparency.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textSecondary
                    )
                    AetherStatusBadge(
                        text = "Contrast ${"%.1f".format(palette.contrastRatio)}:1",
                        color = if (palette.contrastRatio >= 4.5) palette.success else palette.warning
                    )
                }
            }
        }

        // Render Mode selector
        item {
            AetherCard {
                Text(
                    text = "Rendering Strategy",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassRenderMode.entries.forEach { mode ->
                        AetherChip(
                            label = mode.name.replace('_', ' '),
                            selected = glass.renderMode == mode,
                            onClick = {
                                onUpdateSettings { it.copy(glass = it.glass.copy(renderMode = mode)) }
                            }
                        )
                    }
                }
            }
        }

        // Live sliders
        item {
            AetherCard {
                AetherSliderRow(
                    label = "Transparency",
                    valueLabel = "${(glass.transparency * 100).toInt()}%",
                    value = glass.transparency,
                    valueRange = 0.05f..0.85f,
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(glass = it.glass.copy(transparency = v)) }
                    }
                )
                AetherSliderRow(
                    label = "Blur Radius (API 31+)",
                    valueLabel = "${glass.blurRadiusDp.toInt()} dp",
                    value = glass.blurRadiusDp,
                    valueRange = 0f..48f,
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(glass = it.glass.copy(blurRadiusDp = v)) }
                    }
                )
                AetherSliderRow(
                    label = "Refraction Intensity",
                    valueLabel = "${(glass.refractionIntensity * 100).toInt()}%",
                    value = glass.refractionIntensity,
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(glass = it.glass.copy(refractionIntensity = v)) }
                    }
                )
                AetherSliderRow(
                    label = "Reflection Strength",
                    valueLabel = "${(glass.reflectionStrength * 100).toInt()}%",
                    value = glass.reflectionStrength,
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(glass = it.glass.copy(reflectionStrength = v)) }
                    }
                )
                AetherSliderRow(
                    label = "Depth / Shadow",
                    valueLabel = "${glass.depthElevationDp.toInt()} dp",
                    value = glass.depthElevationDp,
                    valueRange = 0f..32f,
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(glass = it.glass.copy(depthElevationDp = v)) }
                    }
                )
                AetherSliderRow(
                    label = "Corner Radius",
                    valueLabel = "${glass.cornerRadiusDp.toInt()} dp",
                    value = glass.cornerRadiusDp,
                    valueRange = 8f..36f,
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(glass = it.glass.copy(cornerRadiusDp = v)) }
                    }
                )
            }
        }

        // Accessibility & Safeguards
        item {
            AetherCard {
                AetherSwitchRow(
                    title = "Enable Glass Effects",
                    subtitle = "Master switch for translucency, blur, and sheen",
                    checked = glass.effectsEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(glass = it.glass.copy(effectsEnabled = enabled)) }
                    }
                )
                AetherSwitchRow(
                    title = "Auto-Fallback on Battery Saver",
                    subtitle = "Drops live blur to frosted tint when power saver is on",
                    checked = glass.disableOnBatterySaver,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(glass = it.glass.copy(disableOnBatterySaver = enabled)) }
                    }
                )
                AetherSwitchRow(
                    title = "High Contrast Mode",
                    subtitle = "Strengthens borders and foreground text contrast",
                    checked = settings.theme.highContrast,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(theme = it.theme.copy(highContrast = enabled)) }
                    }
                )
                AetherSwitchRow(
                    title = "Reduced Motion",
                    subtitle = "Pauses ambient backdrop drift and spring bounce",
                    checked = settings.theme.reducedMotion,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(theme = it.theme.copy(reducedMotion = enabled)) }
                    }
                )
                AetherSwitchRow(
                    title = "Large Text Scale (1.15×)",
                    subtitle = "Scales every token in AetherTypography uniformly",
                    checked = settings.theme.largeText,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(theme = it.theme.copy(largeText = enabled)) }
                    }
                )
                AetherButton(
                    text = "Reset Glass Defaults",
                    onClick = onResetGlass,
                    variant = AetherButtonVariant.SECONDARY,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
