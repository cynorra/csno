package com.cynorra.luxurycasino.core.leaderboard

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

data class LeaderboardEntry(val rank: Int, val name: String, val balance: Long, val isMe: Boolean)

/** Firestore `leaderboard/{uid}`: herkes giriş yapmışsa okuyabilir, yalnızca kendi satırını yazabilir. */
object LeaderboardRepository {

    fun displayName(uid: String): String = "Player" + uid.takeLast(4).uppercase()

    suspend fun publish(uid: String, balance: Int, xp: Long) {
        FirebaseFirestore.getInstance().collection("leaderboard").document(uid).set(
            mapOf(
                "name" to displayName(uid),
                "balance" to balance.coerceAtLeast(0),
                "xp" to xp.coerceAtLeast(0),
                "updatedAt" to System.currentTimeMillis()
            )
        ).await()
    }

    suspend fun top(limit: Long = 20): Result<List<LeaderboardEntry>> = runCatching {
        val me = FirebaseAuth.getInstance().currentUser?.uid
        val snap = FirebaseFirestore.getInstance().collection("leaderboard")
            .orderBy("balance", Query.Direction.DESCENDING)
            .limit(limit)
            .get()
            .await()
        snap.documents.mapIndexed { i, d ->
            LeaderboardEntry(
                rank = i + 1,
                name = d.getString("name") ?: "Player",
                balance = d.getLong("balance") ?: 0L,
                isMe = d.id == me
            )
        }
    }
}
