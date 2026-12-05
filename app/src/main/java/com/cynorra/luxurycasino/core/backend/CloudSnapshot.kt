package com.cynorra.luxurycasino.core.backend

import com.cynorra.luxurycasino.core.history.CasinoTransaction
import com.cynorra.luxurycasino.core.history.GameCategory
import com.cynorra.luxurycasino.core.history.TransactionType

/** Firestore `users/{uid}` belgesinin tipli karşılığı. */
data class CloudSnapshot(
    val balance: Int,
    val xp: Long,
    val rounds: Int,
    val achievements: Set<String>,
    val streakDay: Int,
    val streakLastClaim: Long,
    val wheelLastSpin: Long,
    val transactions: List<CasinoTransaction>,
    val updatedAt: Long
) {
    fun toMap(appVersion: String): Map<String, Any> = mapOf(
        "balance" to balance,
        "xp" to xp,
        "rounds" to rounds,
        "achievements" to achievements.toList(),
        "streakDay" to streakDay,
        "streakLastClaim" to streakLastClaim,
        "wheelLastSpin" to wheelLastSpin,
        "transactions" to transactions.take(30).map {
            mapOf(
                "id" to it.id, "category" to it.category.name, "type" to it.type.name,
                "amount" to it.amount, "resultingBalance" to it.resultingBalance,
                "timestamp" to it.timestamp, "description" to it.description
            )
        },
        "updatedAt" to updatedAt,
        "appVersion" to appVersion
    )

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromMap(m: Map<String, Any?>): CloudSnapshot? = runCatching {
            CloudSnapshot(
                balance = (m["balance"] as Number).toInt(),
                xp = (m["xp"] as Number).toLong(),
                rounds = (m["rounds"] as? Number)?.toInt() ?: 0,
                achievements = (m["achievements"] as? List<String>)?.toSet() ?: emptySet(),
                streakDay = (m["streakDay"] as? Number)?.toInt() ?: 1,
                streakLastClaim = (m["streakLastClaim"] as? Number)?.toLong() ?: 0L,
                wheelLastSpin = (m["wheelLastSpin"] as? Number)?.toLong() ?: 0L,
                transactions = (m["transactions"] as? List<Map<String, Any?>>).orEmpty().mapNotNull { t ->
                    runCatching {
                        CasinoTransaction(
                            id = t["id"] as String,
                            category = GameCategory.valueOf(t["category"] as String),
                            type = TransactionType.valueOf(t["type"] as String),
                            amount = (t["amount"] as Number).toInt(),
                            resultingBalance = (t["resultingBalance"] as Number).toInt(),
                            timestamp = (t["timestamp"] as Number).toLong(),
                            description = t["description"] as String
                        )
                    }.getOrNull()
                },
                updatedAt = (m["updatedAt"] as? Number)?.toLong() ?: 0L
            )
        }.getOrNull()
    }
}
