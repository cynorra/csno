package com.cynorra.luxurycasino.core.history

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.historyDataStore: DataStore<Preferences> by preferencesDataStore(name = "casino_history_prefs")

class TransactionRepository(private val context: Context) {

    companion object {
        private val HISTORY_KEY = stringPreferencesKey("transactions_history_json")
        private const val MAX_TRANSACTIONS = 50
    }

    val transactionsFlow: Flow<List<CasinoTransaction>> = context.historyDataStore.data.map { prefs ->
        val rawJson = prefs[HISTORY_KEY] ?: "[]"
        parseTransactions(rawJson)
    }

    suspend fun recordTransaction(
        category: GameCategory,
        type: TransactionType,
        amount: Int,
        resultingBalance: Int,
        description: String
    ) {
        context.historyDataStore.edit { prefs ->
            val currentRaw = prefs[HISTORY_KEY] ?: "[]"
            val currentList = parseTransactions(currentRaw).toMutableList()

            val newTx = CasinoTransaction(
                id = UUID.randomUUID().toString(),
                category = category,
                type = type,
                amount = amount,
                resultingBalance = resultingBalance,
                timestamp = System.currentTimeMillis(),
                description = description
            )

            // Başa ekle, maksimum 50 işlem tut
            currentList.add(0, newTx)
            val trimmedList = currentList.take(MAX_TRANSACTIONS)

            prefs[HISTORY_KEY] = serializeTransactions(trimmedList)
        }
    }

    suspend fun replaceAll(list: List<CasinoTransaction>) {
        context.historyDataStore.edit { prefs ->
            prefs[HISTORY_KEY] = serializeTransactions(list.sortedByDescending { it.timestamp }.take(MAX_TRANSACTIONS))
        }
    }

    private fun parseTransactions(jsonStr: String): List<CasinoTransaction> {
        val result = mutableListOf<CasinoTransaction>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    CasinoTransaction(
                        id = obj.getString("id"),
                        category = GameCategory.valueOf(obj.getString("category")),
                        type = TransactionType.valueOf(obj.getString("type")),
                        amount = obj.getInt("amount"),
                        resultingBalance = obj.getInt("resultingBalance"),
                        timestamp = obj.getLong("timestamp"),
                        description = obj.getString("description")
                    )
                )
            }
        } catch (_: Exception) {}
        return result
    }

    private fun serializeTransactions(list: List<CasinoTransaction>): String {
        val array = JSONArray()
        list.forEach { tx ->
            val obj = JSONObject().apply {
                put("id", tx.id)
                put("category", tx.category.name)
                put("type", tx.type.name)
                put("amount", tx.amount)
                put("resultingBalance", tx.resultingBalance)
                put("timestamp", tx.timestamp)
                put("description", tx.description)
            }
            array.put(obj)
        }
        return array.toString()
    }
}
