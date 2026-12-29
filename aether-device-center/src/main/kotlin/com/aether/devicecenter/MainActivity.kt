package com.aether.devicecenter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.aether.os.core.bridge.AetherEcosystemBridge
import com.aether.os.core.data.DataStoreAetherSettingsRepository
import com.aether.os.core.designsystem.AetherAmbientBackdrop
import com.aether.os.core.model.AetherModuleId
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.model.GlassRenderMode
import com.aether.os.core.theme.AetherTheme
import com.aether.os.feature.devicecenter.AetherDeviceCenterScreen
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
            AetherTheme(settings = settings, effectiveGlassMode = GlassRenderMode.AUTO) {
                AetherAmbientBackdrop(animate = settings.ambientBackdropEnabled) {
                    AetherDeviceCenterScreen(
                        config = settings.deviceCenter,
                        lifecycleMode = settings.modules.lifecycleOf(AetherModuleId.DEVICE_CENTER),
                        onUpdateConfig = { next -> scope.launch { repo.update { it.copy(deviceCenter = next) } } },
                        onOpenModules = { AetherEcosystemBridge.launchAetherApp(context, "com.aether.settings") },
                        onShowMessage = { _ -> }
                    )
                }
            }
        }
    }
}
