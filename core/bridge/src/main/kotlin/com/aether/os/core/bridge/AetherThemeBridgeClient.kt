package com.aether.os.core.bridge

import android.content.Context
import android.net.Uri
import com.aether.os.core.model.AetherThemeBundle
import com.aether.os.core.model.AetherThemeContract
import kotlinx.serialization.json.Json

/**
 * Lightweight, zero-root Theme Bridge client for standalone Aether apps:
 * - Aether Weather (com.aether.weather)
 * - Aether Notes   (com.aether.notes)
 * - Aether Flow    (com.aether.flow)
 *
 * Returns null gracefully if Aether OS is not installed or has not published a bundle yet,
 * so standalone apps continue operating normally with their own local themes.
 */
data class ActiveBridgeTheme(
    val themeId: String,
    val bundle: AetherThemeBundle?,
    val updatedAtMs: Long
)

object AetherThemeBridgeClient {
    private val json = Json { ignoreUnknownKeys = true }

    fun readActiveTheme(context: Context): ActiveBridgeTheme? {
        return try {
            val uri = Uri.parse(AetherThemeContract.ACTIVE_URI)
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return null
                val themeIdx = cursor.getColumnIndex(AetherThemeContract.COLUMN_THEME_ID)
                val bundleIdx = cursor.getColumnIndex(AetherThemeContract.COLUMN_BUNDLE_JSON)
                val updatedIdx = cursor.getColumnIndex(AetherThemeContract.COLUMN_UPDATED_AT)

                val themeId = if (themeIdx >= 0) cursor.getString(themeIdx) ?: "midnight" else "midnight"
                val rawJson = if (bundleIdx >= 0) cursor.getString(bundleIdx) else null
                val updatedAt = if (updatedIdx >= 0) cursor.getLong(updatedIdx) else 0L

                val bundle = if (!rawJson.isNullOrBlank() && rawJson.trim() != "{}") {
                    try {
                        json.decodeFromString<AetherThemeBundle>(rawJson)
                    } catch (_: Exception) {
                        null
                    }
                } else null

                ActiveBridgeTheme(
                    themeId = themeId,
                    bundle = bundle,
                    updatedAtMs = updatedAt
                )
            }
        } catch (_: Exception) {
            null
        }
    }
}
