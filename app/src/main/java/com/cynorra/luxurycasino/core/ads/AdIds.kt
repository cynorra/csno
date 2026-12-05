package com.cynorra.luxurycasino.core.ads

import com.cynorra.luxurycasino.BuildConfig

/** Tek kaynak: debug = Google test birimleri, release = CASINO canlı birimleri (bkz. app/build.gradle.kts). */
object AdIds {
    val banner: String get() = BuildConfig.ADMOB_BANNER_ID
    val banner2: String get() = BuildConfig.ADMOB_BANNER2_ID
    val interstitial: String get() = BuildConfig.ADMOB_INTERSTITIAL_ID
    val rewarded: String get() = BuildConfig.ADMOB_REWARDED_ID
    val native: String get() = BuildConfig.ADMOB_NATIVE_ID
}
