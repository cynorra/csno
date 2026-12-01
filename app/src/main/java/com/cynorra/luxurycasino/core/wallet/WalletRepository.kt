package com.cynorra.luxurycasino.core.wallet

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "casino_wallet_prefs")

class WalletRepository(private val context: Context) {

    companion object {
        private val BALANCE_KEY = intPreferencesKey("user_coin_balance")
        const val INITIAL_BALANCE = 25_000
    }

    val balanceFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[BALANCE_KEY] ?: INITIAL_BALANCE
    }

    suspend fun updateBalance(newBalance: Int) {
        context.dataStore.edit { preferences ->
            preferences[BALANCE_KEY] = newBalance.coerceAtLeast(0)
        }
    }

    suspend fun addCoins(amount: Int) {
        if (amount <= 0) return
        context.dataStore.edit { preferences ->
            val current = preferences[BALANCE_KEY] ?: INITIAL_BALANCE
            preferences[BALANCE_KEY] = current + amount
        }
    }

    suspend fun deductCoins(amount: Int): Boolean {
        if (amount <= 0) return false
        var success = false
        context.dataStore.edit { preferences ->
            val current = preferences[BALANCE_KEY] ?: INITIAL_BALANCE
            if (current >= amount) {
                preferences[BALANCE_KEY] = current - amount
                success = true
            } else {
                success = false
            }
        }
        return success
    }

    suspend fun resetToDefault() {
        context.dataStore.edit { preferences ->
            preferences[BALANCE_KEY] = INITIAL_BALANCE
        }
    }
}
