package com.aether.os.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.designsystem.AetherDialog
import com.aether.os.core.designsystem.AetherErrorBanner
import com.aether.os.core.designsystem.AetherIconButton
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.designsystem.AetherTextField
import com.aether.os.core.model.AetherCardStyle
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeDefaults

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComponentGalleryScreen(
    onShowFeedback: (String) -> Unit
) {
    val palette = AetherThemeDefaults.palette
    var searchText by remember { mutableStateOf("") }
    var selectedChip by remember { mutableStateOf("Glass") }
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        AetherDialog(
            title = "Aether Dialog",
            message = "Consistent surface elevation, corner radius, and readable action buttons across every app in the ecosystem.",
            confirmLabel = "Got it",
            onConfirm = { showDialog = false },
            onDismiss = { showDialog = false }
        )
    }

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
                title = "Component Kit",
                subtitle = "Reusable Compose primitives shared across Aether apps"
            )
        }

        // Buttons & icon actions
        item {
            AetherCard {
                Text("Buttons & Actions", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AetherButton(
                        text = "Primary",
                        onClick = { onShowFeedback("Primary action triggered.") },
                        leadingIcon = Icons.Rounded.AutoAwesome,
                        modifier = Modifier.weight(1f)
                    )
                    AetherButton(
                        text = "Glass",
                        onClick = { onShowFeedback("Glass button pressed.") },
                        variant = AetherButtonVariant.GLASS,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AetherButton(
                        text = "Secondary",
                        onClick = { showDialog = true },
                        variant = AetherButtonVariant.SECONDARY,
                        modifier = Modifier.weight(1f)
                    )
                    AetherButton(
                        text = "Ghost",
                        onClick = { onShowFeedback("Ghost button pressed.") },
                        variant = AetherButtonVariant.GHOST,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AetherIconButton(Icons.Rounded.Search, "Search", onClick = {})
                    AetherIconButton(Icons.Rounded.Notifications, "Notifications", onClick = {})
                    AetherIconButton(Icons.Rounded.Settings, "Settings", onClick = {})
                }
            }
        }

        // Inputs, chips & badges
        item {
            AetherCard {
                Text("Inputs, Chips & Status", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                AetherTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = "Search Aether components...",
                    leadingIcon = Icons.Rounded.Search
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Glass", "Frosted", "Motion", "Tokens", "Typography").forEach { item ->
                        AetherChip(
                            label = item,
                            selected = selectedChip == item,
                            onClick = { selectedChip = item }
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AetherStatusBadge("Operational", palette.success)
                    AetherStatusBadge("Fallback Active", palette.warning)
                    AetherStatusBadge("Error State", palette.error)
                }
            }
        }

        // Card variants
        item {
            Column(verticalArrangement = Arrangement.spacedBy(AetherSpacing.sm)) {
                Text("Surface Variants", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                AetherCard(style = AetherCardStyle.LIQUID_GLASS) {
                    Text("Liquid Glass Card", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text("Blur + gradient tint + specular top reflection + refraction border.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                }
                AetherCard(style = AetherCardStyle.FROSTED) {
                    Text("Frosted Card", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text("Compatible fallback for API 26–30 and battery-saver states.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                }
                AetherCard(style = AetherCardStyle.OUTLINED) {
                    Text("Outlined Card", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text("Ideal for AMOLED black and high-contrast reading profiles.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                }
            }
        }

        // Typography scale
        item {
            AetherCard {
                Text("Typography Scale", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Display Large · 36sp", style = MaterialTheme.typography.displayLarge, color = palette.textPrimary)
                Text("Headline Large · 28sp", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                Text("Headline Medium · 22sp", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
                Text("Title Large · 18sp", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                Text("Body Large · 15sp — Spacious, readable interface prose.", style = MaterialTheme.typography.bodyLarge, color = palette.textSecondary)
                Text("LABEL SMALL · 10.5SP", style = MaterialTheme.typography.labelSmall, color = palette.accent)
            }
        }

        // Error Banner sample
        item {
            AetherErrorBanner(
                title = "Graceful Error Boundary",
                message = "Recoverable errors surface inline with calm messaging instead of crashing.",
                actionLabel = "Test Dialog",
                onAction = { showDialog = true }
            )
        }
    }
}
