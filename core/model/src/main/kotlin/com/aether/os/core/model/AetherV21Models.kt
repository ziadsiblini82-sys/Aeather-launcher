package com.aether.os.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class ModuleLifecycleMode {
    ACTIVE,
    SUSPENDED,
    DISABLED
}

@Serializable
data class InboxSavedItem(
    val id: String,
    val title: String,
    val body: String,
    val category: String,
    val createdAtMs: Long,
    val archived: Boolean = false
)

@Serializable
data class AetherInboxConfig(
    val includeNotifications: Boolean = false,
    val includeReminders: Boolean = true,
    val includeSavedMessages: Boolean = true,
    val groupByApp: Boolean = true,
    val hidePreviews: Boolean = false,
    val allowedPackages: Set<String> = emptySet(),
    val customCategories: List<String> = listOf("Notifications", "Reminders", "Saved"),
    val archivedNotificationKeys: Set<String> = emptySet(),
    val savedItems: List<InboxSavedItem> = emptyList()
)

@Serializable
data class AetherDeviceCenterConfig(
    val manualScanOnly: Boolean = true,
    val continuousMonitoringEnabled: Boolean = false,
    val showStorageBreakdown: Boolean = true,
    val showBatteryDetails: Boolean = true,
    val showMemoryGraph: Boolean = true,
    val showNetworkInfo: Boolean = true,
    val showCpuGpuInfo: Boolean = true
)
