package com.cynorra.luxurycasino

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.cynorra.luxurycasino.ui.theme.LuxuryCasinoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Modern Splash Screen API'sini başlat (SetContent öncesi)
        installSplashScreen()

        super.onCreate(savedInstanceState)

        // Kumarhane masalarının ideal dikey görünümü için ekranı dikey kilitle
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        // Status bar ve Navigation bar renklerini arka planla bütünleştir
        WindowCompat.setDecorFitsSystemWindows(window, true)

        setContent {
            LuxuryCasinoTheme {
                CasinoApp()
            }
        }
    }
}
