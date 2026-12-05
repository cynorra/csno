package com.cynorra.luxurycasino

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.first
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cynorra.luxurycasino.core.ads.AdMobManager
import com.cynorra.luxurycasino.core.ads.CasinoBannerAd
import com.cynorra.luxurycasino.core.settings.SettingsRepository
import com.cynorra.luxurycasino.core.ui.HudToastNotification
import com.cynorra.luxurycasino.core.ui.LuxuryAmbientBackground
import com.cynorra.luxurycasino.core.ui.LuxuryOnboardingOverlay
import com.cynorra.luxurycasino.core.ui.ResponsiveScreenContainer
import com.cynorra.luxurycasino.core.ui.ToastNotification
import com.cynorra.luxurycasino.games.blackjack.BlackjackScreen
import com.cynorra.luxurycasino.games.blackjack.BlackjackViewModel
import com.cynorra.luxurycasino.games.lobby.LobbyScreen
import com.cynorra.luxurycasino.games.lobby.LobbyViewModel
import com.cynorra.luxurycasino.games.poker.PokerScreen
import com.cynorra.luxurycasino.games.poker.PokerViewModel
import com.cynorra.luxurycasino.games.roulette.RouletteScreen
import com.cynorra.luxurycasino.games.roulette.RouletteViewModel
import com.cynorra.luxurycasino.games.slot.SlotScreen
import com.cynorra.luxurycasino.games.slot.SlotViewModel
import com.cynorra.luxurycasino.games.solitaire.SolitaireScreen
import com.cynorra.luxurycasino.games.solitaire.SolitaireViewModel
import kotlinx.coroutines.launch

enum class CasinoScreen {
    LOBBY,
    BLACKJACK,
    ROULETTE,
    POKER,
    SLOT,
    SOLITAIRE
}

