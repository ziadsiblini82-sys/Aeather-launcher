package com.aether.focus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aether.os.core.appkit.AetherStandaloneShell
import com.aether.os.core.bridge.AetherEcosystemCatalog
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.theme.AetherThemeDefaults
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val descriptor = remember { AetherEcosystemCatalog.findByKey("aether-focus") ?: AetherEcosystemCatalog.allApps.first() }
            var secondsLeft by remember { mutableIntStateOf(25 * 60) }
            var running by remember { mutableStateOf(false) }
            LaunchedEffect(running) {
                while (running && secondsLeft > 0) {
                    delay(1000L)
                    secondsLeft -= 1
                }
                if (secondsLeft == 0) running = false
            }
            AetherStandaloneShell(descriptor = descriptor) { _, onMessage ->
                val palette = AetherThemeDefaults.palette
                val mm = secondsLeft / 60
                val ss = secondsLeft % 60
                AetherCard {
                    Text("Manual Focus Timer", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text("%02d:%02d".format(mm, ss), style = MaterialTheme.typography.displayMedium, color = palette.accent)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AetherButton(if (running) "Pause" else "Start", onClick = { running = !running }, modifier = Modifier.weight(1f))
                        AetherButton("Reset 25m", onClick = { running = false; secondsLeft = 25 * 60; onMessage("Focus timer reset.") }, variant = AetherButtonVariant.SECONDARY, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
