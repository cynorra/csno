package com.cynorra.luxurycasino.games.roulette

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cynorra.luxurycasino.core.sound.SoundManager
import com.cynorra.luxurycasino.core.vip.AchievementId
import com.cynorra.luxurycasino.core.vip.VipRepository
import com.cynorra.luxurycasino.core.wallet.WalletRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.R

class RouletteViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val engine = RouletteEngine()
    private val walletRepository = WalletRepository(application.applicationContext)
    private val vipRepository = VipRepository(application.applicationContext)
    private val soundManager = SoundManager(application.applicationContext)

    private val _uiState = MutableStateFlow(RouletteState())
    val uiState: StateFlow<RouletteState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            walletRepository.balanceFlow.collectLatest { persistentBalance ->
                _uiState.update { currentState ->
                    if (currentState.phase == RoulettePhase.BETTING) {
                        currentState.copy(balance = persistentBalance)
                    } else {
                        currentState
                    }
                }
            }
        }
    }

    fun selectChip(amount: Int) {
        soundManager.playChipClick()
        _uiState.update { it.copy(selectedChip = amount) }
    }

    fun placeBet(type: BetType, targetNumber: Int? = null) {
        val current = _uiState.value
        if (current.phase != RoulettePhase.BETTING) return
        val chip = current.selectedChip

        if (current.balance < chip) return

        soundManager.playChipClick()
        val newBet = ActiveBet(type = type, amount = chip, targetNumber = targetNumber)
        _uiState.update {
            it.copy(
                balance = it.balance - chip,
                activeBets = it.activeBets + newBet,
                message = L10n.str(R.string.rl_msg_coins_placed, chip)
            )
        }
    }

    fun clearBets() {
        val current = _uiState.value
        if (current.phase != RoulettePhase.BETTING) return
        soundManager.playChipClick()
        val refundedBalance = current.balance + current.totalBet
        _uiState.update {
            it.copy(
                balance = refundedBalance,
                activeBets = emptyList(),
                message = L10n.str(R.string.rl_msg_bets_cleared)
            )
        }
    }

    fun spin() {
        val current = _uiState.value
        if (current.phase != RoulettePhase.BETTING || current.activeBets.isEmpty()) return

        soundManager.playSpinTick()
        val winning = engine.spinWheel()
        _uiState.update {
            it.copy(
                phase = RoulettePhase.SPINNING,
                winningPocket = winning,
                message = L10n.str(R.string.rl_msg_wheel_spinning)
            )
        }

        viewModelScope.launch {
            delay(3800)

            val wonAmount = engine.calculateWinnings(winning, current.activeBets)
            val newBalance = current.balance + wonAmount

            if (wonAmount > 0) {
                soundManager.playWin()
            } else {
                soundManager.playLoss()
            }

            walletRepository.updateBalance(newBalance)
            vipRepository.incrementRoundsPlayed()
            if (wonAmount > 0) com.cynorra.luxurycasino.core.missions.MissionRepository.get(getApplication<android.app.Application>()).report(com.cynorra.luxurycasino.core.missions.MissionType.WIN_ROUNDS)
            vipRepository.unlockAchievement(AchievementId.FIRST_HAND)

            // Tek Sayı (Straight) bahsi tuttu mu kontrol et
            val hitStraight = current.activeBets.any { it.type == BetType.STRAIGHT && it.targetNumber == winning.number }
            if (hitStraight) {
                vipRepository.unlockAchievement(AchievementId.ROULETTE_STRAIGHT)
                vipRepository.addXp(500)
            } else if (wonAmount > 0) {
                vipRepository.addXp(150)
            } else {
                vipRepository.addXp(50)
            }

            val resultMsg = if (wonAmount > 0) L10n.str(R.string.rl_msg_congrats_you_won_coins, wonAmount) else L10n.str(R.string.rl_msg_try_your_luck_again)

            _uiState.update {
                it.copy(
                    phase = RoulettePhase.FINISHED,
                    balance = newBalance,
                    totalWonAmount = wonAmount,
                    message = "${winning.number} ${winning.color.name}! $resultMsg",
                    history = (listOf(winning) + it.history).take(10)
                )
            }
        }
    }

    fun resetRound() {
        soundManager.playChipClick()
        _uiState.update {
            it.copy(
                activeBets = emptyList(),
                phase = RoulettePhase.BETTING,
                winningPocket = null,
                totalWonAmount = 0,
                message = L10n.str(R.string.rl_msg_new_round_place_your_bets)
            )
        }
    }
}
