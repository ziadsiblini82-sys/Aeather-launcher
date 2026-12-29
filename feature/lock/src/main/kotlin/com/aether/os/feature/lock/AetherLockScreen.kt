package com.aether.os.feature.lock

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.provider.MediaStore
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherChip
import com.aether.os.core.designsystem.AetherGlassSurface
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherSliderRow
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.designsystem.AetherSwitchRow
import com.aether.os.core.model.AetherLockConfig
import com.aether.os.core.model.AetherWallpaperPresets
import com.aether.os.core.model.LockClockPosition
import com.aether.os.core.model.LockClockStyle
import com.aether.os.core.model.LockDateFormat
import com.aether.os.core.model.LockShortcutType
import com.aether.os.core.theme.AetherColorMath
import com.aether.os.core.theme.AetherRadii
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeDefaults
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AetherLockPreviewCanvas(
    config: AetherLockConfig,
    modifier: Modifier = Modifier,
    onShortcutTap: (LockShortcutType) -> Unit = {}
) {
    val palette = AetherThemeDefaults.palette
    val preset = AetherWallpaperPresets.findById(config.wallpaperPresetId)

    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val timeStr = remember(nowMs) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMs)) }
    val dateStr = remember(nowMs, config.dateFormat) {
        val pattern = when (config.dateFormat) {
            LockDateFormat.FULL_WEEKDAY -> "EEEE, MMM d"
            LockDateFormat.COMPACT -> "EEE d MMM"
            LockDateFormat.ISO -> "yyyy-MM-dd"
        }
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(nowMs))
    }

    val verticalArrangement = when (config.clockPosition) {
        LockClockPosition.TOP -> Arrangement.Top
        LockClockPosition.CENTER -> Arrangement.Center
        LockClockPosition.BOTTOM -> Arrangement.Bottom
    }
    val horizontalAlignment = if (config.clockStyle == LockClockStyle.COMPACT_LEFT) {
        Alignment.Start
    } else {
        Alignment.CenterHorizontally
    }
    val clockFont = when (config.clockStyle) {
        LockClockStyle.EDITORIAL -> FontFamily.Serif
        else -> FontFamily.SansSerif
    }
    val clockWeight = if (config.boldClock) FontWeight.Bold else FontWeight.Light
    val clockSize = (if (config.clockStyle == LockClockStyle.STACKED_MINIMAL) 58f else 52f) * config.clockScale

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(AetherRadii.xl))
            .background(
                Brush.verticalGradient(
                    listOf(
                        AetherColorMath.parseHex(preset.startHex),
                        AetherColorMath.parseHex(preset.midHex),
                        AetherColorMath.parseHex(preset.endHex)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(AetherRadii.xl))
            .padding(20.dp)
    ) {
        // Subtle depth orb
        if (config.depthEffectEnabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(180.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                palette.accent.copy(alpha = 0.28f * config.glassIntensity),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = verticalArrangement,
                horizontalAlignment = horizontalAlignment
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Native Keyguard Protected",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                if (config.clockStyle == LockClockStyle.LIQUID_GLASS) {
                    AetherGlassSurface(
                        cornerRadius = AetherRadii.lg,
                        contentPadding = 12.dp
                    ) {
                        Text(
                            text = timeStr,
                            fontSize = clockSize.sp,
                            fontWeight = clockWeight,
                            fontFamily = clockFont,
                            color = palette.textPrimary
                        )
                    }
                } else {
                    Text(
                        text = if (config.clockStyle == LockClockStyle.STACKED_MINIMAL) {
                            timeStr.replace(":", "\n")
                        } else timeStr,
                        fontSize = clockSize.sp,
                        lineHeight = (clockSize * 0.96f).sp,
                        fontWeight = clockWeight,
                        fontFamily = clockFont,
                        color = Color.White
                    )
                }

                if (config.showWeatherStrip) {
                    Spacer(Modifier.height(10.dp))
                    AetherGlassSurface(cornerRadius = AetherRadii.pill, contentPadding = 8.dp) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Cloud, null, tint = palette.accent, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Aether Weather Bridge Ready",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textPrimary
                            )
                        }
                    }
                }

                if (config.showQuickWidgets) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AetherGlassSurface(cornerRadius = AetherRadii.md, contentPadding = 10.dp) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Rounded.Description, null, tint = palette.accent, modifier = Modifier.size(15.dp))
                                Text("Notes", style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                            }
                        }
                        AetherGlassSurface(cornerRadius = AetherRadii.md, contentPadding = 10.dp) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Rounded.Schedule, null, tint = palette.accentSecondary, modifier = Modifier.size(15.dp))
                                Text("Flow", style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                            }
                        }
                    }
                }
            }

            // Bottom Lock Shortcuts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShortcutCircle(config.leftShortcut) { onShortcutTap(config.leftShortcut) }
                Text(
                    text = "Native Unlock Preserved",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
                ShortcutCircle(config.rightShortcut) { onShortcutTap(config.rightShortcut) }
            }
        }
    }
}

