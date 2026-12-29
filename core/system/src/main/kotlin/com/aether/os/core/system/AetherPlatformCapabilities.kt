package com.aether.os.core.system

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import com.aether.os.core.model.OemSkin
import com.aether.os.core.model.PlatformCapabilitiesSnapshot
import java.util.Locale

class AetherPlatformCapabilities(private val context: Context) {

    fun capture(): PlatformCapabilitiesSnapshot {
        val manufacturer = Build.MANUFACTURER.orEmpty()
        val model = Build.MODEL.orEmpty()
        val oem = detectOemSkin(manufacturer, Build.BRAND.orEmpty())
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager

        val isBatterySaver = powerManager?.isPowerSaveMode == true
        val isLowRam = activityManager?.isLowRamDevice == true
        val animScale = try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        } catch (_: Exception) {
            1f
        }

        val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !isLowRam

        return PlatformCapabilitiesSnapshot(
            sdkInt = Build.VERSION.SDK_INT,
            androidRelease = Build.VERSION.RELEASE ?: "Unknown",
            manufacturer = manufacturer.ifBlank { "Unknown" },
            model = model.ifBlank { "Android Device" },
            oemSkin = oem,
            supportsRenderEffectBlur = supportsBlur,
            isBatterySaverActive = isBatterySaver,
            isLowRamDevice = isLowRam,
            systemAnimationsDisabled = animScale == 0f,
            knownOemLimitations = limitationsFor(oem)
        )
    }

    private fun detectOemSkin(manufacturer: String, brand: String): OemSkin {
        val combined = "$manufacturer $brand".lowercase(Locale.US)
        return when {
            combined.contains("samsung") -> OemSkin.SAMSUNG_ONE_UI
            combined.contains("xiaomi") || combined.contains("redmi") || combined.contains("poco") ->
                OemSkin.XIAOMI_HYPEROS
            combined.contains("honor") -> OemSkin.HONOR_MAGICOS
            combined.contains("oneplus") -> OemSkin.ONEPLUS_OXYGENOS
            combined.contains("oppo") || combined.contains("realme") -> OemSkin.OPPO_COLOROS
            combined.contains("google") -> OemSkin.PIXEL_AOSP
            else -> OemSkin.OTHER
        }
    }

    private fun limitationsFor(oem: OemSkin): List<String> = when (oem) {
        OemSkin.SAMSUNG_ONE_UI -> listOf(
            "One UI limits third-party live blur behind system panels; Aether uses layered Compose blur inside its own surfaces.",
            "Aggressive Sleeping Apps policies can pause background sync unless Aether is set to Unrestricted battery.",
            "Predictive back & gesture pill padding must respect One UI navigation bar insets."
        )
        OemSkin.XIAOMI_HYPEROS -> listOf(
            "HyperOS MIUI Optimization & battery saver may kill background services or overlay windows aggressively.",
            "Autostart and 'Display pop-up windows while running in background' require manual user toggle in App Info.",
            "Cross-window blur may be throttled on mid-range Snapdragon/Dimensity devices; frosted fallback handles this cleanly."
        )
        OemSkin.HONOR_MAGICOS -> listOf(
            "MagicOS Power Genius may terminate persistent services unless added to Manual App Launch management.",
            "System notification shade and lock screen cannot be replaced without root; Aether layers cleanly inside its own shell & widgets.",
            "Window inset handling on MagicOS curved displays should use safe Drawing/SystemBar padding."
        )
        OemSkin.PIXEL_AOSP -> listOf(
            "Closest to reference Android behavior with predictable RenderEffect blur on API 31+.",
            "System lock screen, Quick Settings, and status bar remain owned by SystemUI (non-root limitation)."
        )
        OemSkin.OPPO_COLOROS, OemSkin.ONEPLUS_OXYGENOS -> listOf(
            "Auto-launch and background freeze rules can suspend scheduled theme or widget updates.",
            "Allowlist Aether in battery settings for consistent ecosystem syncing."
        )
        OemSkin.OTHER -> listOf(
            "Live blur requires Android 12 (API 31) and non-low-RAM hardware; frosted fallback activates automatically elsewhere.",
            "System UI surfaces (lock screen, Quick Settings) cannot be replaced without root or custom ROM."
        )
    }
}
