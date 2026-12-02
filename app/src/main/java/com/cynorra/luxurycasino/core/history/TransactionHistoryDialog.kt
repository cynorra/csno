package com.cynorra.luxurycasino.core.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.ui.BankrollSparklineChart
import com.cynorra.luxurycasino.core.ui.LuxuryModalSurface
import com.cynorra.luxurycasino.core.ui.bouncyClickable
import com.cynorra.luxurycasino.core.ui.goldShimmer
import com.cynorra.luxurycasino.core.ui.rememberResponsiveMetrics
import com.cynorra.luxurycasino.ui.theme.CardRed
import com.cynorra.luxurycasino.ui.theme.CasinoBackgroundDeep
import com.cynorra.luxurycasino.ui.theme.CasinoEmeraldGlow
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoSurfaceVariant
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionHistoryDialog(
    transactions: List<CasinoTransaction>,
    onDismiss: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("HH:mm - dd MMM", Locale.getDefault()) }
    val balanceCurve = remember(transactions) {
        transactions.asReversed().map { it.resultingBalance }
    }

    val metrics = rememberResponsiveMetrics()
    val maxDialogHeight = (metrics.screenHeightDp * 0.80f).dp.coerceIn(360.dp, 560.dp)

    Dialog(onDismissRequest = onDismiss) {
        LuxuryModalSurface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxDialogHeight),
            accentColor = CasinoGold
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.history_title),
                    color = CasinoGoldLight,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )

                Text(
                    text = stringResource(R.string.history_subtitle),
                    color = CasinoMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (balanceCurve.size >= 2) {
                    BankrollSparklineChart(balances = balanceCurve)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (transactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            stringResource(R.string.history_empty),
                            color = CasinoMuted,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(transactions, key = { it.id }) { tx ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CasinoSurfaceVariant.copy(alpha = 0.72f))
                                    .border(1.dp, CasinoGold.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.Black.copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(tx.category.icon, fontSize = 18.sp)
                                }

                                Spacer(modifier = Modifier.size(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tx.description,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "${tx.category.title} • ${dateFormat.format(Date(tx.timestamp))}",
                                        color = CasinoMuted,
                                        fontSize = 9.sp
                                    )
                                }

                                val (amountColor, prefix) = when (tx.type) {
                                    TransactionType.WIN, TransactionType.BONUS -> Pair(CasinoEmeraldGlow, "+")
                                    TransactionType.LOSS, TransactionType.BET -> Pair(CardRed, "-")
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "$prefix${tx.amount}",
                                        color = amountColor,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = stringResource(R.string.coins_unit_format, tx.resultingBalance),
                                        color = CasinoMuted,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .bouncyClickable(onClick = onDismiss)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.horizontalGradient(listOf(CasinoGold, CasinoGoldLight, CasinoGold)))
                        .goldShimmer(durationMillis = 2400, alpha = 0.25f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.btn_close),
                        color = CasinoBackgroundDeep,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        letterSpacing = 1.2.sp
                    )
                }
            }
        }
    }
}
