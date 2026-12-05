package com.cynorra.luxurycasino.core.vip

import com.cynorra.luxurycasino.core.ui.IconMedallion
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cynorra.luxurycasino.core.ui.LuxuryMetallicButton
import com.cynorra.luxurycasino.core.ui.LuxuryModalSurface
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoSurface
import com.cynorra.luxurycasino.ui.theme.CasinoSurfaceVariant
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.graphicsLayer
import com.cynorra.luxurycasino.R

@Composable
fun VipProfileDialog(
    profile: UserProfileState,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        LuxuryModalSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            // Seviye İkonu ve Başlık
            IconMedallion(
                icon = profile.tier.badgeIcon,
                size = 64.dp,
                accent = profile.tier.badgeColor,
                iconBrush = androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(profile.tier.badgeColor, profile.tier.badgeColor.copy(alpha = 0.7f))
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = profile.tier.title.uppercase(),
                color = CasinoGold,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )

            Text(
                text = stringResource(R.string.vip_total_xp_format, profile.xp.toInt()),
                color = CasinoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Seviye İlerleme Çubuğu
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.vip_level_progress), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.percent_format, (profile.nextTierProgress * 100).toInt()), color = CasinoGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { profile.nextTierProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = CasinoGold,
                    trackColor = CasinoSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.vip_achievements_header),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Başarım Listesi
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AchievementId.entries.forEach { achievement ->
                    val isUnlocked = profile.unlockedAchievements.contains(achievement)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isUnlocked) CasinoSurfaceVariant else Color.Black.copy(alpha = 0.25f),
                                RoundedCornerShape(10.dp)
                            )
                            .border(
                                1.dp,
                                if (isUnlocked) CasinoGold.copy(alpha = 0.4f) else Color.Transparent,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconMedallion(
                            icon = achievement.icon,
                            size = 38.dp,
                            accent = if (isUnlocked) CasinoGold else Color.Gray,
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .graphicsLayer { alpha = if (isUnlocked) 1f else 0.45f }
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = achievement.title,
                                color = if (isUnlocked) Color.White else Color.Gray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = achievement.description,
                                color = CasinoMuted,
                                fontSize = 10.sp
                            )
                        }

                        Text(
                            text = if (isUnlocked) stringResource(R.string.vip_unlocked) else stringResource(R.string.vip_xp_reward, achievement.xpReward.toInt()),
                            color = if (isUnlocked) CasinoGold else Color.DarkGray,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            LuxuryMetallicButton(
                text = stringResource(R.string.btn_close),
                onClick = onDismiss,
                height = 44.dp
            )
            }
        }
    }
}
