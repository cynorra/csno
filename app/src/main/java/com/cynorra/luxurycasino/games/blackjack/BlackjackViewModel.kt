package com.cynorra.luxurycasino.games.blackjack

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cynorra.luxurycasino.core.sound.SoundManager
import com.cynorra.luxurycasino.core.vip.AchievementId
import com.cynorra.luxurycasino.core.vip.VipRepository
import com.cynorra.luxurycasino.core.wallet.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BlackjackViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val engine = BlackjackEngine()
    private val walletRepository = WalletRepository(application.applicationContext)
    private val vipRepository = VipRepository(application.applicationContext)
    private val soundManager = SoundManager(application.applicationContext)

    private val _uiState = MutableStateFlow(BlackjackState())
    val uiState: StateFlow<BlackjackState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            walletRepository.balanceFlow.collectLatest { persistentBalance ->
                _uiState.update { currentState ->
                    if (currentState.status == RoundStatus.BETTING) {
                        currentState.copy(
                            balance = persistentBalance,
                            currentBet = currentState.currentBet.coerceAtMost(persistentBalance)
                        )
                    } else {
                        currentState
                    }
                }
            }
        }
    }

    fun setBet(amount: Int) {
        if (_uiState.value.status == RoundStatus.BETTING && amount <= _uiState.value.balance) {
            soundManager.playChipClick()
            _uiState.update { it.copy(currentBet = amount) }
        }
    }

    fun deal() {
        val currentState = _uiState.value
        soundManager.playCardDeal()
        val newState = engine.startRound(currentState, currentState.currentBet)
        _uiState.value = newState

        if (newState.status == RoundStatus.FINISHED) {
            onRoundComplete(newState)
        }
    }

    fun hit() {
        soundManager.playCardDeal()
        val newState = engine.hit(_uiState.value)
        _uiState.value = newState

        if (newState.status == RoundStatus.FINISHED) {
            onRoundComplete(newState)
        }
    }

    fun stand() {
        soundManager.playChipClick()
        val newState = engine.stand(_uiState.value)
        _uiState.value = newState

        if (newState.status == RoundStatus.FINISHED) {
            onRoundComplete(newState)
        }
    }

    fun doubleDown() {
        soundManager.playCardDeal()
        val newState = engine.doubleDown(_uiState.value)
        _uiState.value = newState

        if (newState.status == RoundStatus.FINISHED) {
            onRoundComplete(newState)
        }
    }

    fun split() {
        soundManager.playCardDeal()
        _uiState.value = engine.split(_uiState.value)
    }

    fun resetRound() {
        soundManager.playChipClick()
        val current = _uiState.value
        _uiState.update {
            BlackjackState(
                balance = current.balance,
                currentBet = current.currentBet.coerceAtMost(current.balance)
            )
        }
    }

    private fun onRoundComplete(state: BlackjackState) {
        if (state.results.any { it == HandResult.BLACKJACK || it == HandResult.WIN }) {
            soundManager.playWin()
        } else if (state.results.all { it == HandResult.LOSS }) {
            soundManager.playLoss()
        }

        viewModelScope.launch {
            walletRepository.updateBalance(state.balance)
            vipRepository.incrementRoundsPlayed()
            if (state.results.any { it == HandResult.BLACKJACK || it == HandResult.WIN }) com.cynorra.luxurycasino.core.missions.MissionRepository.get(getApplication<android.app.Application>()).report(com.cynorra.luxurycasino.core.missions.MissionType.WIN_ROUNDS)
            vipRepository.unlockAchievement(AchievementId.FIRST_HAND)

            // Doğal Blackjack kontrolü
            if (state.results.any { it == HandResult.BLACKJACK }) {
                vipRepository.unlockAchievement(AchievementId.BLACKJACK_NATURAL)
                vipRepository.addXp(300)
            } else {
                vipRepository.addXp(100)
            }
        }
    }
}
