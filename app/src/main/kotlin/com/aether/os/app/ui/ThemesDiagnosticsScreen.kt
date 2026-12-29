package com.aether.os.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.model.AetherErrorRecord
import com.aether.os.core.model.AetherPermissionState
import com.aether.os.core.model.AetherPermissionType
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.model.AppearanceMode
import com.aether.os.core.model.GlassRenderMode
import com.aether.os.core.model.PerformanceSnapshot
import com.aether.os.core.model.PermissionGrantStatus
import com.aether.os.core.model.PlatformCapabilitiesSnapshot
import com.aether.os.core.theme.AetherColorMath
import com.aether.os.core.theme.AetherRadii
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeCatalog
import com.aether.os.core.theme.AetherThemeDefaults

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemesDiagnosticsScreen(
    settings: AetherSettings,
    effectiveGlassMode: GlassRenderMode,
    capabilities: PlatformCapabilitiesSnapshot,
    permissions: List<AetherPermissionState>,
    perfSnapshot: PerformanceSnapshot,
    errorRecords: List<AetherErrorRecord>,
    onUpdateSettings: ((AetherSettings) -> AetherSettings) -> Unit,
    onOpenPermission: (AetherPermissionType) -> Unit,
    onClearErrors: () -> Unit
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
            AetherSectionHeader(
                title = "Themes & System",
                subtitle = "16 unified Theme Studio palettes + live platform diagnostics"
            )
        }

        // Appearance Mode
        item {
            AetherCard {
                Text("Appearance Mode", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppearanceMode.entries.forEach { mode ->
                        AetherChip(
                            label = mode.name.replace('_', ' '),
                            selected = settings.theme.appearanceMode == mode,
                            onClick = {
                                onUpdateSettings { it.copy(theme = it.theme.copy(appearanceMode = mode)) }
                            }
                        )
                    }
                }
            }
        }

        // 16 Built-in Themes grid
        item {
            AetherCard {
                Text(
                    text = "Aether Theme Catalog (16)",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AetherThemeCatalog.allThemes.forEach { theme ->
                        val active = settings.theme.activeThemeId == theme.id &&
                            settings.theme.appearanceMode == AppearanceMode.MANUAL
                        val bg = AetherColorMath.parseHex(theme.backgroundHex)
                        val accent = AetherColorMath.parseHex(theme.accentHex)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(AetherRadii.pill))
                                .background(if (active) palette.accent.copy(alpha = 0.22f) else palette.surfaceElevated.copy(alpha = 0.6f))
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) palette.accent else palette.border.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(AetherRadii.pill)
                                )
                                .clickable {
                                    onUpdateSettings {
                                        it.copy(
                                            theme = it.theme.copy(
                                                activeThemeId = theme.id,
                                                appearanceMode = AppearanceMode.MANUAL,
                                                activeProfileId = null
                                            )
                                        )
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(bg)
                                    .border(2.dp, accent, CircleShape)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = theme.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Platform & OEM Diagnostics
        item {
            AetherCard {
                Text("Platform Capabilities", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                DiagnosticLine("Device", "${capabilities.manufacturer} ${capabilities.model}")
                DiagnosticLine("Android", "${capabilities.androidRelease} (API ${capabilities.sdkInt})")
                DiagnosticLine("OEM Skin", capabilities.oemSkin.name.replace('_', ' '))
                DiagnosticLine("Hardware Blur", if (capabilities.supportsRenderEffectBlur) "Supported" else "Frosted Fallback")
                DiagnosticLine("Effective Glass", effectiveGlassMode.name.replace('_', ' '))
                DiagnosticLine("Battery Saver", if (capabilities.isBatterySaverActive) "Active" else "Off")
                Spacer(Modifier.height(6.dp))
                Text("Detected OEM Notes", style = MaterialTheme.typography.labelLarge, color = palette.accent)
                capabilities.knownOemLimitations.forEach { note ->
                    Text(
                        text = "• $note",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        }

        // Permissions
        item {
            AetherCard {
                Text("Optional Permissions", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                permissions.forEach { perm ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(perm.title, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                            Text(perm.rationale, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                        }
                        val color = when (perm.status) {
                            PermissionGrantStatus.GRANTED, PermissionGrantStatus.NOT_REQUIRED -> palette.success
                            PermissionGrantStatus.SPECIAL_SETTINGS_REQUIRED -> palette.warning
                            PermissionGrantStatus.DENIED -> palette.error
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            AetherStatusBadge(
                                text = perm.status.name.replace('_', ' '),
                                color = color
                            )
                            if (perm.status != PermissionGrantStatus.GRANTED &&
                                perm.status != PermissionGrantStatus.NOT_REQUIRED
                            ) {
                                Spacer(Modifier.height(4.dp))
                                AetherButton(
                                    text = "Configure",
                                    onClick = { onOpenPermission(perm.type) },
                                    variant = AetherButtonVariant.GHOST
                                )
                            }
                        }
                    }
                }
            }
        }

        // Performance & Error Buffer
        item {
            AetherCard {
                Text("Performance & Error Buffer", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                DiagnosticLine("Sampled Frames", perfSnapshot.sampledFrames.toString())
                DiagnosticLine("Avg Frame Time", "${"%.2f".format(perfSnapshot.avgFrameTimeMs)} ms")
                DiagnosticLine("Jank Frames (>16.7ms)", "${"%.1f".format(perfSnapshot.jankFramePercent)}%")
                DiagnosticLine("Recommended Glass", perfSnapshot.recommendedGlassMode.name.replace('_', ' '))
                DiagnosticLine("JVM Heap", "${perfSnapshot.usedMemoryMb} / ${perfSnapshot.maxMemoryMb} MB")
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Recent Errors: ${errorRecords.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary
                )
                errorRecords.take(4).forEach { record ->
                    Text(
                        text = "[${record.code}] ${record.source}: ${record.message}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
                if (errorRecords.isNotEmpty()) {
                    AetherButton(
                        text = "Clear Buffer",
                        onClick = onClearErrors,
                        variant = AetherButtonVariant.SECONDARY
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagnosticLine(label: String, value: String) {
    val palette = AetherThemeDefaults.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
    }
}
