package com.leksin.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore(
    name = "leksin_settings",
)

data class AppSettings(
    val musicVolume: Float = 0.7f,
    val sfxVolume: Float = 0.9f,
)

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore = context.settingsDataStore

    val settings: Flow<AppSettings> = dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            AppSettings(
                musicVolume = preferences[MUSIC_VOLUME] ?: 0.7f,
                sfxVolume = preferences[SFX_VOLUME] ?: 0.9f,
            )
        }

    suspend fun setMusicVolume(value: Float) {
        dataStore.edit { preferences ->
            preferences[MUSIC_VOLUME] = value.coerceIn(0f, 1f)
        }
    }

    suspend fun setSfxVolume(value: Float) {
        dataStore.edit { preferences ->
            preferences[SFX_VOLUME] = value.coerceIn(0f, 1f)
        }
    }

    private companion object {
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
    }
}