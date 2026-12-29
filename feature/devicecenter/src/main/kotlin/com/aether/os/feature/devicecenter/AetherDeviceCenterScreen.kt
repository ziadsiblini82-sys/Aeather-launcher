package com.aether.os.feature.devicecenter

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aether.os.core.designsystem.AetherButton
import com.aether.os.core.designsystem.AetherButtonVariant
import com.aether.os.core.designsystem.AetherCard
import com.aether.os.core.designsystem.AetherMetricTile
import com.aether.os.core.designsystem.AetherSectionHeader
import com.aether.os.core.designsystem.AetherStatusBadge
import com.aether.os.core.designsystem.AetherSwitchRow
import com.aether.os.core.model.AetherDeviceCenterConfig
import com.aether.os.core.model.ModuleLifecycleMode
import com.aether.os.core.theme.AetherSpacing
import com.aether.os.core.theme.AetherThemeDefaults
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DeviceScanSnapshot(
    val timestampMs: Long,
    val storageTotalGb: Double,
    val storageUsedGb: Double,
    val storageFreeGb: Double,
    val ramTotalMb: Long,
    val ramUsedMb: Long,
    val ramAvailMb: Long,
    val isLowRam: Boolean,
    val batteryPercent: Int,
    val batteryCharging: Boolean,
    val batteryTempC: Double,
    val batteryVoltageMv: Int,
    val batteryTech: String,
    val networkTransport: String,
    val networkMetered: Boolean,
    val downKbps: Int,
    val upKbps: Int,
    val cpuCores: Int,
    val abis: String,
    val installedAppCount: Int
)

