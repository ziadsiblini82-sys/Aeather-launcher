package com.aether.os.feature.notifications

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherSliderRow
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.designsystem.AetherSwitchRow
import com.aether.os.core.model.AetherNotificationConfig
import com.aether.os.core.model.AetherNotificationStyle
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeDefaults

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AetherNotificationsScreen(
    config: AetherNotificationConfig,
    onUpdateConfig: (AetherNotificationConfig) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { AetherNotificationListenerService.ensureLoaded(context) }
    val palette = AetherThemeDefaults.palette
    val connected by AetherNotificationListenerService.isConnected.collectAsState()
    val history by AetherNotificationListenerService.history.collectAsState()

    val displayedHistory = if (config.groupByApp) {
        history.sortedBy { it.appLabel.lowercase() }
    } else history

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
                title = "Aether Notifications",
                subtitle = "Privacy-first grouping, presentation & local notification history",
                trailing = {
                    AetherStatusBadge(
                        text = if (connected) "Connected" else "Access Needed",
                        color = if (connected) palette.success else palette.warning
                    )
                }
            )
        }

        item {
            AetherCard {
                Text("Presentation Style", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AetherNotificationStyle.entries.forEach { style ->
                        AetherChip(
                            label = style.name.replace('_', ' '),
                            selected = config.presentationStyle == style,
                            onClick = { onUpdateConfig(config.copy(presentationStyle = style)) }
                        )
                    }
                }
                AetherSwitchRow(
                    title = "Group by Application",
                    checked = config.groupByApp,
                    onCheckedChange = { onUpdateConfig(config.copy(groupByApp = it)) }
                )
                AetherSwitchRow(
                    title = "Hide Sensitive Previews",
                    subtitle = "Masks notification body text in local history view",
                    checked = config.hideSensitivePreviews,
                    onCheckedChange = { onUpdateConfig(config.copy(hideSensitivePreviews = it)) }
                )
                AetherSwitchRow(
                    title = "Keep Local History",
                    subtitle = "Stored strictly on-device in bounded memory",
                    checked = config.keepLocalHistory,
                    onCheckedChange = { onUpdateConfig(config.copy(keepLocalHistory = it)) }
                )
                AetherSliderRow(
                    label = "History Retention Limit",
                    valueLabel = "${config.maxHistoryItems} items",
                    value = config.maxHistoryItems.toFloat(),
                    valueRange = 10f..200f,
                    onValueChange = { onUpdateConfig(config.copy(maxHistoryItems = it.toInt())) }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AetherButton(
                        text = "Notification Access",
                        onClick = {
                            try {
                                val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                onShowMessage("Could not open Notification Access settings.")
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    AetherButton(
                        text = "Clear",
                        onClick = {
                            AetherNotificationListenerService.clearHistory(context)
                            onShowMessage("Local notification history cleared.")
                        },
                        variant = AetherButtonVariant.SECONDARY
                    )
                }
            }
        }

        item {
            AetherSectionHeader(
                title = "Local History (${displayedHistory.size})",
                subtitle = "No data leaves your device"
            )
        }

        if (displayedHistory.isEmpty()) {
            item {
                AetherCard {
                    Text(
                        text = if (connected) {
                            "Waiting for incoming notifications."
                        } else {
                            "Grant Notification Access above to populate local history and grouping. Aether respects Android's privacy boundaries and never reads notifications without explicit permission."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        } else {
            items(displayedHistory.size) { index ->
                val item = displayedHistory[index]
                AetherCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.appLabel, style = MaterialTheme.typography.labelLarge, color = palette.accent)
                        if (item.isOngoing) AetherStatusBadge("Ongoing", palette.accentSecondary)
                    }
                    Text(item.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text(
                        text = if (config.hideSensitivePreviews) "Content hidden for privacy" else item.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        }
    }
}
