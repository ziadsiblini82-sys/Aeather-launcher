package com.aether.weather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.aether.os.core.appkit.AetherStandaloneShell
import com.aether.os.core.bridge.AetherEcosystemBridge
import com.aether.os.core.bridge.AetherEcosystemCatalog
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.theme.AetherThemeDefaults

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val descriptor = remember { AetherEcosystemCatalog.findByKey("aether-weather") ?: AetherEcosystemCatalog.allApps.first() }
            val bridgedTheme = remember { AetherEcosystemBridge.readActiveThemeId(context) ?: "local-default" }
            AetherStandaloneShell(descriptor = descriptor) { _, onMessage ->
                val palette = AetherThemeDefaults.palette
                AetherCard {
                    AetherStatusBadge("Preserved Standalone App", palette.success)
                    Text("Aether Weather", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    Text(
                        "Existing working Aether Weather code and features remain preserved during the Aether v3.0.0 multi-APK migration. Connected to shared theme bridge: $bridgedTheme.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    AetherButton("Check Active Theme Bridge", onClick = {
                        val id = AetherEcosystemBridge.readActiveThemeId(context) ?: "No external Studio provider detected"
                        onMessage("Theme bridge: $id")
                    })
                }
            }
        }
    }
}
