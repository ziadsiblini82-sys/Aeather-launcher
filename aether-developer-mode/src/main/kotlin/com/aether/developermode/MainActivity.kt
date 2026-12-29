package com.aether.developermode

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
import com.aether.os.core.designsystem.AetherTextField
import com.aether.os.core.theme.AetherThemeDefaults

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val descriptor = remember { AetherEcosystemCatalog.findByKey("aether-developer-mode") ?: AetherEcosystemCatalog.allApps.first() }
            var input by remember { mutableStateOf("") }
            var optionA by remember { mutableStateOf(false) }
            var optionB by remember { mutableStateOf(true) }
            AetherStandaloneShell(descriptor = descriptor) { _, onMessage ->
                val palette = AetherThemeDefaults.palette
                AetherCard {
                    Text(descriptor.displayName, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text(descriptor.summary, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    AetherTextField(input, { input = it }, "Enter query, URL, or filter...")
                    AetherSwitchRow("Privacy / Safe Mode", checked = optionA, onCheckedChange = { optionA = it })
                    AetherSwitchRow("Local-Only Processing", checked = optionB, onCheckedChange = { optionB = it })
                    AetherButton("Run Action", onClick = { onMessage("${descriptor.displayName} action executed on demand.") }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
