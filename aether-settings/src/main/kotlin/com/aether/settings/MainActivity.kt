package com.aether.settings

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.system.AetherEngine
import com.aether.os.core.system.AetherPlatformCapabilities
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherTheme
import com.aether.os.core.theme.AetherThemeDefaults
import com.aether.os.feature.settings.AetherSettingsScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = DataStoreAetherSettingsRepository(applicationContext)
        val capsProvider = AetherPlatformCapabilities(applicationContext)
        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val settings by repo.settingsFlow.collectAsState(initial = AetherSettings())
            val caps = remember { capsProvider.capture() }
            val budget = remember(settings, caps) { AetherEngine.computeBudget(settings, caps, true) }
            var showAppsTab by remember { mutableStateOf(false) }
            val installedRegistry = remember { AetherEcosystemBridge.queryInstalledApps(context) }

            AetherTheme(settings = settings, effectiveGlassMode = budget.effectiveGlassMode) {
                AetherAmbientBackdrop(animate = budget.ambientAnimationEnabled) {
                    val palette = AetherThemeDefaults.palette
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = AetherSpacing.screenHorizontal, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AetherChip("Settings", !showAppsTab, { showAppsTab = false })
                            AetherChip("Installed Aether APKs (${installedRegistry.count { it.installed }}/${installedRegistry.size})", showAppsTab, { showAppsTab = true })
                        }
                        if (!showAppsTab) {
                            AetherSettingsScreen(
                                settings = settings,
                                engineBudget = budget,
                                onUpdateSettings = { transform -> scope.launch { repo.update(transform) } },
                                onResetAll = { scope.launch { repo.resetToDefaults() } },
                                onClearCaches = {},
                                onNavigate = { route ->
                                    val targetPkg = when (route) {
                                        "home" -> "com.aether.home"
                                        "lock" -> "com.aether.lock"
                                        "control" -> "com.aether.control"
                                        "notifications", "inbox" -> "com.aether.notifications"
                                        "studio", "icons" -> "com.aether.studio"
                                        "device_center" -> "com.aether.devicecenter"
                                        else -> null
                                    }
                                    if (targetPkg != null) {
                                        AetherEcosystemBridge.launchAetherApp(context, targetPkg)
                                    } else if (route == "modules") {
                                        showAppsTab = true
                                    }
                                },
                                onShowMessage = { _ -> }
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().padding(horizontal = AetherSpacing.screenHorizontal),
                                verticalArrangement = Arrangement.spacedBy(AetherSpacing.sm)
                            ) {
                                item {
                                    AetherSectionHeader("Aether Ecosystem APKs", "Missing apps never cause crashes. Install only what you want.")
                                }
                                items(installedRegistry.size) { index ->
                                    val entry = installedRegistry[index]
                                    AetherCard {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(entry.descriptor.displayName, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                                Text(entry.descriptor.packageName, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                            }
                                            AetherStatusBadge(
                                                text = if (entry.installed) "Installed" else "Not Installed",
                                                color = if (entry.installed) palette.success else palette.textSecondary
                                            )
                                        }
                                        Text(entry.descriptor.summary, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                        if (entry.installed) {
                                            AetherButton(
                                                text = "Open ${entry.descriptor.displayName}",
                                                onClick = { AetherEcosystemBridge.launchAetherApp(context, entry.descriptor.packageName) },
                                                variant = AetherButtonVariant.GLASS,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
