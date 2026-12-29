package com.aether.os.feature.control

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.designsystem.AetherIconButton
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherSliderRow
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.designsystem.AetherSwitchRow
import com.aether.os.core.model.AetherControlConfig
import com.aether.os.core.model.ControlTileType
import com.aether.os.core.theme.AetherRadii
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeDefaults

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AetherControlScreen(
    config: AetherControlConfig,
    onUpdateConfig: (AetherControlConfig) -> Unit,
    onNavigate: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = AetherThemeDefaults.palette
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    val maxVolume = remember { (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1) }

    var volume by remember {
        val current = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: (maxVolume / 2)
        mutableFloatStateOf(current.toFloat() / maxVolume.toFloat())
    }
    var brightness by remember { mutableFloatStateOf(0.65f) }
    var torchOn by remember { mutableStateOf(false) }

    val systemTiles = config.enabledTiles.filter { it.isSystemProtected }
    val aetherTiles = config.enabledTiles.filter { !it.isSystemProtected }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = AetherSpacing.screenHorizontal,
            end = AetherSpacing.screenHorizontal,
            top = AetherSpacing.lg,
            bottom = 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(AetherSpacing.lg)
    ) {
        item {
            AetherSectionHeader(
                title = "Aether Control",
                subtitle = "Customizable control center respecting protected Android system settings"
            )
        }

        // Brightness & Volume Sliders
        if (config.showBrightnessSlider || config.showVolumeSlider) {
            item {
                AetherCard {
                    if (config.showBrightnessSlider) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Brightness6, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                            AetherSliderRow(
                                label = "Display Brightness (Window)",
                                modifier = Modifier.weight(1f),
                                valueLabel = "${(brightness * 100).toInt()}%",
                                value = brightness,
                                valueRange = 0.08f..1.0f,
                                onValueChange = { v ->
                                    brightness = v
                                    val activity = context as? Activity
                                    activity?.window?.let { win ->
                                        val lp = win.attributes
                                        lp.screenBrightness = v
                                        win.attributes = lp
                                    }
                                }
                            )
                        }
                    }
                    if (config.showVolumeSlider) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.VolumeUp, null, tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
                            AetherSliderRow(
                                label = "Media Volume (Live)",
                                modifier = Modifier.weight(1f),
                                valueLabel = "${(volume * 100).toInt()}%",
                                value = volume,
                                onValueChange = { v ->
                                    volume = v
                                    val target = (v * maxVolume).toInt().coerceIn(0, maxVolume)
                                    audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Media Controls Card
        if (config.showMediaCard) {
            item {
                AetherCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Media Playback", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text("Dispatches standard Android media key events", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                        }
                        AetherStatusBadge("System Key")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AetherIconButton(Icons.Rounded.SkipPrevious, "Previous", onClick = {
                            sendMediaKey(audioManager, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                        })
                        AetherIconButton(Icons.Rounded.PlayArrow, "Play or Pause", size = 54.dp, onClick = {
                            sendMediaKey(audioManager, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                        })
                        AetherIconButton(Icons.Rounded.SkipNext, "Next", onClick = {
                            sendMediaKey(audioManager, KeyEvent.KEYCODE_MEDIA_NEXT)
                        })
                    }
                }
            }
        }

        // System-Protected Connectivity Tiles
        item {
            AetherCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUpdateConfig(config.copy(expandSystemSection = !config.expandSystemSection)) },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("System Connectivity", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text("Opens genuine Android panels (protected toggles)", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    }
                    Icon(
                        imageVector = if (config.expandSystemSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = palette.textSecondary
                    )
                }
                if (config.expandSystemSection) {
                    TileGrid(
                        tiles = systemTiles,
                        columns = config.columns,
                        torchOn = torchOn,
                        onTileClick = { tile -> openSystemPanel(context, tile, onShowMessage) }
                    )
                }
            }
        }

        // Aether-Controlled Quick Tiles
        item {
            AetherCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUpdateConfig(config.copy(expandEcosystemSection = !config.expandEcosystemSection)) },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Aether Quick Tiles", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text("Direct Aether-controlled tools & ecosystem apps", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    }
                    Icon(
                        imageVector = if (config.expandEcosystemSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = palette.textSecondary
                    )
                }
                if (config.expandEcosystemSection) {
                    TileGrid(
                        tiles = aetherTiles,
                        columns = config.columns,
                        torchOn = torchOn,
                        onTileClick = { tile ->
                            when (tile) {
                                ControlTileType.FLASHLIGHT -> {
                                    torchOn = toggleTorch(context, !torchOn, onShowMessage)
                                }
                                ControlTileType.AETHER_STUDIO -> onNavigate("studio")
                                ControlTileType.LOCK_PREVIEW -> onNavigate("lock")
                                ControlTileType.SETTINGS -> onNavigate("settings")
                                ControlTileType.AETHER_NOTES -> launchOrWarn(context, "com.aether.notes", "Aether Notes", onShowMessage)
                                ControlTileType.AETHER_FLOW -> launchOrWarn(context, "com.aether.flow", "Aether Flow", onShowMessage)
                                ControlTileType.AETHER_WEATHER -> launchOrWarn(context, "com.aether.weather", "Aether Weather", onShowMessage)
                                else -> Unit
                            }
                        }
                    )
                }
            }
        }

        // Layout Customization
        item {
            AetherCard {
                Text("Control Layout", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2, 3, 4).forEach { cols ->
                        AetherChip(
                            label = "$cols Columns",
                            selected = config.columns == cols,
                            onClick = { onUpdateConfig(config.copy(columns = cols)) }
                        )
                    }
                }
                AetherSwitchRow(
                    title = "Show Brightness Slider",
                    checked = config.showBrightnessSlider,
                    onCheckedChange = { onUpdateConfig(config.copy(showBrightnessSlider = it)) }
                )
                AetherSwitchRow(
                    title = "Show Volume Slider",
                    checked = config.showVolumeSlider,
                    onCheckedChange = { onUpdateConfig(config.copy(showVolumeSlider = it)) }
                )
                AetherSwitchRow(
                    title = "Show Media Card",
                    checked = config.showMediaCard,
                    onCheckedChange = { onUpdateConfig(config.copy(showMediaCard = it)) }
                )
            }
        }
    }
}

