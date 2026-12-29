package com.aether.os.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class OemSkin {
    PIXEL_AOSP,
    SAMSUNG_ONE_UI,
    XIAOMI_HYPEROS,
    HONOR_MAGICOS,
    OPPO_COLOROS,
    ONEPLUS_OXYGENOS,
    OTHER
}

@Serializable
enum class AetherPermissionType {
    POST_NOTIFICATIONS,
    SYSTEM_ALERT_WINDOW,
    USAGE_ACCESS,
    BATTERY_OPTIMIZATION_EXEMPT,
    EXACT_ALARMS,
    ACCESSIBILITY_SERVICE
}

@Serializable
enum class PermissionGrantStatus {
    GRANTED,
    DENIED,
    NOT_REQUIRED,
    SPECIAL_SETTINGS_REQUIRED
}

@Serializable
data class AetherPermissionState(
    val type: AetherPermissionType,
    val title: String,
    val rationale: String,
    val status: PermissionGrantStatus,
    val isOptional: Boolean = true
)

@Serializable
data class PlatformCapabilitiesSnapshot(
    val sdkInt: Int,
    val androidRelease: String,
    val manufacturer: String,
    val model: String,
    val oemSkin: OemSkin,
    val supportsRenderEffectBlur: Boolean,
    val isBatterySaverActive: Boolean,
    val isLowRamDevice: Boolean,
    val systemAnimationsDisabled: Boolean,
    val knownOemLimitations: List<String>
)

@Serializable
data class PerformanceSnapshot(
    val avgFrameTimeMs: Float,
    val jankFramePercent: Float,
    val sampledFrames: Int,
    val usedMemoryMb: Long,
    val maxMemoryMb: Long,
    val recommendedGlassMode: GlassRenderMode
)

@Serializable
data class AetherErrorRecord(
    val id: String,
    val timestampMs: Long,
    val code: String,
    val message: String,
    val source: String,
    val recoverable: Boolean
)

sealed interface AetherError {
    val code: String
    val userMessage: String
    val recoverable: Boolean

    data class PermissionDenied(
        val permission: AetherPermissionType,
        override val userMessage: String = "Permission is required for this feature."
    ) : AetherError {
        override val code: String = "PERMISSION_DENIED"
        override val recoverable: Boolean = true
    }

    data class UnsupportedPlatform(
        val minRequiredSdk: Int,
        override val userMessage: String = "This visual effect is gracefully downgraded on your Android version."
    ) : AetherError {
        override val code: String = "UNSUPPORTED_PLATFORM"
        override val recoverable: Boolean = true
    }

    data class StorageFailure(
        override val userMessage: String = "Settings could not be read or saved. Defaults are active."
    ) : AetherError {
        override val code: String = "STORAGE_FAILURE"
        override val recoverable: Boolean = true
    }

    data class AppNotInstalled(
        val packageName: String,
        override val userMessage: String = "This Aether app is not installed on this device yet."
    ) : AetherError {
        override val code: String = "APP_NOT_INSTALLED"
        override val recoverable: Boolean = true
    }

    data class Unexpected(
        override val userMessage: String = "Something unexpected happened. Aether stayed running safely.",
        val causeMessage: String? = null
    ) : AetherError {
        override val code: String = "UNEXPECTED_ERROR"
        override val recoverable: Boolean = true
    }
}

sealed interface AetherResult<out T> {
    data class Success<T>(val data: T) : AetherResult<T>
    data class Failure(val error: AetherError) : AetherResult<Nothing>
}
