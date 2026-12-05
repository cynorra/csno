package com.cynorra.luxurycasino.core.ads

import android.app.Activity
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Google UMP (User Messaging Platform) onay akisi. AB/UK/Isvicre kullanicilarina Google'in izin formu
 * gosterilir; reklamlar yalnizca [canRequestAds] true olunca yuklenir.
 * Form AdMob konsolunda (Gizlilik ve mesajlasma) tanimli olmalidir.
 */
object ConsentManager {
    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds

    private val _privacyOptionsRequired = MutableStateFlow(false)
    /** true ise ayarlarda "Reklam tercihleri" satiri gosterilir. */
    val privacyOptionsRequired: StateFlow<Boolean> = _privacyOptionsRequired

    private var started = false

    fun gather(activity: Activity) {
        val info = UserMessagingPlatform.getConsentInformation(activity)
        // Onceki oturumdan izin zaten varsa reklamlar hemen baslayabilir.
        publish(info)
        if (started) return
        started = true
        info.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { _ -> publish(info) }
            },
            { _ -> publish(info) }
        )
    }

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { _ ->
            publish(UserMessagingPlatform.getConsentInformation(activity))
        }
    }

    private fun publish(info: ConsentInformation) {
        if (info.canRequestAds()) _canRequestAds.value = true
        _privacyOptionsRequired.value =
            info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
    }
}
