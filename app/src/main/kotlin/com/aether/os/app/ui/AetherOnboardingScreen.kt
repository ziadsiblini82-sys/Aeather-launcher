package com.aether.os.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherGlassSurface
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.model.AppearanceMode
import com.aether.os.core.model.PerformanceProfile
import com.aether.os.core.model.PlatformCapabilitiesSnapshot
import com.aether.os.core.theme.AetherColorMath
import com.aether.os.core.theme.AetherRadii
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeCatalog
import com.aether.os.core.theme.AetherThemeDefaults

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AetherOnboardingScreen(
    settings: AetherSettings,
    capabilities: PlatformCapabilitiesSnapshot,
    onUpdateSettings: ((AetherSettings) -> AetherSettings) -> Unit,
    onComplete: () -> Unit
) {
    val palette = AetherThemeDefaults.palette
    var step by remember { mutableIntStateOf(0) }
    val starterThemes = remember {
        listOf("midnight", "obsidian", "aurora", "pure_white", "lavender", "sage")
            .map { AetherThemeCatalog.findById(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = AetherSpacing.screenHorizontal, vertical = AetherSpacing.lg),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Step indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AetherStatusBadge("Aether OS v1.0.0")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .size(width = if (step == i) 24.dp else 8.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(if (step == i) palette.accent else palette.border)
                    )
                }
            }
        }

        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "onboarding_steps",
            modifier = Modifier.weight(1f)
        ) { currentStep ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = AetherSpacing.xl),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                when (currentStep) {
                    0 -> {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = palette.accent, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(16.dp))
                        Text("Welcome to Aether OS", style = MaterialTheme.typography.displayLarge, color = palette.textPrimary)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "A spacious, fluid Android experience layer with liquid glass, custom icons, themes, and controls — running safely on top of Android ${capabilities.androidRelease} with zero root, zero unlocking, and zero data wipe.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.textSecondary
                        )
                    }
                    1 -> {
                        Icon(Icons.Rounded.Speed, null, tint = palette.accent, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Choose Performance Profile", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (capabilities.isLowRamDevice) {
                                "Low-RAM hardware detected — Lite is recommended for smooth, responsive scrolling."
                            } else {
                                "Pick Lite for 3–4 GB RAM phones (like Samsung Galaxy A07), Balanced for midrange, or Ultra for full liquid blur."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.textSecondary
                        )
                        Spacer(Modifier.height(16.dp))
                        PerformanceProfile.entries.forEach { profile ->
                            val selected = settings.engine.profile == profile
                            val desc = when (profile) {
                                PerformanceProfile.LITE -> "Solid accessible cards, zero blur, minimal background work."
                                PerformanceProfile.BALANCED -> "Moderate blur & reflections, smooth battery-aware animations."
                                PerformanceProfile.ULTRA -> "Full liquid glass, live blur (API 31+), rich springs & depth."
                            }
                            AetherCard(
                                modifier = Modifier
                                    .padding(vertical = 5.dp)
                                    .clickable {
                                        onUpdateSettings { it.copy(engine = it.engine.copy(profile = profile)) }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(profile.name, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                    if (selected) AetherStatusBadge("Selected", palette.success)
                                }
                                Text(desc, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                            }
                        }
                    }
                    2 -> {
                        Text("Pick Your Atmosphere", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                        Spacer(Modifier.height(8.dp))
                        Text("Switch anytime inside Aether Studio across all 16 themes.", style = MaterialTheme.typography.bodyLarge, color = palette.textSecondary)
                        Spacer(Modifier.height(16.dp))
                        AetherGlassSurface(modifier = Modifier.fillMaxWidth(), contentPadding = AetherSpacing.md) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Preview: ${palette.name}", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    starterThemes.forEach { theme ->
                                        val selected = settings.theme.activeThemeId == theme.id
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(AetherRadii.pill))
                                                .background(if (selected) palette.accent.copy(alpha = 0.22f) else palette.surfaceElevated)
                                                .border(1.dp, if (selected) palette.accent else palette.border, RoundedCornerShape(AetherRadii.pill))
                                                .clickable {
                                                    onUpdateSettings {
                                                        it.copy(
                                                            theme = it.theme.copy(
                                                                activeThemeId = theme.id,
                                                                appearanceMode = AppearanceMode.MANUAL
                                                            )
                                                        )
                                                    }
                                                }
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clip(CircleShape)
                                                    .background(AetherColorMath.parseHex(theme.backgroundHex))
                                                    .border(2.dp, AetherColorMath.parseHex(theme.accentHex), CircleShape)
                                            )
                                            Spacer(Modifier.size(6.dp))
                                            Text(theme.name, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        Icon(Icons.Rounded.VerifiedUser, null, tint = palette.success, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Privacy & Safety First", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                        Spacer(Modifier.height(12.dp))
                        AetherCard {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Security, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                                Text("Everything stays on-device", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            }
                            Text(
                                text = "• Zero accounts, zero cloud telemetry, zero root required.\n" +
                                    "• Notifications, overlays, and default Home selection are 100% optional.\n" +
                                    "• Switch back to your original launcher anytime via Settings → Default Apps → Home.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // Bottom controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (step > 0) {
                AetherButton(
                    text = "Back",
                    onClick = { step -= 1 },
                    variant = AetherButtonVariant.SECONDARY,
                    modifier = Modifier.weight(0.55f)
                )
            }
            AetherButton(
                text = if (step < 3) "Continue" else "Start Aether OS",
                onClick = {
                    if (step < 3) step += 1 else onComplete()
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
