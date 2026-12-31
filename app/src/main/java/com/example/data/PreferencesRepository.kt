package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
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

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.vlpDataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }
}
