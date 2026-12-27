package com.shadowguarda.velox.core.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.shadowguarda.velox.core.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.veloxDataStore: DataStore<Preferences> by preferencesDataStore(name = "velox_prefs")

data class VeloxSettings(
    val apiBaseUrl: String = "",
    val cdnBaseUrl: String = "",
    val apiKey: String = "",
    val themeMode: ThemeMode = ThemeMode.AMOLED,
    val defaultPlaybackSpeed: Float = 1.0f,
    val autoPlayNext: Boolean = true,
    val hardwareDecoding: Boolean = true
)

class VeloxPreferences(private val context: Context) {
    private object Keys {
        val API_BASE_URL = stringPreferencesKey("api_base_url")
        val CDN_BASE_URL = stringPreferencesKey("cdn_base_url")
        val API_KEY = stringPreferencesKey("api_key")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_SPEED = floatPreferencesKey("default_playback_speed")
        val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
        val HARDWARE_DECODING = booleanPreferencesKey("hardware_decoding")
    }

    val settingsFlow: Flow<VeloxSettings> = context.veloxDataStore.data.map { prefs ->
        VeloxSettings(
            apiBaseUrl = prefs[Keys.API_BASE_URL].orEmpty(),
            cdnBaseUrl = prefs[Keys.CDN_BASE_URL].orEmpty(),
            apiKey = prefs[Keys.API_KEY].orEmpty(),
            themeMode = prefs[Keys.THEME_MODE]?.let { saved ->
                ThemeMode.entries.firstOrNull { it.name == saved }
            } ?: ThemeMode.AMOLED,
            defaultPlaybackSpeed = prefs[Keys.DEFAULT_SPEED] ?: 1.0f,
            autoPlayNext = prefs[Keys.AUTO_PLAY_NEXT] ?: true,
            hardwareDecoding = prefs[Keys.HARDWARE_DECODING] ?: true
        )
    }

    suspend fun updateSourceConfig(apiBaseUrl: String, cdnBaseUrl: String, apiKey: String) {
        context.veloxDataStore.edit { prefs ->
            prefs[Keys.API_BASE_URL] = apiBaseUrl.trim()
            prefs[Keys.CDN_BASE_URL] = cdnBaseUrl.trim()
            prefs[Keys.API_KEY] = apiKey.trim()
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.veloxDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun updatePlayerDefaults(speed: Float, autoPlayNext: Boolean, hardwareDecoding: Boolean) {
        context.veloxDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_SPEED] = speed
            prefs[Keys.AUTO_PLAY_NEXT] = autoPlayNext
            prefs[Keys.HARDWARE_DECODING] = hardwareDecoding
        }
    }
}
