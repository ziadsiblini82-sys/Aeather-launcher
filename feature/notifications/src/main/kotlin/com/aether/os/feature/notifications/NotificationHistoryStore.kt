package com.aether.os.feature.notifications

import android.content.Context
import com.aether.os.core.model.NotificationHistoryEntry
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Local-only, bounded JSON persistence store for Aether Notifications history.
 * Strictly on-device in internal app storage (context.filesDir) with atomic write semantics.
 */
object NotificationHistoryStore {
    private const val FILE_NAME = "aether_notification_history.json"
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun load(context: Context, maxItems: Int): List<NotificationHistoryEntry> {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            if (!file.exists()) return emptyList()
            val raw = file.readText(Charsets.UTF_8)
            if (raw.isBlank()) return emptyList()
            json.decodeFromString<List<NotificationHistoryEntry>>(raw)
                .take(maxItems.coerceIn(10, 200))
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, entries: List<NotificationHistoryEntry>, maxItems: Int) {
        try {
            val bounded = entries.take(maxItems.coerceIn(10, 200))
            val tmp = File(context.filesDir, "$FILE_NAME.tmp")
            val target = File(context.filesDir, FILE_NAME)
            tmp.writeText(json.encodeToString(bounded), Charsets.UTF_8)
            if (target.exists()) target.delete()
            tmp.renameTo(target)
        } catch (_: Exception) {
            // Never crash NotificationListenerService on disk pressure
        }
    }

    fun clear(context: Context) {
        try {
            val file = File(context.filesDir, FILE_NAME)
            if (file.exists()) file.delete()
        } catch (_: Exception) {
            // Ignore
        }
    }
}
