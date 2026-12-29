package com.aether.os.feature.notifications

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.designsystem.AetherSwitchRow
import com.aether.os.core.designsystem.AetherTextField
import com.aether.os.core.model.AetherInboxConfig
import com.aether.os.core.model.InboxSavedItem
import com.aether.os.core.model.ModuleLifecycleMode
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeDefaults
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AetherInboxScreen(
    config: AetherInboxConfig,
    lifecycleMode: ModuleLifecycleMode,
    onUpdateConfig: (AetherInboxConfig) -> Unit,
    onOpenModules: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = AetherThemeDefaults.palette
    LaunchedEffect(lifecycleMode) {
        if (lifecycleMode != ModuleLifecycleMode.DISABLED) {
            AetherNotificationListenerService.ensureLoaded(context)
        }
    }

    val listenerConnected by AetherNotificationListenerService.isConnected.collectAsState()
    val rawHistory by AetherNotificationListenerService.history.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newBody by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Reminders") }

    if (lifecycleMode == ModuleLifecycleMode.DISABLED) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(AetherSpacing.screenHorizontal, AetherSpacing.xl)
        ) {
            item {
                AetherCard {
                    AetherStatusBadge("Disabled", palette.textSecondary)
                    Text("Aether Inbox is Disabled", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
                    Text(
                        "Notification capture and background listeners are completely stopped. Your preferences and saved items remain preserved.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    AetherButton("Open Aether Modules", onClick = onOpenModules, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        return
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = palette.surfaceElevated,
            title = { Text("Add to Aether Inbox", color = palette.textPrimary) },
            text = {
                androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Reminders", "Saved").forEach { cat ->
                            AetherChip(cat, newCategory == cat, { newCategory = cat })
                        }
                    }
                    AetherTextField(newTitle, { newTitle = it }, "Title")
                    AetherTextField(newBody, { newBody = it }, "Note or message text")
                }
            },
            confirmButton = {
                AetherButton("Save", onClick = {
                    val title = newTitle.trim()
                    if (title.isNotEmpty()) {
                        val item = InboxSavedItem(
                            id = UUID.randomUUID().toString(),
                            title = title,
                            body = newBody.trim(),
                            category = newCategory,
                            createdAtMs = System.currentTimeMillis()
                        )
                        onUpdateConfig(config.copy(savedItems = listOf(item) + config.savedItems))
                        newTitle = ""
                        newBody = ""
                        showAddDialog = false
                        onShowMessage("Saved to Aether Inbox.")
                    }
                })
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = palette.textSecondary) }
            }
        )
    }

    val q = searchQuery.trim().lowercase()
    val filteredNotifications = remember(rawHistory, config, q, activeFilter) {
        if (!config.includeNotifications) emptyList()
        else rawHistory.filter { entry ->
            val archived = config.archivedNotificationKeys.contains(entry.key)
            val allowlisted = config.allowedPackages.isEmpty() || config.allowedPackages.contains(entry.packageName)
            val matchFilter = when (activeFilter) {
                "Archived" -> archived
                "All", "Notifications" -> !archived
                else -> false
            }
            val matchQuery = q.isEmpty() ||
                entry.title.lowercase().contains(q) ||
                entry.text.lowercase().contains(q) ||
                entry.appLabel.lowercase().contains(q)
            allowlisted && matchFilter && matchQuery
        }.let { list -> if (config.groupByApp) list.sortedBy { it.appLabel.lowercase() } else list }
    }

    val filteredSaved = remember(config.savedItems, config.includeReminders, config.includeSavedMessages, q, activeFilter) {
        config.savedItems.filter { item ->
            val sourceEnabled = (item.category == "Reminders" && config.includeReminders) ||
                (item.category == "Saved" && config.includeSavedMessages)
            val matchFilter = when (activeFilter) {
                "Archived" -> item.archived
                "All" -> !item.archived
                else -> !item.archived && item.category == activeFilter
            }
            val matchQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.body.lowercase().contains(q)
            sourceEnabled && matchFilter && matchQuery
        }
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
        verticalArrangement = Arrangement.spacedBy(AetherSpacing.md)
    ) {
        item {
            AetherSectionHeader(
                title = "Aether Inbox",
                subtitle = "Quiet, opt-in hub for notifications, reminders & saved items",
                trailing = {
                    AetherStatusBadge(
                        text = when (lifecycleMode) {
                            ModuleLifecycleMode.SUSPENDED -> "Suspended"
                            else -> if (listenerConnected && config.includeNotifications) "Active" else "Manual"
                        },
                        color = if (lifecycleMode == ModuleLifecycleMode.SUSPENDED) palette.warning else palette.success
                    )
                }
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                AetherTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Search inbox...",
                    leadingIcon = Icons.Rounded.Search,
                    modifier = Modifier.weight(1f)
                )
                AetherButton("Add", onClick = { showAddDialog = true }, leadingIcon = Icons.Rounded.Add)
            }
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (listOf("All") + config.customCategories + listOf("Archived")).distinct().forEach { cat ->
                    AetherChip(cat, activeFilter == cat, { activeFilter = cat })
                }
            }
        }

        // Source opt-in & privacy controls
        item {
            AetherCard {
                Text("Allowed Sources (Explicit Opt-In)", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Text(
                    "Aether Inbox never silently collects private conversations or alters your messaging apps.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                AetherSwitchRow(
                    title = "Include Notifications",
                    subtitle = if (listenerConnected) "Notification Access granted" else "Requires manual Notification Access",
                    checked = config.includeNotifications,
                    onCheckedChange = { onUpdateConfig(config.copy(includeNotifications = it)) }
                )
                AetherSwitchRow(
                    title = "Include Reminders",
                    checked = config.includeReminders,
                    onCheckedChange = { onUpdateConfig(config.copy(includeReminders = it)) }
                )
                AetherSwitchRow(
                    title = "Include Saved Messages",
                    checked = config.includeSavedMessages,
                    onCheckedChange = { onUpdateConfig(config.copy(includeSavedMessages = it)) }
                )
                AetherSwitchRow(
                    title = "Group by App",
                    checked = config.groupByApp,
                    onCheckedChange = { onUpdateConfig(config.copy(groupByApp = it)) }
                )
                AetherSwitchRow(
                    title = "Hide Content Previews",
                    checked = config.hidePreviews,
                    onCheckedChange = { onUpdateConfig(config.copy(hidePreviews = it)) }
                )
                if (config.includeNotifications && !listenerConnected) {
                    AetherButton(
                        text = "Open Notification Access",
                        onClick = {
                            try {
                                context.startActivity(
                                    Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            } catch (_: Exception) {
                                onShowMessage("Could not open Notification Access settings.")
                            }
                        },
                        variant = AetherButtonVariant.GLASS,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Saved & Reminder items
        items(filteredSaved.size) { index ->
            val item = filteredSaved[index]
            AetherCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    AetherStatusBadge(item.category, palette.accentSecondary)
                    TextButton(onClick = {
                        onUpdateConfig(
                            config.copy(
                                savedItems = config.savedItems.map { s ->
                                    if (s.id == item.id) s.copy(archived = !s.archived) else s
                                }
                            )
                        )
                    }) {
                        Text(if (item.archived) "Restore" else "Archive", color = palette.accent)
                    }
                }
                Text(item.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                if (item.body.isNotBlank()) {
                    Text(
                        text = if (config.hidePreviews) "Preview hidden" else item.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        }

        // Notification items
        items(filteredNotifications.size) { index ->
            val n = filteredNotifications[index]
            val isArchived = config.archivedNotificationKeys.contains(n.key)
            AetherCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(n.appLabel, style = MaterialTheme.typography.labelLarge, color = palette.accent)
                    androidx.compose.material3.IconButton(onClick = {
                        val nextArchived = if (isArchived) config.archivedNotificationKeys - n.key else config.archivedNotificationKeys + n.key
                        onUpdateConfig(config.copy(archivedNotificationKeys = nextArchived))
                    }) {
                        androidx.compose.material3.Icon(
                            imageVector = if (isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                            contentDescription = if (isArchived) "Unarchive" else "Archive",
                            tint = palette.textSecondary
                        )
                    }
                }
                Text(n.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Text(
                    text = if (config.hidePreviews) "Content hidden for privacy" else n.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }

        if (filteredSaved.isEmpty() && filteredNotifications.isEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                AetherCard {
                    Text(
                        "Inbox is clear. Add a reminder or opt in to Notifications above whenever you choose.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        }
    }
}
