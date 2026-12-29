package com.aether.os.feature.notifications

import android.app.Notification
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.aether.os.core.model.NotificationHistoryEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Optional NotificationListenerService that records bounded, persistent local notification history
 * ONLY after the user explicitly enables Notification Access in Android Settings.
 */
class AetherNotificationListenerService : NotificationListenerService() {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        private val _history = MutableStateFlow<List<NotificationHistoryEntry>>(emptyList())
        val history: StateFlow<List<NotificationHistoryEntry>> = _history.asStateFlow()

        @Volatile
        var maxItems: Int = 60

        @Volatile
        var captureEnabled: Boolean = true

        @Volatile
        var mutedPackages: Set<String> = emptySet()

        fun ensureLoaded(context: Context) {
            if (_history.value.isEmpty()) {
                _history.value = NotificationHistoryStore.load(context.applicationContext, maxItems)
            }
        }

        fun clearHistory(context: Context? = null) {
            _history.value = emptyList()
            if (context != null) {
                NotificationHistoryStore.clear(context.applicationContext)
            }
        }
    }

    override fun onListenerConnected() {
        _isConnected.value = true
        ioScope.launch {
            _history.value = NotificationHistoryStore.load(applicationContext, maxItems)
        }
    }

    override fun onListenerDisconnected() {
        _isConnected.value = false
    }

    override fun onDestroy() {
        super.onDestroy()
        ioScope.cancel()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null || !captureEnabled) return
        val pkg = sbn.packageName ?: return
        if (mutedPackages.contains(pkg)) return

        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (title.isBlank() && text.isBlank()) return

        val appLabel = try {
            val ai = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(ai)?.toString().orEmpty().ifBlank { pkg }
        } catch (_: Exception) {
            pkg
        }

        val entry = NotificationHistoryEntry(
            key = "${sbn.key}_${sbn.postTime}",
            packageName = pkg,
            appLabel = appLabel,
            title = title,
            text = text,
            postedAtMs = sbn.postTime,
            isOngoing = sbn.isOngoing
        )
        val updated = (listOf(entry) + _history.value).take(maxItems.coerceIn(10, 200))
        _history.value = updated
        ioScope.launch {
            NotificationHistoryStore.save(applicationContext, updated, maxItems)
        }
    }
}
