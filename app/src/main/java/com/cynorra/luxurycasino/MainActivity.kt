package com.cynorra.luxurycasino

import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.cynorra.luxurycasino.core.i18n.AppLocaleManager
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.ui.theme.LuxuryCasinoTheme

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocaleManager.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Modern Splash Screen API'sini başlat (SetContent öncesi)
        installSplashScreen()

        super.onCreate(savedInstanceState)
        L10n.init(applicationContext)

        // Telefonlarda dikey görünüm, tablet ve katlanabilir cihazlarda tam responsive yönelim
        val isCompactPhone = resources.configuration.smallestScreenWidthDp < 600
        requestedOrientation = if (isCompactPhone) {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            ActivityInfo.SCREEN_ORIENTATION_FULL_USER
        }

        // Status bar ve Navigation bar renklerini arka planla bütünleştir
        WindowCompat.setDecorFitsSystemWindows(window, true)

        com.cynorra.luxurycasino.core.ads.ConsentManager.gather(this)

        setContent {
            LuxuryCasinoTheme {
                CasinoApp()
            }
        }
    }
}
