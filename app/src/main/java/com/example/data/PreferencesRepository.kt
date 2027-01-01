package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vlpDataStore by preferencesDataStore(name = "vlp_prefs")

data class StudioPreferences(
    val darkTheme: Boolean = true,
    val aiProvider: String = "ollama",
    val visualEngine: String = "auto",
    val teachingStyle: String = "auto",
    val autoFillMissing: Boolean = true,
    val defaultPrivacy: String = "unlisted",
    val playbackSpeed: Float = 1.0f,
    val voicePreset: String = VoicePresetCatalog.DEFAULT_CLASS4_MR_PRESET,
    val notificationsEnabled: Boolean = false,
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val AI_PROVIDER = stringPreferencesKey("ai_provider")
        val VISUAL_ENGINE = stringPreferencesKey("visual_engine")
        val TEACHING_STYLE = stringPreferencesKey("teaching_style")
        val AUTO_FILL_MISSING = booleanPreferencesKey("auto_fill_missing")
        val DEFAULT_PRIVACY = stringPreferencesKey("default_privacy")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val VOICE_PRESET = stringPreferencesKey("voice_preset")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
    }

    val preferences: Flow<StudioPreferences> = context.vlpDataStore.data.map { prefs ->
        StudioPreferences(
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            aiProvider = prefs[Keys.AI_PROVIDER] ?: "ollama",
            visualEngine = prefs[Keys.VISUAL_ENGINE] ?: "auto",
            teachingStyle = prefs[Keys.TEACHING_STYLE] ?: "auto",
            autoFillMissing = prefs[Keys.AUTO_FILL_MISSING] ?: true,
            defaultPrivacy = prefs[Keys.DEFAULT_PRIVACY] ?: "unlisted",
            playbackSpeed = (prefs[Keys.PLAYBACK_SPEED] ?: 1.0f).coerceIn(0.5f, 2.0f),
            voicePreset = prefs[Keys.VOICE_PRESET] ?: VoicePresetCatalog.DEFAULT_CLASS4_MR_PRESET,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: false,
        )
    }

    suspend fun toggleDarkTheme(current: Boolean) {
        context.vlpDataStore.edit { it[Keys.DARK_THEME] = !current }
    }

    suspend fun setAiProvider(provider: String) {
        context.vlpDataStore.edit { it[Keys.AI_PROVIDER] = provider }
    }

    suspend fun setVisualEngine(engine: String) {
        context.vlpDataStore.edit { it[Keys.VISUAL_ENGINE] = engine }
    }

    suspend fun setTeachingStyle(style: String) {
        context.vlpDataStore.edit { it[Keys.TEACHING_STYLE] = style }
    }

    suspend fun setAutoFillMissing(enabled: Boolean) {
        context.vlpDataStore.edit { it[Keys.AUTO_FILL_MISSING] = enabled }
    }

    suspend fun setDefaultPrivacy(privacy: String) {
        context.vlpDataStore.edit { it[Keys.DEFAULT_PRIVACY] = privacy }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.vlpDataStore.edit { it[Keys.PLAYBACK_SPEED] = speed.coerceIn(0.5f, 2.0f) }
    }

    suspend fun setVoicePreset(presetId: String) {
        context.vlpDataStore.edit { it[Keys.VOICE_PRESET] = presetId }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.vlpDataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }
}
