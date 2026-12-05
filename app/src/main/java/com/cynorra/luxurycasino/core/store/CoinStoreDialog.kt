package com.cynorra.luxurycasino.core.store

import com.cynorra.luxurycasino.core.ui.CasinoIcon
import com.cynorra.luxurycasino.core.ui.IconMedallion
import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cynorra.luxurycasino.core.ui.LuxuryModalSurface
import com.cynorra.luxurycasino.core.ui.rememberResponsiveMetrics
import com.cynorra.luxurycasino.core.ads.AdMobManager
import com.cynorra.luxurycasino.ui.theme.CardRed
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGreen
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoSurface
import com.cynorra.luxurycasino.ui.theme.CasinoSurfaceVariant
import androidx.compose.ui.res.stringResource
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.i18n.L10n

@Composable
fun CoinStoreDialog(
    adMobManager: AdMobManager,
    onWatchAdReward: (Int) -> Unit,
    onPurchasePackage: (CoinPackage) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val metrics = rememberResponsiveMetrics()
    val maxDialogHeight = (metrics.screenHeightDp * 0.82f).dp.coerceIn(380.dp, 580.dp)

    Dialog(onDismissRequest = onDismiss) {
        LuxuryModalSurface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxDialogHeight)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            Text(
                text = stringResource(if (STORE_PURCHASES_ENABLED) R.string.store_title else R.string.store_title_free),
                color = CasinoGold,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )

            Text(
                text = stringResource(if (STORE_PURCHASES_ENABLED) R.string.store_subtitle else R.string.store_subtitle_free),
                color = CasinoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Gerçek Ödüllü Video Reklam Bölümü
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CasinoGreen.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                    .border(1.5.dp, CasinoGreen, RoundedCornerShape(14.dp))
                    .clickable {
                        if (activity != null) {
                            adMobManager.showRewardedAd(
                                activity = activity,
                                onUserEarnedReward = { coins -> onWatchAdReward(coins) },
                                onAdClosed = {},
                                onNotReady = {
                                    android.widget.Toast
                                        .makeText(context, context.getString(R.string.ad_not_ready), android.widget.Toast.LENGTH_SHORT)
                                        .show()
                                }
                            )
                        }
                    }
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconMedallion(icon = CasinoIcon.VIDEO, size = 42.dp, accent = CasinoGreen)
                        Spacer(modifier = Modifier.size(10.dp))
                        Column {
                            Text(
                                stringResource(R.string.store_free_coins),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                            Text(
                                stringResource(R.string.store_watch_video),
                                color = CasinoMuted,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(CasinoGreen, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "+" + L10n.number(adMobManager.rewardCoins),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (STORE_PURCHASES_ENABLED) {
            Text(
                text = stringResource(R.string.store_packages_header),
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Satın Alma Paketleri Listesi
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(StoreCatalog, key = { it.id }) { pack ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CasinoSurfaceVariant, RoundedCornerShape(12.dp))
                            .border(
                                width = if (pack.isBestValue || pack.isPopular) 1.5.dp else 1.dp,
                                color = if (pack.isBestValue) CasinoGold else if (pack.isPopular) CasinoGreen else Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconMedallion(icon = pack.icon, size = 42.dp)
                            Spacer(modifier = Modifier.size(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        pack.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                    if (pack.isBestValue) {
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(CasinoGold, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(stringResource(R.string.store_best_badge), color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }

                                val subText = if (pack.bonusCoins > 0) {
                                    stringResource(R.string.store_bonus_format, pack.coins, pack.bonusCoins)
                                } else {
                                    stringResource(R.string.coins_unit_format, pack.coins)
                                }
                                Text(subText, color = CasinoGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Play Billing bağlanana kadar gerçek para satışı yok: ödeme almadan coin verilmez.
                        Button(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                disabledContainerColor = Color.White.copy(alpha = 0.08f),
                                disabledContentColor = CasinoMuted
                            ),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(stringResource(R.string.store_coming_soon), fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        }
                    }
                }
            }

            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = CasinoMuted)
            ) {
                Text(stringResource(R.string.btn_close), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            }
        }
    }
}
