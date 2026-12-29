package com.aether.os.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aether.os.core.model.AetherError
import com.aether.os.core.model.AetherResult
import com.aether.os.core.model.AetherSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.aetherSettingsStore: DataStore<Preferences> by preferencesDataStore(
    name = "aether_os_settings"
)

interface AetherSettingsRepository {
    val settingsFlow: Flow<AetherSettings>
    suspend fun update(transform: (AetherSettings) -> AetherSettings): AetherResult<AetherSettings>
    suspend fun resetToDefaults(): AetherResult<AetherSettings>
}

class DataStoreAetherSettingsRepository(
    private val context: Context
) : AetherSettingsRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val settingsKey = stringPreferencesKey("settings_json_v1")

    override val settingsFlow: Flow<AetherSettings> = context.aetherSettingsStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs ->
            val raw = prefs[settingsKey]
            if (raw.isNullOrBlank()) AetherSettings() else decodeSafely(raw)
        }

    override suspend fun update(
        transform: (AetherSettings) -> AetherSettings
    ): AetherResult<AetherSettings> {
        return try {
            var updated = AetherSettings()
            context.aetherSettingsStore.edit { prefs ->
                val current = prefs[settingsKey]?.let(::decodeSafely) ?: AetherSettings()
                updated = transform(current).clamped()
                prefs[settingsKey] = json.encodeToString(updated)
            }
            AetherResult.Success(updated)
        } catch (_: Exception) {
            AetherResult.Failure(AetherError.StorageFailure())
        }
    }

    override suspend fun resetToDefaults(): AetherResult<AetherSettings> =
        update { AetherSettings() }

    private fun decodeSafely(raw: String): AetherSettings {
        return try {
            json.decodeFromString<AetherSettings>(raw).clamped()
        } catch (_: Exception) {
            AetherSettings()
        }
    }
}
