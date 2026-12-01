package com.cynorra.luxurycasino.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cynorra.luxurycasino.ui.theme.CardRed
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGreen
import com.cynorra.luxurycasino.ui.theme.CasinoSurfaceVariant

enum class ChipValue(val amount: Int, val primaryColor: Color, val accentColor: Color) {
    CHIP_100(100, Color(0xFF1E2622), CasinoGold),
    CHIP_250(250, CasinoGreen, Color.White),
    CHIP_500(500, CardRed, Color.White),
    CHIP_1000(1000, Color(0xFF193A5E), CasinoGold),
    CHIP_2500(2500, CasinoGold, Color.Black);

    companion object {
        fun fromAmount(amount: Int): ChipValue {
            return entries.firstOrNull { it.amount == amount } ?: CHIP_500
        }
    }
}

@Composable
fun CasinoChipView(
    amount: Int,
    isSelected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit = {}
) {
    val chip = ChipValue.fromAmount(amount)
    val scale = if (isSelected) 1.08f else 1.0f

    Box(
        modifier = Modifier
            .size(46.dp)
            .scale(scale)
            .background(if (enabled) chip.primaryColor else Color(0xFF202623), CircleShape)
            .border(
                width = if (isSelected) 2.dp else 1.5.dp,
                color = if (isSelected) CasinoGold else chip.accentColor.copy(alpha = 0.5f),
                shape = CircleShape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        // İç halka deseni
        Box(
            modifier = Modifier
                .size(34.dp)
                .border(1.dp, chip.accentColor.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val label = if (amount >= 1000) "${amount / 1000}K" else amount.toString()
            Text(
                text = label,
                color = if (enabled) chip.accentColor else Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
