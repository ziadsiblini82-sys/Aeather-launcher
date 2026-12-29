package com.aether.os.core.system

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.aether.os.core.model.AetherPermissionState
import com.aether.os.core.model.AetherPermissionType
import com.aether.os.core.model.PermissionGrantStatus

class AetherPermissionManager(private val context: Context) {

    fun snapshot(): List<AetherPermissionState> = listOf(
        notificationsState(),
        overlayState(),
        batteryOptimizationState(),
        exactAlarmState()
    )

    private fun notificationsState(): AetherPermissionState {
        val status = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) PermissionGrantStatus.GRANTED else PermissionGrantStatus.DENIED
        } else {
            PermissionGrantStatus.NOT_REQUIRED
        }
        return AetherPermissionState(
            type = AetherPermissionType.POST_NOTIFICATIONS,
            title = "Notifications",
            rationale = "Used for ecosystem reminders, focus alerts, and optional live status updates.",
            status = status,
            isOptional = true
        )
    }

    private fun overlayState(): AetherPermissionState {
        val granted = Settings.canDrawOverlays(context)
        return AetherPermissionState(
            type = AetherPermissionType.SYSTEM_ALERT_WINDOW,
            title = "Display Over Other Apps",
            rationale = "Optional for future floating quick-capture bubbles and edge controls.",
            status = if (granted) PermissionGrantStatus.GRANTED else PermissionGrantStatus.SPECIAL_SETTINGS_REQUIRED,
            isOptional = true
        )
    }

    private fun batteryOptimizationState(): AetherPermissionState {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val exempt = pm?.isIgnoringBatteryOptimizations(context.packageName) == true
        return AetherPermissionState(
            type = AetherPermissionType.BATTERY_OPTIMIZATION_EXEMPT,
            title = "Unrestricted Battery",
            rationale = "Prevents One UI, HyperOS, and MagicOS from pausing scheduled theme updates.",
            status = if (exempt) PermissionGrantStatus.GRANTED else PermissionGrantStatus.SPECIAL_SETTINGS_REQUIRED,
            isOptional = true
        )
    }

    private fun exactAlarmState(): AetherPermissionState {
        val status = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            if (am?.canScheduleExactAlarms() == true) PermissionGrantStatus.GRANTED
            else PermissionGrantStatus.SPECIAL_SETTINGS_REQUIRED
        } else {
            PermissionGrantStatus.NOT_REQUIRED
        }
        return AetherPermissionState(
            type = AetherPermissionType.EXACT_ALARMS,
            title = "Exact Alarms",
            rationale = "Optional for precise scheduled day/night theme transitions.",
            status = status,
            isOptional = true
        )
    }

    fun buildSettingsIntent(type: AetherPermissionType): Intent? {
        val packageUri = Uri.parse("package:${context.packageName}")
        return when (type) {
            AetherPermissionType.SYSTEM_ALERT_WINDOW ->
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, packageUri)
            AetherPermissionType.BATTERY_OPTIMIZATION_EXEMPT ->
                Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, packageUri)
            AetherPermissionType.EXACT_ALARMS ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, packageUri)
                } else null
            AetherPermissionType.POST_NOTIFICATIONS ->
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
            AetherPermissionType.USAGE_ACCESS ->
                Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            AetherPermissionType.ACCESSIBILITY_SERVICE ->
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        }?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
