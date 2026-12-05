package com.cynorra.luxurycasino.core.fortune

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cynorra.luxurycasino.ui.theme.CardWhite
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoSurface
import kotlinx.coroutines.delay
import java.security.SecureRandom
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.res.stringResource
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.ui.LuxuryModalSurface
import com.cynorra.luxurycasino.core.ui.rememberResponsiveMetrics

@Composable
fun FortuneWheelDialog(
    isFree: Boolean,
    cooldownMs: Long,
    balance: Int,
    cost: Int,
    onSpinComplete: (WheelSector) -> Unit,
    onDismiss: () -> Unit
) {
    var isSpinning by remember { mutableStateOf(false) }
    var rotationAngle by remember { mutableFloatStateOf(0f) }
    var wonSector by remember { mutableStateOf<WheelSector?>(null) }

    val random = remember { SecureRandom() }

    val animatedRotation by animateFloatAsState(
        targetValue = rotationAngle,
        animationSpec = tween(durationMillis = 3800, easing = FastOutSlowInEasing),
        label = "WheelSpinAnim"
    )

    fun triggerSpin() {
        if (isSpinning) return
        val targetIdx = random.nextInt(WheelSectors.size)
        val selected = WheelSectors[targetIdx]

        // 8 dilim, her biri 45 derece. İbre en üstte (270 derece) durur.
        val sectorAngle = 360f / WheelSectors.size
        val targetStopAngle = 270f - (targetIdx * sectorAngle + (sectorAngle / 2f))
        val fullRotations = 360f * 6

        rotationAngle += fullRotations + (targetStopAngle - (rotationAngle % 360f))
        isSpinning = true
        wonSector = null

        // 3.8 saniye sonra sonucu bildir
        // Bu akış Composable içinde LaunchedEffect ile yakalanır
    }

    LaunchedEffect(isSpinning) {
        if (isSpinning) {
            delay(3900)
            isSpinning = false
            val normalized = ((270f - (rotationAngle % 360f) + 360f) % 360f)
            val sectorIndex = (normalized / (360f / WheelSectors.size)).toInt() % WheelSectors.size
            val result = WheelSectors[sectorIndex]
            wonSector = result
            onSpinComplete(result)
        }
    }

    Dialog(onDismissRequest = { if (!isSpinning) onDismiss() }) {
        LuxuryModalSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            Text(
                text = stringResource(R.string.wheel_title),
                color = CasinoGold,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )

            Text(
                text = if (isFree) stringResource(R.string.wheel_free_badge) else stringResource(R.string.wheel_cooldown_format, formatDuration(cooldownMs)),
                color = if (isFree) Color.Green else CasinoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(18.dp))

            val metrics = rememberResponsiveMetrics()
            val wheelContainerSize = if (metrics.isSmallPhone || metrics.screenHeightDp < 620) 190.dp else 236.dp
            val wheelCanvasSize = wheelContainerSize - 10.dp

            // Çark Alanı
            Box(
                modifier = Modifier.size(wheelContainerSize),
                contentAlignment = Alignment.Center
            ) {
                // Dönen Çark
                Canvas(
                    modifier = Modifier
                        .size(wheelCanvasSize)
                        .rotate(animatedRotation)
                ) {
                    val radius = size.minDimension / 2
                    val sweepAngle = 360f / WheelSectors.size

                    WheelSectors.forEachIndexed { i, sector ->
                        val startAngle = i * sweepAngle
                        drawArc(
                            color = sector.color,
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = true,
                            size = Size(size.width, size.height)
                        )

                        // Sektör etiketleri: dilime göre döndürülmüş, çarkla orantılı boyut (çakışma yok)
                        val midAngle = startAngle + sweepAngle / 2f
                        drawContext.canvas.nativeCanvas.apply {
                            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                                color = android.graphics.Color.WHITE
                                textAlign = android.graphics.Paint.Align.CENTER
                                textSize = radius * 0.17f
                                isFakeBoldText = true
                            }
                            save()
                            rotate(midAngle, center.x, center.y)
                            drawText(sector.label, center.x + radius * 0.66f, center.y + paint.textSize / 3f, paint)
                            restore()
                        }
                    }

                    // Altın Dış Çerçeve
                    drawCircle(
                        color = CasinoGold,
                        radius = radius,
                        style = Stroke(width = 8f)
                    )
                }

                // Merkez Rozet
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(CasinoGold, CircleShape)
                        .border(2.dp, Color.Black, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.wheel_vip_center), color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }

                // Üst Sabit İbre (Pointer)
                Canvas(
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.TopCenter)
                ) {
                    val path = Path().apply {
                        moveTo(size.width / 2, size.height)
                        lineTo(0f, 0f)
                        lineTo(size.width, 0f)
                        close()
                    }
                    drawPath(path, color = Color.White)
                    drawPath(path, color = Color.Black, style = Stroke(width = 2f))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sonuç Bildirimi
            if (wonSector != null) {
                Text(
                    text = stringResource(R.string.wheel_won_format, wonSector!!.rewardCoins, wonSector!!.rewardXp.toInt()),
                    color = CasinoGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            } else {
                Text(
                    text = if (isSpinning) stringResource(R.string.wheel_spinning) else stringResource(R.string.wheel_grand_prize),
                    color = CardWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Butonlar
            val canSpinPaid = !isFree && balance >= cost
            val btnEnabled = !isSpinning && (isFree || canSpinPaid)
            val btnText = when {
                isSpinning -> stringResource(R.string.wheel_wait_luck)
                isFree -> stringResource(R.string.wheel_spin_free)
                else -> stringResource(R.string.wheel_spin_paid, cost)
            }

            Button(
                onClick = { triggerSpin() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                enabled = btnEnabled,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CasinoGold,
                    contentColor = Color.Black
                )
            ) {
                Text(btnText, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }

            if (!isSpinning) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = CasinoMuted
                    )
                ) {
                    Text(stringResource(R.string.btn_close), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            }
        }
    }
}

private fun formatDuration(millis: Long): String {
    if (millis <= 0) return "00:00:00"
    val hours = millis / (1000 * 60 * 60)
    val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
    val seconds = (millis % (1000 * 60)) / 1000
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}
