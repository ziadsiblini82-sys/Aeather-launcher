package com.aether.os.core.appkit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aether.os.core.bridge.AetherAppDescriptor
import com.aether.os.core.bridge.AetherAppLifecycle
import com.aether.os.core.bridge.AetherEcosystemBridge
import com.aether.os.core.designsystem.AetherAmbientBackdrop
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.model.GlassRenderMode
import com.aether.os.core.model.PerformanceProfile
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherTheme
import com.aether.os.core.theme.AetherThemeDefaults

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AetherStandaloneShell(
    descriptor: AetherAppDescriptor,
    initialProfile: PerformanceProfile = PerformanceProfile.BALANCED,
    content: @Composable ColumnScope.(lifecycle: AetherAppLifecycle, onMessage: (String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var lifecycle by remember { mutableStateOf(AetherAppLifecycle.ACTIVE) }
    var profile by remember { mutableStateOf(initialProfile) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val settings = remember(profile) {
        AetherSettings(
            engine = AetherSettings().engine.copy(profile = profile),
            ambientBackdropEnabled = profile != PerformanceProfile.LITE
        )
    }

    val glassMode = when (profile) {
        PerformanceProfile.LITE -> GlassRenderMode.SOLID_ACCESSIBLE
        PerformanceProfile.BALANCED -> GlassRenderMode.FROSTED_FALLBACK
        PerformanceProfile.ULTRA -> GlassRenderMode.LIQUID_BLUR
    }
    AetherTheme(settings = settings, effectiveGlassMode = glassMode) {
        AetherAmbientBackdrop(animate = profile == PerformanceProfile.ULTRA) {
            val palette = AetherThemeDefaults.palette
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                contentPadding = PaddingValues(
                    start = AetherSpacing.screenHorizontal,
                    end = AetherSpacing.screenHorizontal,
                    top = AetherSpacing.lg,
                    bottom = 48.dp
                ),
                verticalArrangement = Arrangement.spacedBy(AetherSpacing.md)
            ) {
                item {
                    AetherSectionHeader(
                        title = descriptor.displayName,
                        subtitle = "${descriptor.packageName} · v${descriptor.versionName}",
                        trailing = {
                            val badgeColor = when (lifecycle) {
                                AetherAppLifecycle.ACTIVE -> palette.success
                                AetherAppLifecycle.SUSPENDED -> palette.warning
                                AetherAppLifecycle.DISABLED -> palette.textSecondary
                            }
                            AetherStatusBadge(lifecycle.name.lowercase().replaceFirstChar { it.uppercase() }, badgeColor)
                        }
                    )
                }

                if (!statusMessage.isNullOrBlank()) {
                    item {
                        AetherCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(statusMessage.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = palette.accent, modifier = Modifier.weight(1f))
                                AetherChip("Dismiss", false, { statusMessage = null })
                            }
                        }
                    }
                }

                if (descriptor.optional) {
                    item {
                        AetherCard {
                            Text("Aether On Demand", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text(
                                text = "Suspend or disable this app's features without uninstalling. Settings stay preserved.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AetherAppLifecycle.entries.forEach { mode ->
                                    AetherChip(
                                        label = mode.name.lowercase().replaceFirstChar { it.uppercase() },
                                        selected = lifecycle == mode,
                                        onClick = {
                                            lifecycle = mode
                                            statusMessage = "${descriptor.displayName} set to ${mode.name.lowercase()}."
                                        }
                                    )
                                }
                            }
                            Text("Performance Profile", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PerformanceProfile.entries.forEach { p ->
                                    AetherChip(p.name, profile == p, { profile = p })
                                }
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(AetherSpacing.md)) {
                        if (lifecycle == AetherAppLifecycle.DISABLED) {
                            AetherCard {
                                Text("${descriptor.displayName} is disabled", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Text(
                                    "All optional tasks and listeners are stopped. Switch back to Active anytime above.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary
                                )
                            }
                        } else {
                            content(lifecycle) { msg -> statusMessage = msg }
                        }
                    }
                }

                item {
                    AetherCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Security, null, tint = palette.accent)
                            Text("Permissions & Platform Boundaries", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        }
                        Text("Permissions: ${descriptor.permissionsSummary}", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                        Text("Android Note: ${descriptor.platformNote}", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            AetherButton(
                                text = "Open Aether Settings",
                                onClick = {
                                    if (!AetherEcosystemBridge.launchAetherApp(context, "com.aether.settings")) {
                                        statusMessage = "Aether Settings is not installed. This app works standalone."
                                    }
                                },
                                variant = AetherButtonVariant.GLASS,
                                modifier = Modifier.weight(1f)
                            )
                            AetherButton(
                                text = "Open Aether Home",
                                onClick = {
                                    if (!AetherEcosystemBridge.launchAetherApp(context, "com.aether.home")) {
                                        statusMessage = "Aether Home is not installed."
                                    }
                                },
                                variant = AetherButtonVariant.SECONDARY,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
