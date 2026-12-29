package com.aether.os.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.unit.dp
import com.aether.os.core.designsystem.AetherErrorBanner
import kotlinx.coroutines.delay
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.aether.os.app.provider.AetherThemeProvider
import com.aether.os.app.ui.AetherOnboardingScreen
import com.aether.os.core.designsystem.AetherAmbientBackdrop
import com.aether.os.core.designsystem.AetherFloatingBottomBar
import com.aether.os.core.designsystem.AetherNavDestination
import com.aether.os.core.model.AetherResult
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.system.AetherEngine
import com.aether.os.core.system.AetherMemoryCache
import com.aether.os.core.theme.AetherTheme
import com.aether.os.feature.control.AetherControlScreen
import com.aether.os.feature.home.AetherHomeScreen
import com.aether.os.feature.home.LauncherAppsRepository
import com.aether.os.feature.icons.AetherIconsScreen
import com.aether.os.feature.lock.AetherLockSettingsScreen
import com.aether.os.feature.notifications.AetherNotificationListenerService
import com.aether.os.feature.devicecenter.AetherDeviceCenterScreen
import com.aether.os.feature.notifications.AetherInboxScreen
import com.aether.os.feature.notifications.AetherNotificationsScreen
import com.aether.os.feature.settings.AetherSettingsScreen
import com.aether.os.feature.modules.AetherModulesScreen
import com.aether.os.core.model.AetherModuleId
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Brush
import com.aether.os.core.designsystem.AetherGlassSurface
import com.aether.os.core.theme.AetherRadii
import com.aether.os.feature.studio.AetherStudioScreen
import com.aether.os.feature.studio.AetherThemeBundleCodec
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AetherApplication
        setContent {
            AetherOsRoot(app = app)
        }
    }
}

