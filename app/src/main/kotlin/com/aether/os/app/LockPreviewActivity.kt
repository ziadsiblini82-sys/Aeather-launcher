package com.aether.os.app

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.aether.os.core.model.AetherSettings
import com.aether.os.core.model.LockShortcutType
import com.aether.os.core.theme.AetherTheme
import com.aether.os.feature.lock.AetherLockPreviewCanvas
import com.aether.os.feature.lock.handleLockShortcut

/**
 * Optional full-screen ambient lock-screen presentation.
 *
 * Security guarantee: Never disables or bypasses Android's secure Keyguard,
 * PIN, password, pattern, or biometric authentication.
 */
class LockPreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
        }

        val app = application as AetherApplication
        setContent {
            val settings by app.settingsRepository.settingsFlow.collectAsState(initial = AetherSettings())
            val capabilities = remember { app.platformCapabilities.capture() }
            val effectiveGlassMode = remember(settings.glass, settings.theme.highContrast, capabilities) {
                settings.glass.resolveEffectiveMode(
                    sdkInt = capabilities.sdkInt,
                    isBatterySaverActive = capabilities.isBatterySaverActive,
                    isHighContrastActive = settings.theme.highContrast,
                    supportsRenderEffectBlur = capabilities.supportsRenderEffectBlur
                )
            }

            AetherTheme(settings = settings, effectiveGlassMode = effectiveGlassMode) {
                AetherLockPreviewCanvas(
                    config = settings.lock,
                    modifier = Modifier.fillMaxSize(),
                    onShortcutTap = { shortcut ->
                        if (shortcut == LockShortcutType.UNLOCK) {
                            val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && km != null && km.isKeyguardLocked) {
                                km.requestDismissKeyguard(this, null)
                            }
                            finish()
                        } else {
                            handleLockShortcut(this, shortcut) {}
                        }
                    }
                )
            }
        }
    }
}
