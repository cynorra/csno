package com.cynorra.luxurycasino.core.sound

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.cynorra.luxurycasino.core.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SoundManager(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    private val settingsRepository = SettingsRepository(context)
    private var soundEnabled = true
    private var hapticsEnabled = true

    init {
        val scope = CoroutineScope(Dispatchers.Main)
        scope.launch {
            settingsRepository.soundEnabledFlow.collectLatest { soundEnabled = it }
        }
        scope.launch {
            settingsRepository.hapticsEnabledFlow.collectLatest { hapticsEnabled = it }
        }
    }

    fun playChipClick() {
        if (soundEnabled) {
            audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.7f)
        }
        vibrateLight()
    }

    fun playCardDeal() {
        if (soundEnabled) {
            audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.4f)
        }
        vibrateLight()
    }

    fun playSpinTick() {
        if (soundEnabled) {
            audioManager.playSoundEffect(AudioManager.FX_FOCUS_NAVIGATION_UP, 0.3f)
        }
        vibrateTick()
    }

    fun playWin() {
        if (soundEnabled) {
            audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK, 1.0f)
        }
        vibrateSuccess()
    }

    fun playLoss() {
        vibrateHeavy()
    }

    private fun vibrateLight() {
        if (!hapticsEnabled || !vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(20, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(20)
        }
    }

    private fun vibrateTick() {
        if (!hapticsEnabled || !vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(10)
        }
    }

    private fun vibrateSuccess() {
        if (!hapticsEnabled || !vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val timings = longArrayOf(0, 40, 60, 80)
            val amplitudes = intArrayOf(0, 150, 0, 255)
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(longArrayOf(0, 50, 60, 100), -1)
        }
    }

    private fun vibrateHeavy() {
        if (!hapticsEnabled || !vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(70, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(70)
        }
    }
}