@Composable
private fun TileGrid(
    tiles: List<ControlTileType>,
    columns: Int,
    torchOn: Boolean,
    onTileClick: (ControlTileType) -> Unit
) {
    val palette = AetherThemeDefaults.palette
    val rows = tiles.chunked(columns.coerceIn(2, 4))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { tile ->
                    val isActive = tile == ControlTileType.FLASHLIGHT && torchOn
                    val shape = RoundedCornerShape(AetherRadii.md)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(if (isActive) palette.accent else palette.surfaceElevated.copy(alpha = 0.7f))
                            .border(1.dp, if (isActive) palette.accent else palette.border.copy(alpha = 0.6f), shape)
                            .clickable { onTileClick(tile) }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isActive) palette.onAccent.copy(alpha = 0.18f)
                                    else palette.accent.copy(alpha = 0.15f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tileIcon(tile),
                                contentDescription = tile.label,
                                tint = if (isActive) palette.onAccent else palette.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tile.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isActive) palette.onAccent else palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                repeat(columns - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

private fun tileIcon(tile: ControlTileType): ImageVector = when (tile) {
    ControlTileType.WIFI -> Icons.Rounded.Wifi
    ControlTileType.BLUETOOTH -> Icons.Rounded.Bluetooth
    ControlTileType.AIRPLANE -> Icons.Rounded.AirplanemodeActive
    ControlTileType.DND -> Icons.Rounded.DoNotDisturbOn
    ControlTileType.BATTERY_SAVER -> Icons.Rounded.BatterySaver
    ControlTileType.ROTATE -> Icons.Rounded.ScreenRotation
    ControlTileType.FLASHLIGHT -> Icons.Rounded.FlashlightOn
    ControlTileType.AETHER_STUDIO -> Icons.Rounded.Palette
    ControlTileType.AETHER_NOTES -> Icons.Rounded.Description
    ControlTileType.AETHER_FLOW -> Icons.Rounded.Schedule
    ControlTileType.AETHER_WEATHER -> Icons.Rounded.Cloud
    ControlTileType.LOCK_PREVIEW -> Icons.Rounded.Lock
    ControlTileType.SETTINGS -> Icons.Rounded.Settings
}

private fun sendMediaKey(audioManager: AudioManager?, keyCode: Int) {
    if (audioManager == null) return
    audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
    audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
}

private fun toggleTorch(context: Context, enable: Boolean, onMessage: (String) -> Unit): Boolean {
    return try {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        val id = cm?.cameraIdList?.firstOrNull() ?: run {
            onMessage("No flashlight hardware detected.")
            return false
        }
        cm.setTorchMode(id, enable)
        onMessage(if (enable) "Flashlight on." else "Flashlight off.")
        enable
    } catch (_: Exception) {
        onMessage("Could not toggle flashlight.")
        false
    }
}

private fun openSystemPanel(context: Context, tile: ControlTileType, onMessage: (String) -> Unit) {
    val intent = when (tile) {
        ControlTileType.WIFI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_WIFI)
        } else Intent(Settings.ACTION_WIFI_SETTINGS)
        ControlTileType.BLUETOOTH -> Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
        ControlTileType.AIRPLANE -> Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
        ControlTileType.DND -> Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
        ControlTileType.BATTERY_SAVER -> Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
        ControlTileType.ROTATE -> Intent(Settings.ACTION_DISPLAY_SETTINGS)
        else -> null
    } ?: return
    try {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (_: Exception) {
        onMessage("System panel unavailable on this device.")
    }
}

private fun launchOrWarn(context: Context, pkg: String, name: String, onMessage: (String) -> Unit) {
    val intent = context.packageManager.getLaunchIntentForPackage(pkg)
    if (intent != null) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } else {
        onMessage("$name is not installed on this device.")
    }
}
