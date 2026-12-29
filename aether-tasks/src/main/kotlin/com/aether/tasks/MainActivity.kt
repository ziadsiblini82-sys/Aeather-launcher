package com.aether.tasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxWidth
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val descriptor = remember { AetherEcosystemCatalog.findByKey("aether-tasks") ?: AetherEcosystemCatalog.allApps.first() }
            var draft by remember { mutableStateOf("") }
            var items by remember { mutableStateOf(listOf("Review Aether theme palette" to false, "Check backup snapshot" to true)) }
            AetherStandaloneShell(descriptor = descriptor) { _, onMessage ->
                AetherCard {
                    AetherTextField(draft, { draft = it }, "Add a new task...")
                    AetherButton("Add Task", onClick = {
                        val t = draft.trim()
                        if (t.isNotEmpty()) {
                            items = items + (t to false)
                            draft = ""
                            onMessage("Task added locally.")
                        }
                    }, modifier = Modifier.fillMaxWidth())
                    items.forEachIndexed { idx, (title, done) ->
                        AetherSwitchRow(title, subtitle = if (done) "Completed" else "Pending", checked = done, onCheckedChange = { checked ->
                            items = items.toMutableList().also { it[idx] = title to checked }
                        })
                    }
                }
            }
        }
    }
}
