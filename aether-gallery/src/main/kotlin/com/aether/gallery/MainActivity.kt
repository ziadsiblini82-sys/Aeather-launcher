package com.aether.gallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.aether.os.core.appkit.AetherStandaloneShell
import com.aether.os.core.bridge.AetherEcosystemCatalog
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherSwitchRow
import com.aether.os.core.theme.AetherThemeDefaults

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val descriptor = remember { AetherEcosystemCatalog.findByKey("aether-gallery") ?: AetherEcosystemCatalog.allApps.first() }
            var t0 by remember { mutableStateOf(true) }
            var t1 by remember { mutableStateOf(false) }
            var t2 by remember { mutableStateOf(false) }
            AetherStandaloneShell(descriptor = descriptor) { _, onMessage ->
                val palette = AetherThemeDefaults.palette
                AetherCard {
                    Text("Library & Editor", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text(descriptor.summary, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    AetherSwitchRow("Group by Album", checked = t0, onCheckedChange = { t0 = it })
                    AetherSwitchRow("Show Video Badges", checked = t1, onCheckedChange = { t1 = it })
                    AetherSwitchRow("Confirm Duplicate Delete", checked = t2, onCheckedChange = { t2 = it })
                    AetherButton("Recent Photos", onClick = { onMessage("Recent Photos ready.") }, modifier = Modifier.fillMaxWidth())
                    AetherButton("Hidden Album Lock", onClick = { onMessage("Hidden Album Lock ready.") }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
