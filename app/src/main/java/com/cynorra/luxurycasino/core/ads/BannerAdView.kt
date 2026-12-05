package com.cynorra.luxurycasino.core.ads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.cynorra.luxurycasino.ui.theme.CasinoBackground
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

/**
 * Ekran genişliğine uyan (responsive) çapalı adaptif banner.
 * [unitId] ile ana banner veya ikinci banner birimi seçilir.
 */
@Composable
fun CasinoBannerAd(
    modifier: Modifier = Modifier,
    unitId: String = AdIds.banner
) {
    val canRequest by ConsentManager.canRequestAds.collectAsState()
    if (!canRequest) return
    val context = LocalContext.current
    val widthDp = LocalConfiguration.current.screenWidthDp.coerceAtMost(728)
    val adSize = remember(widthDp) {
        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
    }
    val adView = remember(unitId, adSize) {
        AdView(context).apply {
            setAdSize(adSize)
            adUnitId = unitId
            loadAd(AdRequest.Builder().build())
        }
    }
    DisposableEffect(adView) { onDispose { adView.destroy() } }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = adSize.height.dp)
            .background(CasinoBackground),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(factory = { adView })
    }
}