private fun captureDeviceSnapshot(context: Context): DeviceScanSnapshot {
    // Storage
    val stat = try {
        StatFs(Environment.getDataDirectory().path)
    } catch (_: Exception) {
        null
    }
    val totalBytes = stat?.totalBytes ?: 0L
    val availBytes = stat?.availableBytes ?: 0L
    val usedBytes = (totalBytes - availBytes).coerceAtLeast(0L)
    val gb = 1024.0 * 1024.0 * 1024.0

    // Memory
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    am?.getMemoryInfo(memInfo)
    val mb = 1024L * 1024L
    val ramTotal = memInfo.totalMem / mb
    val ramAvail = memInfo.availMem / mb
    val ramUsed = (ramTotal - ramAvail).coerceAtLeast(0L)

    // Battery
    val batIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = batIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = (batIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100).coerceAtLeast(1)
    val pct = if (level >= 0) (level * 100) / scale else 0
    val status = batIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    val tempC = (batIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10.0
    val voltageMv = batIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
    val tech = batIntent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY).orEmpty().ifBlank { "Unknown" }

    // Network
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val active = cm?.activeNetwork
    val caps = active?.let { cm.getNetworkCapabilities(it) }
    val transport = when {
        caps == null -> "Offline"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        else -> "Connected"
    }
    val metered = cm?.isActiveNetworkMetered == true
    val downKbps = caps?.linkDownstreamBandwidthKbps ?: 0
    val upKbps = caps?.linkUpstreamBandwidthKbps ?: 0

    // Apps count
    val appCount = try {
        context.packageManager.getInstalledApplications(0).size
    } catch (_: Exception) {
        0
    }

    return DeviceScanSnapshot(
        timestampMs = System.currentTimeMillis(),
        storageTotalGb = totalBytes / gb,
        storageUsedGb = usedBytes / gb,
        storageFreeGb = availBytes / gb,
        ramTotalMb = ramTotal,
        ramUsedMb = ramUsed,
        ramAvailMb = ramAvail,
        isLowRam = memInfo.lowMemory,
        batteryPercent = pct,
        batteryCharging = charging,
        batteryTempC = tempC,
        batteryVoltageMv = voltageMv,
        batteryTech = tech,
        networkTransport = transport,
        networkMetered = metered,
        downKbps = downKbps,
        upKbps = upKbps,
        cpuCores = Runtime.getRuntime().availableProcessors(),
        abis = Build.SUPPORTED_ABIS.joinToString(", "),
        installedAppCount = appCount
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AetherDeviceCenterScreen(
    config: AetherDeviceCenterConfig,
    lifecycleMode: ModuleLifecycleMode,
    onUpdateConfig: (AetherDeviceCenterConfig) -> Unit,
    onOpenModules: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = AetherThemeDefaults.palette

    if (lifecycleMode == ModuleLifecycleMode.DISABLED) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(AetherSpacing.screenHorizontal, AetherSpacing.xl)
        ) {
            item {
                AetherCard {
                    AetherStatusBadge("Disabled", palette.textSecondary)
                    Text("Device Center is Disabled", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
                    Text(
                        "No scans or monitoring are running. Re-enable anytime inside Aether Modules.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    AetherButton("Open Aether Modules", onClick = onOpenModules, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        return
    }

    var snapshot by remember { mutableStateOf(captureDeviceSnapshot(context)) }
    val scanTime = remember(snapshot.timestampMs) {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(snapshot.timestampMs))
    }

    val storageFraction = if (snapshot.storageTotalGb > 0.0) {
        (snapshot.storageUsedGb / snapshot.storageTotalGb).toFloat().coerceIn(0f, 1f)
    } else 0f

    val ramFraction = if (snapshot.ramTotalMb > 0L) {
        (snapshot.ramUsedMb.toFloat() / snapshot.ramTotalMb.toFloat()).coerceIn(0f, 1f)
    } else 0f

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
        verticalArrangement = Arrangement.spacedBy(AetherSpacing.md)
    ) {
        item {
            AetherSectionHeader(
                title = "Device Center",
                subtitle = "On-demand diagnostics · Last scan $scanTime",
                trailing = {
                    AetherButton(
                        text = "Scan",
                        onClick = {
                            snapshot = captureDeviceSnapshot(context)
                            onShowMessage("Manual diagnostic scan completed.")
                        },
                        leadingIcon = Icons.Rounded.Refresh
                    )
                }
            )
        }

        // Top KPI tiles
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AetherMetricTile("Storage Free", "${"%.1f".format(snapshot.storageFreeGb)} GB", Icons.Rounded.Storage, modifier = Modifier.weight(1f))
                AetherMetricTile("RAM Avail", "${snapshot.ramAvailMb} MB", Icons.Rounded.Memory, accentColor = palette.accentSecondary, modifier = Modifier.weight(1f))
                AetherMetricTile("Battery", "${snapshot.batteryPercent}%", Icons.Rounded.BatteryChargingFull, accentColor = palette.success, modifier = Modifier.weight(1f))
            }
        }

        if (config.showStorageBreakdown) {
            item {
                AetherCard {
                    Text("Storage Breakdown", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    UsageBar(fraction = storageFraction, activeColor = palette.accent, trackColor = palette.surfaceElevated)
                    InfoLine("Total Capacity", "${"%.1f".format(snapshot.storageTotalGb)} GB")
                    InfoLine("Used", "${"%.1f".format(snapshot.storageUsedGb)} GB")
                    InfoLine("Available", "${"%.1f".format(snapshot.storageFreeGb)} GB")
                }
            }
        }

        if (config.showMemoryGraph) {
            item {
                AetherCard {
                    Text("Memory (RAM)", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    UsageBar(fraction = ramFraction, activeColor = palette.accentSecondary, trackColor = palette.surfaceElevated)
                    InfoLine("Total RAM", "${snapshot.ramTotalMb} MB")
                    InfoLine("Used RAM", "${snapshot.ramUsedMb} MB")
                    InfoLine("Available RAM", "${snapshot.ramAvailMb} MB")
                    InfoLine("Low-Memory State", if (snapshot.isLowRam) "Yes" else "Normal")
                    Text(
                        "Aether never kills other apps or claims fake RAM boosts. Use the Lite profile on 3–4 GB RAM devices.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        }

        if (config.showBatteryDetails) {
            item {
                AetherCard {
                    Text("Battery Details", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    InfoLine("Level", "${snapshot.batteryPercent}% (${if (snapshot.batteryCharging) "Charging" else "Discharging"})")
                    InfoLine("Temperature", "${"%.1f".format(snapshot.batteryTempC)} °C")
                    InfoLine("Voltage", "${snapshot.batteryVoltageMv} mV")
                    InfoLine("Technology", snapshot.batteryTech)
                }
            }
        }

        if (config.showNetworkInfo) {
            item {
                AetherCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        androidx.compose.material3.Icon(Icons.Rounded.NetworkCheck, null, tint = palette.accent)
                        Text("Network Information", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    }
                    InfoLine("Transport", snapshot.networkTransport)
                    InfoLine("Metered", if (snapshot.networkMetered) "Yes" else "No")
                    InfoLine("Est. Down / Up", "${snapshot.downKbps} / ${snapshot.upKbps} Kbps")
                }
            }
        }

        if (config.showCpuGpuInfo) {
            item {
                AetherCard {
                    Text("Device, CPU & GPU Info", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    InfoLine("Model", "${Build.MANUFACTURER} ${Build.MODEL}")
                    InfoLine("Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                    InfoLine("Security Patch", Build.VERSION.SECURITY_PATCH ?: "Unknown")
                    InfoLine("CPU Cores", "${snapshot.cpuCores}")
                    InfoLine("ABIs", snapshot.abis)
                    InfoLine("Installed Apps", "${snapshot.installedAppCount}")
                    Text(
                        "Android restricts unprivileged apps from reading live per-core CPU frequencies and GPU utilization without root.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        }

        // Settings shortcuts (no silent system edits!)
        item {
            AetherCard {
                Text("System Shortcuts", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShortcutButton("Storage", Settings.ACTION_INTERNAL_STORAGE_SETTINGS, context, onShowMessage)
                    ShortcutButton("Battery", Settings.ACTION_BATTERY_SAVER_SETTINGS, context, onShowMessage)
                    ShortcutButton("Network", Settings.ACTION_WIRELESS_SETTINGS, context, onShowMessage)
                    ShortcutButton("Apps", Settings.ACTION_APPLICATION_SETTINGS, context, onShowMessage)
                }
                Spacer(Modifier.height(4.dp))
                AetherSwitchRow(
                    title = "Continuous Monitoring (Off by Default)",
                    subtitle = "Manual-only mode avoids background battery & RAM usage",
                    checked = config.continuousMonitoringEnabled,
                    onCheckedChange = {
                        onUpdateConfig(config.copy(continuousMonitoringEnabled = it, manualScanOnly = !it))
                    }
                )
            }
        }
    }
}

@Composable
private fun UsageBar(fraction: Float, activeColor: Color, trackColor: Color) {
    Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
        val r = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(color = trackColor, size = size, cornerRadius = r)
        drawRoundRect(
            color = activeColor,
            size = Size(width = size.width * fraction.coerceIn(0f, 1f), height = size.height),
            cornerRadius = r
        )
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    val palette = AetherThemeDefaults.palette
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
        Text(value, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
    }
}

@Composable
private fun ShortcutButton(
    label: String,
    action: String,
    context: Context,
    onShowMessage: (String) -> Unit
) {
    AetherButton(
        text = label,
        onClick = {
            try {
                context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
                onShowMessage("Could not open $label settings.")
            }
        },
        variant = AetherButtonVariant.GLASS
    )
}
