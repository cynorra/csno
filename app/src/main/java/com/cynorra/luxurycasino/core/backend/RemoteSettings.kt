package com.cynorra.luxurycasino.core.backend

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.tasks.await

/** Uzaktan ayarlanabilir değerler (Firebase Remote Config). Ulaşılamazsa güvenli varsayılanlar kullanılır. */
data class RemoteValues(
    val rewardCoins: Int = 10_000,
    val interstitialIntervalSec: Long = 90L
)

object RemoteSettings {
    private const val KEY_REWARD = "reward_coins"
    private const val KEY_INTERSTITIAL_INTERVAL = "interstitial_interval_sec"

    suspend fun fetch(context: Context): RemoteValues {
        if (FirebaseApp.getApps(context).isEmpty()) return RemoteValues()
        return runCatching {
            val rc = FirebaseRemoteConfig.getInstance()
            rc.setConfigSettingsAsync(remoteConfigSettings { minimumFetchIntervalInSeconds = 3_600 })
            rc.setDefaultsAsync(mapOf(KEY_REWARD to 10_000L, KEY_INTERSTITIAL_INTERVAL to 90L)).await()
            rc.fetchAndActivate().await()
            RemoteValues(
                rewardCoins = rc.getLong(KEY_REWARD).toInt().coerceIn(1_000, 100_000),
                interstitialIntervalSec = rc.getLong(KEY_INTERSTITIAL_INTERVAL).coerceIn(30L, 600L)
            )
        }.getOrDefault(RemoteValues())
    }
}
