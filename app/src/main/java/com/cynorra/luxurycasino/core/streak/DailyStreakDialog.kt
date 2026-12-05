package com.cynorra.luxurycasino.core.streak

import com.cynorra.luxurycasino.core.ui.IconMedallion
import com.cynorra.luxurycasino.core.ui.GoldGlyph
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cynorra.luxurycasino.ui.theme.CardRed
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGreen
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoSurface
import com.cynorra.luxurycasino.ui.theme.CasinoSurfaceVariant
import androidx.compose.ui.res.stringResource
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.core.ui.LuxuryModalSurface

@Composable
fun DailyStreakDialog(
    streakState: DailyStreakState,
    onClaim: (StreakReward) -> Unit,
    onDismiss: () -> Unit
) {
    val activeReward = StreakRewardsTable.firstOrNull { it.day == streakState.currentDay } ?: StreakRewardsTable[0]

    Dialog(onDismissRequest = onDismiss) {
        LuxuryModalSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            Text(
                text = stringResource(R.string.streak_title),
                color = CasinoGold,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )

            Text(
                text = if (streakState.canClaimToday) stringResource(R.string.streak_ready) else stringResource(R.string.streak_come_tomorrow),
                color = if (streakState.canClaimToday) Color.Green else CasinoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 1-7 Gün Kartları (Izgara)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Gün 1 - 3
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 0..2) {
                        StreakDayCard(
                            reward = StreakRewardsTable[i],
                            currentDay = streakState.currentDay,
                            canClaim = streakState.canClaimToday,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                // Gün 4 - 6
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 3..5) {
                        StreakDayCard(
                            reward = StreakRewardsTable[i],
                            currentDay = streakState.currentDay,
                            canClaim = streakState.canClaimToday,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                // Gün 7 (Büyük Jackpot Kartı)
                StreakBigDayCard(
                    reward = StreakRewardsTable[6],
                    currentDay = streakState.currentDay,
                    canClaim = streakState.canClaimToday
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = { onClaim(activeReward) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                enabled = streakState.canClaimToday,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CasinoGold,
                    contentColor = Color.Black,
                    disabledContainerColor = Color(0xFF222B26),
                    disabledContentColor = Color.Gray
                )
            ) {
                val btnText = if (streakState.canClaimToday) {
                    stringResource(R.string.streak_claim_format, activeReward.coins, streakState.currentDay)
                } else {
                    stringResource(R.string.streak_claimed_today)
                }
                Text(btnText, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = CasinoMuted)
            ) {
                Text(stringResource(R.string.btn_close), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            }
        }
    }
}

@Composable
private fun StreakDayCard(
    reward: StreakReward,
    currentDay: Int,
    canClaim: Boolean,
    modifier: Modifier = Modifier
) {
    val isPast = reward.day < currentDay
    val isCurrent = reward.day == currentDay
    val bg = when {
        isCurrent && canClaim -> CasinoGreen
        isCurrent -> CasinoSurfaceVariant
        isPast -> Color(0xFF141A17)
        else -> Color.Black.copy(alpha = 0.25f)
    }

    Column(
        modifier = modifier
            .height(78.dp)
            .background(bg, RoundedCornerShape(10.dp))
            .border(
                width = if (isCurrent) 1.5.dp else 1.dp,
                color = if (isCurrent) CasinoGold else Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.streak_day_format, reward.day), color = if (isCurrent) CasinoGold else Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        GoldGlyph(icon = reward.icon, size = 18.dp)
        Text(L10n.number(reward.coins), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun StreakBigDayCard(
    reward: StreakReward,
    currentDay: Int,
    canClaim: Boolean
) {
    val isCurrent = reward.day == currentDay
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .background(
                if (isCurrent && canClaim) CasinoGold.copy(alpha = 0.2f) else CasinoSurfaceVariant,
                RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.5.dp,
                color = if (isCurrent) CasinoGold else Color.White.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconMedallion(icon = reward.icon, size = 36.dp)
            Spacer(modifier = Modifier.size(10.dp))
            Column {
                Text(stringResource(R.string.streak_day7_jackpot), color = CasinoGold, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                Text(stringResource(R.string.streak_xp_reward, reward.xp.toInt()), color = CasinoMuted, fontSize = 9.sp)
            }
        }
        Text(
            "+" + L10n.number(reward.coins),
            color = Color.Green,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
