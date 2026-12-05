package com.cynorra.luxurycasino.core.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.core.ui.LuxuryMetallicButton
import com.cynorra.luxurycasino.core.ui.LuxuryModalSurface
import com.cynorra.luxurycasino.core.ui.rememberResponsiveMetrics
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoSurfaceVariant

@Composable
fun LeaderboardDialog(onDismiss: () -> Unit) {
    var loading by remember { mutableStateOf(true) }
    var entries by remember { mutableStateOf<List<LeaderboardEntry>>(emptyList()) }
    var failed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        LeaderboardRepository.top().onSuccess { entries = it; failed = false }.onFailure { failed = true }
        loading = false
    }

    val metrics = rememberResponsiveMetrics()
    val maxH = (metrics.screenHeightDp * 0.8f).dp.coerceIn(360.dp, 560.dp)

    Dialog(onDismissRequest = onDismiss) {
        LuxuryModalSurface(modifier = Modifier.fillMaxWidth().heightIn(max = maxH)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(R.string.leaderboard_title), color = CasinoGoldLight, fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text(stringResource(R.string.leaderboard_subtitle), color = CasinoMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))

                Box(modifier = Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(min = 160.dp), contentAlignment = Alignment.Center) {
                    when {
                        loading -> CircularProgressIndicator(color = CasinoGold)
                        failed || entries.isEmpty() -> Text(
                            stringResource(if (failed) R.string.leaderboard_error else R.string.leaderboard_empty),
                            color = CasinoMuted, fontSize = 12.sp, textAlign = TextAlign.Center
                        )
                        else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(entries, key = { it.rank }) { e ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (e.isMe) CasinoGold.copy(alpha = 0.16f) else CasinoSurfaceVariant.copy(alpha = 0.7f),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .border(1.dp, if (e.isMe) CasinoGold else Color.Transparent, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "#${e.rank}",
                                        color = if (e.rank <= 3) CasinoGold else CasinoMuted,
                                        fontWeight = FontWeight.Black, fontSize = 14.sp,
                                        modifier = Modifier.width(40.dp)
                                    )
                                    Text(
                                        if (e.isMe) stringResource(R.string.leaderboard_you, e.name) else e.name,
                                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(L10n.number(e.balance.toInt()), color = CasinoGold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                LuxuryMetallicButton(text = stringResource(R.string.btn_close), onClick = onDismiss, height = 44.dp)
            }
        }
    }
}