@Composable
private fun AetherOsRoot(app: AetherApplication) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val loadedSettings by app.settingsRepository.settingsFlow.collectAsState(initial = null)
    val settings = loadedSettings
    val capabilities = remember { app.platformCapabilities.capture() }
    val installedApps = remember { LauncherAppsRepository.loadInstalledApps(context) }
    val isInForeground by app.lifecycleObserver.isInForeground.collectAsState()
    val themeCache = remember { AetherMemoryCache<String, String>(maxEntries = 32) }

    if (settings == null) {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF070D19)))
        return
    }

    // Real Aether Engine runtime budget (Lite / Balanced / Ultra + individual overrides)
    val engineBudget = remember(settings, capabilities, isInForeground) {
        AetherEngine.computeBudget(
            settings = settings,
            capabilities = capabilities,
            isInForeground = isInForeground
        )
    }

    val effectiveSettings = remember(settings, engineBudget) {
        settings.copy(
            glass = AetherEngine.applyBudgetToGlass(settings.glass, engineBudget),
            theme = settings.theme.copy(reducedMotion = engineBudget.animationScale == 0f || settings.theme.reducedMotion),
            ambientBackdropEnabled = engineBudget.ambientAnimationEnabled && settings.modules.isEnabled(AetherModuleId.AMBIENT),
            hapticsEnabled = settings.hapticsEnabled && settings.modules.isEnabled(AetherModuleId.HAPTICS)
        )
    }

    // Sync notification listener service limits live (gated by Aether Inbox lifecycle + explicit opt-in)
    val inboxActivelyRunning = settings.modules.isActivelyRunning(AetherModuleId.INBOX)
    LaunchedEffect(settings.notifications, settings.inbox.includeNotifications, inboxActivelyRunning) {
        AetherNotificationListenerService.maxItems = settings.notifications.maxHistoryItems
        AetherNotificationListenerService.captureEnabled =
            inboxActivelyRunning && settings.inbox.includeNotifications && settings.notifications.keepLocalHistory
        AetherNotificationListenerService.mutedPackages = settings.notifications.mutedPackages
    }

    // Performance monitor respects active engine profile
    val diagnosticsEnabled = settings.modules.isEnabled(AetherModuleId.DIAGNOSTICS)
    LaunchedEffect(settings.performanceMonitoringEnabled, diagnosticsEnabled, isInForeground, engineBudget.backgroundWorkAllowed) {
        if (settings.performanceMonitoringEnabled && diagnosticsEnabled && isInForeground) {
            app.performanceMonitor.start()
        } else {
            app.performanceMonitor.stop()
        }
    }

    // Publish active theme state to ContentProvider bridge for Aether Weather / Notes / Flow
    LaunchedEffect(settings.theme.activeThemeId, settings.studio.activeBundleId, settings.studio.savedBundles) {
        val activeBundle = settings.studio.savedBundles.firstOrNull { it.id == settings.studio.activeBundleId }
        val json = activeBundle?.let { AetherThemeBundleCodec.exportJson(it) } ?: "{}"
        themeCache.put(settings.theme.activeThemeId, json)
        AetherThemeProvider.publishActiveTheme(settings.theme.activeThemeId, json)
    }

    var selectedRoute by rememberSaveable { mutableStateOf("home") }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(feedbackBanner) {
        if (feedbackBanner != null) {
            delay(3200L)
            feedbackBanner = null
        }
    }

    BackHandler(enabled = selectedRoute != "home") {
        selectedRoute = "home"
    }

    val destinations = remember {
        listOf(
            AetherNavDestination("home", "Home", Icons.Rounded.Home),
            AetherNavDestination("control", "Control", Icons.Rounded.Tune),
            AetherNavDestination("studio", "Studio", Icons.Rounded.Palette),
            AetherNavDestination("inbox", "Inbox", Icons.Rounded.Notifications),
            AetherNavDestination("settings", "Settings", Icons.Rounded.Settings)
        )
    }

    fun updateSettings(transform: (AetherSettings) -> AetherSettings) {
        scope.launch {
            val result = app.settingsRepository.update(transform)
            if (result is AetherResult.Failure) {
                app.errorHandler.report(result.error, "SettingsRepository")
                feedbackBanner = result.error.userMessage
            }
        }
    }

    AetherTheme(
        settings = effectiveSettings,
        effectiveGlassMode = engineBudget.effectiveGlassMode
    ) {
        AetherAmbientBackdrop(animate = engineBudget.ambientAnimationEnabled && settings.modules.isEnabled(AetherModuleId.AMBIENT)) {
            if (!settings.onboardingCompleted) {
                AetherOnboardingScreen(
                    settings = settings,
                    capabilities = capabilities,
                    onUpdateSettings = ::updateSettings,
                    onComplete = {
                        updateSettings { it.copy(onboardingCompleted = true) }
                    }
                )
            } else Box(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = selectedRoute,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "aether_stage3_tabs"
                ) { route ->
                    when (route) {
                        "home" -> AetherHomeScreen(
                            homeConfig = settings.home,
                            iconsConfig = settings.icons,
                            installedApps = installedApps,
                            onUpdateHomeConfig = { next ->
                                updateSettings { it.copy(home = next) }
                            },
                            onRequestNavigate = { selectedRoute = it },
                            onShowMessage = { feedbackBanner = it }
                        )
                        "icons" -> AetherIconsScreen(
                            config = settings.icons,
                            installedApps = installedApps.map { it.packageName to it.label },
                            onUpdateConfig = { next ->
                                updateSettings { it.copy(icons = next) }
                            },
                            onShowMessage = { feedbackBanner = it }
                        )
                        "studio" -> AetherStudioScreen(
                            settings = settings,
                            onUpdateSettings = ::updateSettings,
                            onShowMessage = { feedbackBanner = it }
                        )
                        "lock" -> AetherLockSettingsScreen(
                            config = settings.lock,
                            onUpdateConfig = { next ->
                                updateSettings { it.copy(lock = next) }
                            },
                            onLaunchFullPreview = {
                                context.startActivity(Intent(context, LockPreviewActivity::class.java))
                            },
                            onShowMessage = { feedbackBanner = it }
                        )
                        "control" -> AetherControlScreen(
                            config = settings.control,
                            onUpdateConfig = { next ->
                                updateSettings { it.copy(control = next) }
                            },
                            onNavigate = { selectedRoute = it },
                            onShowMessage = { feedbackBanner = it }
                        )
                        "inbox" -> AetherInboxScreen(
                            config = settings.inbox,
                            lifecycleMode = settings.modules.lifecycleOf(AetherModuleId.INBOX),
                            onUpdateConfig = { next ->
                                updateSettings { it.copy(inbox = next) }
                            },
                            onOpenModules = { selectedRoute = "modules" },
                            onShowMessage = { feedbackBanner = it }
                        )
                        "device_center" -> AetherDeviceCenterScreen(
                            config = settings.deviceCenter,
                            lifecycleMode = settings.modules.lifecycleOf(AetherModuleId.DEVICE_CENTER),
                            onUpdateConfig = { next ->
                                updateSettings { it.copy(deviceCenter = next) }
                            },
                            onOpenModules = { selectedRoute = "modules" },
                            onShowMessage = { feedbackBanner = it }
                        )
                        "notifications" -> AetherNotificationsScreen(
                            config = settings.notifications,
                            onUpdateConfig = { next ->
                                updateSettings { it.copy(notifications = next) }
                            },
                            onShowMessage = { feedbackBanner = it }
                        )
                        "modules" -> AetherModulesScreen(
                            config = settings.modules,
                            onUpdateConfig = { next ->
                                updateSettings { it.copy(modules = next) }
                            },
                            onShowMessage = { feedbackBanner = it }
                        )
                        "settings" -> AetherSettingsScreen(
                            settings = settings,
                            engineBudget = engineBudget,
                            onUpdateSettings = ::updateSettings,
                            onResetAll = {
                                scope.launch {
                                    app.settingsRepository.resetToDefaults()
                                    feedbackBanner = "All Aether settings reset to defaults."
                                }
                            },
                            onClearCaches = {
                                themeCache.clear()
                                app.errorHandler.clear()
                                feedbackBanner = "Aether Engine caches cleared."
                            },
                            onNavigate = { selectedRoute = it },
                            onShowMessage = { feedbackBanner = it }
                        )
                    }
                }

                // Real Edge Lighting overlay (only composed when module is enabled)
                if (settings.modules.isEnabled(AetherModuleId.EDGE_LIGHTING)) {
                    val edgeState = settings.modules.stateOf(AetherModuleId.EDGE_LIGHTING)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        Color(0xFF60A5FA).copy(alpha = 0.55f * edgeState.intensity),
                                        Color(0xFFA78BFA).copy(alpha = 0.45f * edgeState.intensity),
                                        Color(0xFF2DD4BF).copy(alpha = 0.55f * edgeState.intensity)
                                    )
                                ),
                                shape = RoundedCornerShape(30.dp)
                            )
                    )
                }

                // Real Live Capsule pill (only composed when module is enabled)
                if (settings.modules.isEnabled(AetherModuleId.LIVE_CAPSULE) && selectedRoute != "home") {
                    AetherGlassSurface(
                        cornerRadius = AetherRadii.pill,
                        contentPadding = 6.dp,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 6.dp)
                    ) {
                        Text(
                            text = "Aether · ${settings.engine.profile.name} · ${settings.modules.activeCount()} modules",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }
                }

                val activeFeedback = feedbackBanner
                if (!activeFeedback.isNullOrBlank()) {
                    AetherErrorBanner(
                        title = "Aether",
                        message = activeFeedback,
                        actionLabel = "OK",
                        onAction = { feedbackBanner = null },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(start = 16.dp, end = 16.dp, bottom = 92.dp)
                    )
                }

                AetherFloatingBottomBar(
                    destinations = destinations,
                    selectedRoute = selectedRoute,
                    onSelect = { selectedRoute = it },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