@Composable
private fun ShortcutCircle(type: LockShortcutType, onClick: () -> Unit) {
    val icon = when (type) {
        LockShortcutType.CAMERA -> Icons.Rounded.CameraAlt
        LockShortcutType.FLASHLIGHT -> Icons.Rounded.FlashlightOn
        LockShortcutType.AETHER_NOTES -> Icons.Rounded.Description
        LockShortcutType.AETHER_FLOW -> Icons.Rounded.Schedule
        LockShortcutType.UNLOCK -> Icons.Rounded.LockOpen
    }
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.35f))
            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = type.name, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AetherLockSettingsScreen(
    config: AetherLockConfig,
    onUpdateConfig: (AetherLockConfig) -> Unit,
    onLaunchFullPreview: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = AetherThemeDefaults.palette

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
                title = "Aether Lock",
                subtitle = "Customizable lock experience preserving native Android security",
                trailing = {
                    AetherButton(
                        text = "Full Preview",
                        onClick = onLaunchFullPreview,
                        variant = AetherButtonVariant.GLASS
                    )
                }
            )
        }

        // Interactive live preview
        item {
            AetherLockPreviewCanvas(
                config = config,
                modifier = Modifier.height(340.dp),
                onShortcutTap = { shortcut ->
                    handleLockShortcut(context, shortcut, onShowMessage)
                }
            )
        }

        // Clock & Position Customization
        item {
            AetherCard {
                Text("Clock Style", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LockClockStyle.entries.forEach { style ->
                        AetherChip(
                            label = style.name.replace('_', ' '),
                            selected = config.clockStyle == style,
                            onClick = { onUpdateConfig(config.copy(clockStyle = style)) }
                        )
                    }
                }
                Text("Clock Position", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LockClockPosition.entries.forEach { pos ->
                        AetherChip(
                            label = pos.name,
                            selected = config.clockPosition == pos,
                            onClick = { onUpdateConfig(config.copy(clockPosition = pos)) }
                        )
                    }
                }
                Text("Date Format", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LockDateFormat.entries.forEach { fmt ->
                        AetherChip(
                            label = fmt.name.replace('_', ' '),
                            selected = config.dateFormat == fmt,
                            onClick = { onUpdateConfig(config.copy(dateFormat = fmt)) }
                        )
                    }
                }
                AetherSliderRow(
                    label = "Clock Scale",
                    valueLabel = "${(config.clockScale * 100).toInt()}%",
                    value = config.clockScale,
                    valueRange = 0.75f..1.35f,
                    onValueChange = { onUpdateConfig(config.copy(clockScale = it)) }
                )
                AetherSwitchRow(
                    title = "Bold Clock Font",
                    checked = config.boldClock,
                    onCheckedChange = { onUpdateConfig(config.copy(boldClock = it)) }
                )
            }
        }

        // Wallpaper, Depth & Widgets
        item {
            AetherCard {
                Text("Wallpaper & Materials", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AetherWallpaperPresets.all.forEach { preset ->
                        AetherChip(
                            label = preset.name,
                            selected = config.wallpaperPresetId == preset.id,
                            onClick = { onUpdateConfig(config.copy(wallpaperPresetId = preset.id)) }
                        )
                    }
                }
                AetherSliderRow(
                    label = "Glass Intensity",
                    valueLabel = "${(config.glassIntensity * 100).toInt()}%",
                    value = config.glassIntensity,
                    onValueChange = { onUpdateConfig(config.copy(glassIntensity = it)) }
                )
                AetherSwitchRow(
                    title = "Weather Strip",
                    checked = config.showWeatherStrip,
                    onCheckedChange = { onUpdateConfig(config.copy(showWeatherStrip = it)) }
                )
                AetherSwitchRow(
                    title = "Quick Ecosystem Widgets",
                    checked = config.showQuickWidgets,
                    onCheckedChange = { onUpdateConfig(config.copy(showQuickWidgets = it)) }
                )
                AetherSwitchRow(
                    title = "Depth Aura Effect",
                    checked = config.depthEffectEnabled,
                    onCheckedChange = { onUpdateConfig(config.copy(depthEffectEnabled = it)) }
                )
            }
        }

        // Honest Android Security & API Boundary Disclosure
        item {
            AetherCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Security, null, tint = palette.warning, modifier = Modifier.size(20.dp))
                    Text("Android Lock-Screen API Boundaries", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                }
                AetherStatusBadge("Native PIN / Biometrics Always Preserved", palette.success)
                Text(
                    text = "Supported without root:\n" +
                        "• Custom ambient preview & opt-in full-screen showWhenLocked presentation.\n" +
                        "• Clock style/position/font, date format, glass materials, wallpapers, and weather/ecosystem cards.\n" +
                        "• Quick camera & flashlight shortcuts using standard Android intents/CameraManager.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Text(
                    text = "Not permitted for ordinary third-party apps:\n" +
                        "• Replacing Android's secure Keyguard, PIN, password, pattern, or biometric prompt.\n" +
                        "• Intercepting the hardware Power button or rendering over protected system authentication dialogs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }
    }
}

fun handleLockShortcut(
    context: Context,
    shortcut: LockShortcutType,
    onMessage: (String) -> Unit
) {
    try {
        when (shortcut) {
            LockShortcutType.CAMERA -> {
                val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
            LockShortcutType.FLASHLIGHT -> {
                val cam = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
                val id = cam?.cameraIdList?.firstOrNull()
                if (id != null) {
                    cam.setTorchMode(id, true)
                    onMessage("Flashlight enabled.")
                } else {
                    onMessage("No flash unit available.")
                }
            }
            LockShortcutType.AETHER_NOTES -> {
                val intent = context.packageManager.getLaunchIntentForPackage("com.aether.notes")
                if (intent != null) context.startActivity(intent)
                else onMessage("Aether Notes is not installed yet.")
            }
            LockShortcutType.AETHER_FLOW -> {
                val intent = context.packageManager.getLaunchIntentForPackage("com.aether.flow")
                if (intent != null) context.startActivity(intent)
                else onMessage("Aether Flow is not installed yet.")
            }
            LockShortcutType.UNLOCK -> onMessage("Swiping to native Android authentication.")
        }
    } catch (_: Exception) {
        onMessage("Shortcut action is unavailable on this device.")
    }
}