@Composable
fun CasinoApp() {
    val context = LocalContext.current
    val activity = context as? Activity
    val adMobManager = remember { AdMobManager(context.applicationContext) }
    val settingsRepository = remember { SettingsRepository(context.applicationContext) }
    val cloudSync = remember { com.cynorra.luxurycasino.core.backend.CloudSyncManager.get(context.applicationContext) }

    // Backend: anonim giriş + Firestore senkronu + Remote Config (arka planda, UI'yı bloklamaz)
    LaunchedEffect(Unit) {
        cloudSync.start()
        val remote = com.cynorra.luxurycasino.core.backend.RemoteSettings.fetch(context.applicationContext)
        adMobManager.rewardCoins = remote.rewardCoins
        adMobManager.interstitialMinIntervalMs = remote.interstitialIntervalSec * 1_000L
    }
    val onboardingCompleted by settingsRepository.onboardingCompletedFlow.collectAsState(initial = true)
    val scope = rememberCoroutineScope()

    var currentScreen by remember { mutableStateOf(CasinoScreen.LOBBY) }
    var activeNotification by remember { mutableStateOf<ToastNotification?>(null) }

    LaunchedEffect(currentScreen) {
        runCatching {
            com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance()
                .setCustomKey("active_screen", currentScreen.name)
        }
    }

    fun navigateBackToLobby() {
        if (activity != null) {
            adMobManager.showInterstitialAd(activity) {
                currentScreen = CasinoScreen.LOBBY
            }
        } else {
            currentScreen = CasinoScreen.LOBBY
        }
    }

    // Sistem Geri tuşu / hareketi oyun ekranlarından lobiye döner (uygulamadan çıkmaz)
    androidx.activity.compose.BackHandler(enabled = currentScreen != CasinoScreen.LOBBY) {
        navigateBackToLobby()
    }

    // Bildirim izni (Android 13+) bir kez istenir; hatırlatıcı zamanlayıcı başlatılır
    val appCtx = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val notifPermLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        val repo = com.cynorra.luxurycasino.core.settings.SettingsRepository(appCtx)
        if (repo.notificationsEnabledFlow.first()) {
            com.cynorra.luxurycasino.core.notify.ReminderWorker.schedule(appCtx)
            if (android.os.Build.VERSION.SDK_INT >= 33 && !repo.notificationsAskedFlow.first() && repo.onboardingCompletedFlow.first()) {
                repo.setNotificationsAsked()
                notifPermLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        val enteringGame = targetState != CasinoScreen.LOBBY
                        val animSpec = tween<androidx.compose.ui.unit.IntOffset>(
                            durationMillis = 360,
                            easing = FastOutSlowInEasing
                        )
                        if (enteringGame) {
                            (slideInHorizontally(animationSpec = animSpec) { it / 3 } +
                                scaleIn(initialScale = 0.96f, animationSpec = tween(360)) +
                                fadeIn(animationSpec = tween(280))) togetherWith
                                (slideOutHorizontally(animationSpec = animSpec) { -it / 4 } +
                                    scaleOut(targetScale = 0.96f, animationSpec = tween(280)) +
                                    fadeOut(animationSpec = tween(220)))
                        } else {
                            (slideInHorizontally(animationSpec = animSpec) { -it / 3 } +
                                scaleIn(initialScale = 0.96f, animationSpec = tween(360)) +
                                fadeIn(animationSpec = tween(280))) togetherWith
                                (slideOutHorizontally(animationSpec = animSpec) { it / 3 } +
                                    scaleOut(targetScale = 0.96f, animationSpec = tween(280)) +
                                    fadeOut(animationSpec = tween(220)))
                        }
                    },
                    label = "casino_screen_transition"
                ) { screen ->
                    when (screen) {
                        CasinoScreen.LOBBY -> {
                            val lobbyViewModel: LobbyViewModel = viewModel()
                            LobbyScreen(
                                viewModel = lobbyViewModel,
                                adMobManager = adMobManager,
                                onNavigateToBlackjack = { currentScreen = CasinoScreen.BLACKJACK },
                                onNavigateToRoulette = { currentScreen = CasinoScreen.ROULETTE },
                                onNavigateToPoker = { currentScreen = CasinoScreen.POKER },
                                onNavigateToSlot = { currentScreen = CasinoScreen.SLOT },
                                onNavigateToSolitaire = { currentScreen = CasinoScreen.SOLITAIRE }
                            )
                        }
                        CasinoScreen.BLACKJACK -> {
                            LuxuryAmbientBackground {
                                ResponsiveScreenContainer {
                                    val blackjackViewModel: BlackjackViewModel = viewModel()
                                    BlackjackScreen(
                                        viewModel = blackjackViewModel,
                                        onBack = { navigateBackToLobby() }
                                    )
                                }
                            }
                        }
                        CasinoScreen.ROULETTE -> {
                            LuxuryAmbientBackground {
                                ResponsiveScreenContainer {
                                    val rouletteViewModel: RouletteViewModel = viewModel()
                                    RouletteScreen(
                                        viewModel = rouletteViewModel,
                                        onBack = { navigateBackToLobby() }
                                    )
                                }
                            }
                        }
                        CasinoScreen.POKER -> {
                            LuxuryAmbientBackground {
                                ResponsiveScreenContainer {
                                    val pokerViewModel: PokerViewModel = viewModel()
                                    PokerScreen(
                                        viewModel = pokerViewModel,
                                        onBack = { navigateBackToLobby() }
                                    )
                                }
                            }
                        }
                        CasinoScreen.SLOT -> {
                            LuxuryAmbientBackground {
                                ResponsiveScreenContainer {
                                    val slotViewModel: SlotViewModel = viewModel()
                                    SlotScreen(
                                        viewModel = slotViewModel,
                                        onBack = { navigateBackToLobby() }
                                    )
                                }
                            }
                        }
                        CasinoScreen.SOLITAIRE -> {
                            LuxuryAmbientBackground {
                                ResponsiveScreenContainer {
                                    val solitaireViewModel: SolitaireViewModel = viewModel()
                                    SolitaireScreen(
                                        viewModel = solitaireViewModel,
                                        onBack = { navigateBackToLobby() }
                                    )
                                }
                            }
                        }
                    }
                }

                HudToastNotification(
                    notification = activeNotification,
                    onDismiss = { activeNotification = null }
                )
            }

            // Alt Sabit Banner Reklamı
            CasinoBannerAd()
        }

        // İlk açılışta 2027+ Lüks Karşılama Deneyimi
        AnimatedVisibility(
            visible = !onboardingCompleted,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(380)) + scaleOut(targetScale = 1.04f, animationSpec = tween(380))
        ) {
            LuxuryOnboardingOverlay(
                onFinish = {
                    scope.launch {
                        settingsRepository.setOnboardingCompleted(true)
                    }
                }
            )
        }
    }
}
