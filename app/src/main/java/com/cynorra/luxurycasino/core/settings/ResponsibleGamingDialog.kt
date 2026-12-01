package com.cynorra.luxurycasino.core.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoSurface

@Composable
fun ResponsibleGamingDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CasinoSurface, RoundedCornerShape(20.dp))
                .border(2.dp, CasinoGold.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SORUMLU OYUN BİLGİLENDİRMESİ",
                color = CasinoGold,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "• Luxury Casino VIP yalnızca eğlence ve simülasyon amaçlı geliştirilmiş sanal bir oyundur.\n\n" +
                    "• Oyundaki jetonların ve ödüllerin hiçbir maddi veya gerçek para karşılığı bulunmamaktadır. Jetonlar nakde çevrilemez veya satılamaz.\n\n" +
                    "• Bu oyunda elde edilen başarılar veya deneyimler, gerçek paralı kumar veya bahis ortamlarında gelecekteki bir başarıyı temsil etmez.\n\n" +
                    "• 18 yaş ve üzeri yetişkin kullanıcı kitlesi hedeflenmiştir.",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 12.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CasinoGold,
                    contentColor = Color.Black
                )
            ) {
                Text("ANLADIM VE ONAYLIYORUM", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
        }
    }
}
