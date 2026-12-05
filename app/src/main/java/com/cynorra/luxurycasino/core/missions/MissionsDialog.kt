package com.cynorra.luxurycasino.core.missions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.core.ui.LuxuryMetallicButton
import com.cynorra.luxurycasino.core.ui.LuxuryModalSurface
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoSurfaceVariant

@Composable
fun MissionsDialog(
    missions: List<MissionState>,
    onClaim: (MissionType) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        LuxuryModalSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(R.string.missions_title),
                    color = CasinoGoldLight, fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp
                )
                Text(
                    stringResource(R.string.missions_subtitle),
                    color = CasinoMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    missions.forEach { m ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CasinoSurfaceVariant.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                                .border(
                                    1.dp,
                                    if (m.claimable) CasinoGold else CasinoGold.copy(alpha = 0.18f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        stringResource(m.type.titleRes, m.target),
                                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp
                                    )
                                    Text(
                                        stringResource(R.string.mission_reward_format, L10n.number(m.type.rewardCoins)),
                                        color = CasinoGold, fontSize = 11.sp, fontWeight = FontWeight.Bold
                                    )
                                }
                                when {
                                    m.claimed -> Text(
                                        stringResource(R.string.mission_claimed),
                                        color = CasinoMuted, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold
                                    )
                                    m.claimable -> Button(
                                        onClick = { onClaim(m.type) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CasinoGold, contentColor = Color.Black),
                                        modifier = Modifier.height(34.dp)
                                    ) { Text(stringResource(R.string.mission_claim), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp) }
                                    else -> Text(
                                        "${m.progress}/${m.target}",
                                        color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { m.progress.toFloat() / m.target },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = CasinoGold,
                                trackColor = Color.Black.copy(alpha = 0.35f)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                LuxuryMetallicButton(text = stringResource(R.string.btn_close), onClick = onDismiss, height = 44.dp)
            }
        }
    }
}
