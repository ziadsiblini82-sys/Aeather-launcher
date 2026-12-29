package com.aether.notifications

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aether.os.core.bridge.AetherEcosystemBridge
import com.aether.os.core.data.DataStoreAetherSettingsRepository
import com.aether.os.core.designsystem.AetherAmbientBackdrop
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.model.AetherModuleId
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.model.GlassRenderMode
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherTheme
import com.aether.os.feature.notifications.AetherInboxScreen
import com.aether.os.feature.notifications.AetherNotificationListenerService
import com.aether.os.feature.notifications.AetherNotificationsScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = DataStoreAetherSettingsRepository(applicationContext)
        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val settings by repo.settingsFlow.collectAsState(initial = AetherSettings())
            var showInbox by remember { mutableStateOf(true) }

            LaunchedEffect(settings.notifications, settings.inbox.includeNotifications, settings.modules) {
                AetherNotificationListenerService.captureEnabled =
                    settings.modules.isActivelyRunning(AetherModuleId.INBOX) &&
                        settings.inbox.includeNotifications &&
                        settings.notifications.keepLocalHistory
            }

            AetherTheme(settings = settings, effectiveGlassMode = GlassRenderMode.AUTO) {
                AetherAmbientBackdrop(animate = settings.ambientBackdropEnabled) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = AetherSpacing.screenHorizontal, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AetherChip("Aether Inbox", showInbox, { showInbox = true })
                            AetherChip("Notification Rules", !showInbox, { showInbox = false })
                        }
                        if (showInbox) {
                            AetherInboxScreen(
                                config = settings.inbox,
                                lifecycleMode = settings.modules.lifecycleOf(AetherModuleId.INBOX),
                                onUpdateConfig = { next -> scope.launch { repo.update { it.copy(inbox = next) } } },
                                onOpenModules = { AetherEcosystemBridge.launchAetherApp(context, "com.aether.settings") },
                                onShowMessage = { _ -> }
                            )
                        } else {
                            AetherNotificationsScreen(
                                config = settings.notifications,
                                onUpdateConfig = { next -> scope.launch { repo.update { it.copy(notifications = next) } } },
                                onShowMessage = { _ -> }
                            )
                        }
                    }
                }
            }
        }
    }
}
