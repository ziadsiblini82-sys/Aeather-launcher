package com.aether.os.feature.studio

import com.aether.os.core.model.AetherResult
import com.aether.os.core.model.AetherError
import com.aether.os.core.model.AetherThemeBundle
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object AetherThemeBundleCodec {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun exportJson(bundle: AetherThemeBundle): String = json.encodeToString(bundle)

    fun importJson(raw: String): AetherResult<AetherThemeBundle> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return AetherResult.Failure(AetherError.StorageFailure("Theme JSON cannot be empty."))
        }
        return try {
            val decoded = json.decodeFromString<AetherThemeBundle>(trimmed)
            if (decoded.name.isBlank()) {
                return AetherResult.Failure(AetherError.StorageFailure("Theme bundle is missing a name."))
            }
            AetherResult.Success(
                decoded.copy(
                    glass = decoded.glass.clamped(),
                    defaultIconStyle = decoded.defaultIconStyle.clamped()
                )
            )
        } catch (_: Exception) {
            AetherResult.Failure(AetherError.StorageFailure("Invalid Aether Theme Bundle JSON."))
        }
    }
}
