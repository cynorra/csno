package com.cynorra.luxurycasino.core.ads

import android.graphics.Color as AColor
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.graphics.toArgb
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * "Native Advanced" reklam kartı. Yüklenene kadar ve hata durumunda hiç yer kaplamaz
 * (boş kart / bozuk düzen olmaz). Tema renkleri CasinoGold'dan alınır.
 */
@Composable
fun NativeAdCard(
    modifier: Modifier = Modifier,
    unitId: String = AdIds.native
) {
    val context = LocalContext.current
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }
    val canRequest by ConsentManager.canRequestAds.collectAsState()

    DisposableEffect(unitId, canRequest) {
        if (!canRequest) return@DisposableEffect onDispose { }
        val loader = AdLoader.Builder(context, unitId)
            .forNativeAd { ad -> nativeAd?.destroy(); nativeAd = ad }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) { nativeAd = null }
            })
            .build()
        loader.loadAd(AdRequest.Builder().build())
        onDispose { nativeAd?.destroy(); nativeAd = null }
    }

    val ad = nativeAd ?: return
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx -> buildView(ctx) },
        update = { view -> bind(view, ad) }
    )
}

private fun dp(view: View, v: Int) =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), view.resources.displayMetrics).toInt()

private fun buildView(ctx: android.content.Context): NativeAdView {
    val gold = CasinoGold.toArgb()
    val root = NativeAdView(ctx)
    val row = LinearLayout(ctx).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(root, 14), dp(root, 12), dp(root, 14), dp(root, 12))
        background = GradientDrawable().apply {
            cornerRadius = dp(root, 20).toFloat()
            setColor(AColor.parseColor("#14FFFFFF"))
            setStroke(dp(root, 1), (gold and 0x00FFFFFF) or 0x55000000)
        }
    }
    val icon = ImageView(ctx).apply {
        id = View.generateViewId()
        layoutParams = LinearLayout.LayoutParams(dp(root, 48), dp(root, 48)).apply { marginEnd = dp(root, 12) }
        scaleType = ImageView.ScaleType.CENTER_CROP
    }
    val texts = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
    }
    val badge = TextView(ctx).apply {
        text = ctx.getString(R.string.ad_badge_sponsored)
        setTextColor(gold); textSize = 10f; setTypeface(typeface, Typeface.BOLD)
    }
    val headline = TextView(ctx).apply {
        setTextColor(AColor.WHITE); textSize = 15f; setTypeface(typeface, Typeface.BOLD)
        maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
    }
    val body = TextView(ctx).apply {
        setTextColor(AColor.parseColor("#B3FFFFFF")); textSize = 12f
        maxLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END
    }
    val cta = Button(ctx).apply {
        textSize = 12f; isAllCaps = false; minHeight = 0; minimumHeight = dp(root, 36)
        setTextColor(AColor.BLACK)
        background = GradientDrawable().apply { cornerRadius = dp(root, 18).toFloat(); setColor(gold) }
        setPadding(dp(root, 14), 0, dp(root, 14), 0)
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(root, 36)).apply { marginStart = dp(root, 10) }
    }
    texts.addView(badge); texts.addView(headline); texts.addView(body)
    row.addView(icon); row.addView(texts); row.addView(cta)
    root.addView(row)
    root.iconView = icon; root.headlineView = headline; root.bodyView = body; root.callToActionView = cta
    return root
}

private fun bind(view: NativeAdView, ad: NativeAd) {
    (view.headlineView as TextView).text = ad.headline
    (view.bodyView as TextView).apply { text = ad.body; visibility = if (ad.body == null) View.GONE else View.VISIBLE }
    (view.callToActionView as Button).apply { text = ad.callToAction; visibility = if (ad.callToAction == null) View.GONE else View.VISIBLE }
    (view.iconView as ImageView).apply {
        val d = ad.icon?.drawable
        if (d == null) visibility = View.GONE else { setImageDrawable(d); visibility = View.VISIBLE }
    }
    view.setNativeAd(ad)
}
