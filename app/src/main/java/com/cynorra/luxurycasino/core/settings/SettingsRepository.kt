package com.cynorra.luxurycasino.core.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "casino_settings_prefs")

class SettingsRepository(private val context: Context) {

    companion object {
        private val SOUND_KEY = booleanPreferencesKey("sound_effects_enabled")
        private val HAPTICS_KEY = booleanPreferencesKey("haptics_enabled")
        private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed")
    }

    val soundEnabledFlow: Flow<Boolean> = context.settingsDataStore.data.map { preferences ->
        preferences[SOUND_KEY] ?: true
    }

    val hapticsEnabledFlow: Flow<Boolean> = context.settingsDataStore.data.map { preferences ->
        preferences[HAPTICS_KEY] ?: true
    }

    val onboardingCompletedFlow: Flow<Boolean> = context.settingsDataStore.data.map { preferences ->
        preferences[ONBOARDING_COMPLETED_KEY] ?: false
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[SOUND_KEY] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[HAPTICS_KEY] = enabled
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] = completed
        }
    }
}
