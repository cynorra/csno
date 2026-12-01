package com.cynorra.luxurycasino.core.fortune

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.fortuneDataStore: DataStore<Preferences> by preferencesDataStore(name = "casino_fortune_prefs")

class FortuneWheelRepository(private val context: Context) {

    companion object {
        private val LAST_SPIN_TIMESTAMP_KEY = longPreferencesKey("last_free_spin_timestamp")
        const val COOLDOWN_MILLIS = 24 * 60 * 60 * 1000L // 24 Saat
    }

    val lastSpinTimestampFlow: Flow<Long> = context.fortuneDataStore.data.map { prefs ->
        prefs[LAST_SPIN_TIMESTAMP_KEY] ?: 0L
    }

    suspend fun recordSpin(timestamp: Long = System.currentTimeMillis()) {
        context.fortuneDataStore.edit { prefs ->
            prefs[LAST_SPIN_TIMESTAMP_KEY] = timestamp
        }
    }
}
