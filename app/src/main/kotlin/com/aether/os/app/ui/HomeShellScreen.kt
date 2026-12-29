package com.aether.os.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherErrorBanner
import com.aether.os.core.designsystem.AetherGlassSurface
import com.aether.os.core.designsystem.AetherMetricTile
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.designsystem.AetherSwitchRow
import com.aether.os.core.model.AetherAppCategory
import com.aether.os.core.model.AetherAppRegistration
import com.aether.os.core.model.AetherAppRuntimeState
import com.aether.os.core.model.AetherCardStyle
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.model.GlassRenderMode
import com.aether.os.core.model.PerformanceSnapshot
import com.aether.os.core.model.PlatformCapabilitiesSnapshot
import com.aether.os.core.theme.AetherColorMath
import com.aether.os.core.theme.AetherRadii
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeDefaults

@Composable
fun HomeShellScreen(
    settings: AetherSettings,
    effectiveGlassMode: GlassRenderMode,
    capabilities: PlatformCapabilitiesSnapshot,
    ecosystemStates: List<AetherAppRuntimeState>,
    perfSnapshot: PerformanceSnapshot,
    feedbackMessage: String?,
    onDismissFeedback: () -> Unit,
    onLaunchApp: (AetherAppRegistration) -> Unit,
    onToggleGlass: (Boolean) -> Unit,
    onNavigate: (String) -> Unit
) {
    val palette = AetherThemeDefaults.palette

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
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AetherStatusBadge(text = "STAGE 1 FOUNDATION")
                    AetherStatusBadge(
                        text = when (effectiveGlassMode) {
                            GlassRenderMode.LIQUID_BLUR -> "LIQUID BLUR"
                            GlassRenderMode.FROSTED_FALLBACK -> "FROSTED"
                            GlassRenderMode.SOLID_ACCESSIBLE -> "SOLID"
                            GlassRenderMode.AUTO -> "AUTO"
                        },
                        color = palette.accentSecondary
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Aether OS",
                    style = MaterialTheme.typography.displayLarge,
                    color = palette.textPrimary
                )
                Text(
                    text = "Experience layer on Android ${capabilities.androidRelease} (API ${capabilities.sdkInt}) — zero root, zero wipe.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textSecondary
                )
            }
        }

        if (!feedbackMessage.isNullOrBlank()) {
            item {
                AetherErrorBanner(
                    title = "Notice",
                    message = feedbackMessage,
                    actionLabel = "Dismiss",
                    onAction = onDismissFeedback
                )
            }
        }

        item {
            AetherGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = AetherRadii.xl,
                contentPadding = AetherSpacing.lg
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(AetherSpacing.md)) {
                    Text(
                        text = "Liquid Glass Identity",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Active theme: ${palette.name} · Contrast ${"%.1f".format(palette.contrastRatio)}:1 · ${capabilities.oemSkin.name.replace('_', ' ')}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    AetherSwitchRow(
                        title = "Glass & Refraction Effects",
                        subtitle = "Disable anytime for maximum clarity or battery savings",
                        checked = settings.glass.effectsEnabled,
                        onCheckedChange = onToggleGlass
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(AetherSpacing.sm)) {
                        AetherButton(
                            text = "Open Glass Lab",
                            onClick = { onNavigate("glass") },
                            leadingIcon = Icons.Rounded.AutoAwesome,
                            modifier = Modifier.weight(1f)
                        )
                        AetherButton(
                            text = "UI Kit",
                            onClick = { onNavigate("components") },
                            variant = AetherButtonVariant.GLASS,
                            modifier = Modifier.weight(0.65f)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AetherSpacing.sm)
            ) {
                AetherMetricTile(
                    label = "Frame Avg",
                    value = if (perfSnapshot.sampledFrames > 0) "${"%.1f".format(perfSnapshot.avgFrameTimeMs)}ms" else "--",
                    icon = Icons.Rounded.Speed,
                    modifier = Modifier.weight(1f)
                )
                AetherMetricTile(
                    label = "Memory",
                    value = "${perfSnapshot.usedMemoryMb}MB",
                    icon = Icons.Rounded.Memory,
                    accentColor = palette.accentSecondary,
                    modifier = Modifier.weight(1f)
                )
                AetherMetricTile(
                    label = "Themes",
                    value = "16",
                    icon = Icons.Rounded.Layers,
                    accentColor = palette.success,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            AetherSectionHeader(
                title = "Aether Ecosystem",
                subtitle = "Existing standalone apps stay intact and launch side-by-side"
            )
        }

        items(ecosystemStates.size) { index ->
            val state = ecosystemStates[index]
            val app = state.registration
            val appColor = AetherColorMath.parseHex(app.accentHex, palette.accent)
            val icon = when (app.category) {
                AetherAppCategory.WEATHER -> Icons.Rounded.Cloud
                AetherAppCategory.NOTES -> Icons.Rounded.Description
                AetherAppCategory.PRODUCTIVITY -> Icons.Rounded.Schedule
                AetherAppCategory.SYSTEM -> Icons.Rounded.Layers
            }

            AetherCard(
                style = AetherCardStyle.LIQUID_GLASS,
                modifier = Modifier.clickable { onLaunchApp(app) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(appColor, appColor.copy(alpha = 0.65f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = app.displayName,
                            tint = AetherColorMath.pickReadableOnColor(appColor),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(AetherSpacing.md))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = app.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                        Spacer(Modifier.height(4.dp))
                        AetherStatusBadge(
                            text = if (state.isInstalled) {
                                "Installed${state.installedVersion?.let { " v$it" } ?: ""}"
                            } else {
                                "Bridge Ready · Not Installed"
                            },
                            color = if (state.isInstalled) palette.success else palette.warning
                        )
                    }
                }
            }
        }
    }
}
