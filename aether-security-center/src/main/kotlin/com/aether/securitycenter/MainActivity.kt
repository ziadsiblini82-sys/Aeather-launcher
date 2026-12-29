package com.aether.securitycenter

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.aether.os.core.appkit.AetherStandaloneShell
import com.aether.os.core.bridge.AetherEcosystemCatalog
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val descriptor = remember { AetherEcosystemCatalog.findByKey("aether-security-center") ?: AetherEcosystemCatalog.allApps.first() }
            AetherStandaloneShell(descriptor = descriptor) { _, _ ->
                AetherCard {
                    AetherButton("Android Security Settings", onClick = {
                        try { context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS)) } catch (_: Exception) {}
                    }, modifier = Modifier.fillMaxWidth())
                    AetherButton("Privacy Dashboard", onClick = {
                        try { context.startActivity(Intent(Settings.ACTION_PRIVACY_SETTINGS)) } catch (_: Exception) {}
                    }, variant = AetherButtonVariant.GLASS, modifier = Modifier.fillMaxWidth())
                    AetherButton("Manage App Permissions", onClick = {
                        try { context.startActivity(Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)) } catch (_: Exception) {}
                    }, variant = AetherButtonVariant.SECONDARY, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
