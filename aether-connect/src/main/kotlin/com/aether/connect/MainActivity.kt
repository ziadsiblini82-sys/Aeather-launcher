package com.aether.connect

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
            val descriptor = remember { AetherEcosystemCatalog.findByKey("aether-connect") ?: AetherEcosystemCatalog.allApps.first() }
            var t0 by remember { mutableStateOf(true) }
            var t1 by remember { mutableStateOf(false) }
            var t2 by remember { mutableStateOf(false) }
            AetherStandaloneShell(descriptor = descriptor) { _, onMessage ->
                val palette = AetherThemeDefaults.palette
                AetherCard {
                    Text("Nearby Continuity", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text(descriptor.summary, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    AetherSwitchRow("Require Approval", checked = t0, onCheckedChange = { t0 = it })
                    AetherSwitchRow("Clipboard Sync", checked = t1, onCheckedChange = { t1 = it })
                    AetherSwitchRow("Theme Transfer", checked = t2, onCheckedChange = { t2 = it })
                    AetherButton("Pair Device", onClick = { onMessage("Pair Device ready.") }, modifier = Modifier.fillMaxWidth())
                    AetherButton("Transfer Queue", onClick = { onMessage("Transfer Queue ready.") }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
