package com.cynorra.luxurycasino.games.poker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cynorra.luxurycasino.core.wallet.WalletRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.cynorra.luxurycasino.core.i18n.L10n

class PokerViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val engine = PokerEngine()
    private val walletRepository = WalletRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(PokerState())
    val uiState: StateFlow<PokerState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            walletRepository.balanceFlow.collectLatest { persistentBalance ->
                _uiState.update { currentState ->
                    if (currentState.phase == PokerPhase.ANTE) {
                        currentState.copy(balance = persistentBalance)
                    } else {
                        currentState
                    }
                }
            }
        }
    }

    fun startHand() {
        val current = _uiState.value
        val newState = engine.startNewHand(current)
        _uiState.value = newState
        persistBalance(newState.balance)
    }

    fun fold() {
        _uiState.update {
            it.copy(
                phase = PokerPhase.SHOWDOWN,
                winnerMessage = L10n.trEn("PAS GEÇTİNİZ (FOLD). POT KASAYA GİTTİ.", "YOU FOLDED. DEALER TAKES THE POT."),
                message = L10n.trEn("EL BİTTİ", "HAND OVER")
            )
        }
    }

    fun checkOrCall() {
        val current = _uiState.value
        val callAmount = current.currentCallAmount

        if (callAmount > 0) {
            if (current.balance < callAmount) return
            val updatedBalance = current.balance - callAmount
            val updatedPot = current.pot + callAmount

            _uiState.update {
                it.copy(
                    balance = updatedBalance,
                    pot = updatedPot,
                    currentCallAmount = 0
                )
            }
            persistBalance(updatedBalance)
        }

        progressRound()
    }

    fun raise(amount: Int = _uiState.value.bigBlind) {
        val current = _uiState.value
        val totalNeeded = current.currentCallAmount + amount

        if (current.balance < totalNeeded) return

        val updatedBalance = current.balance - totalNeeded
        val updatedPot = current.pot + totalNeeded

        _uiState.update {
            it.copy(
                balance = updatedBalance,
                pot = updatedPot,
                currentCallAmount = 0
            )
        }
        persistBalance(updatedBalance)

        progressRound()
    }

    private fun progressRound() {
        viewModelScope.launch {
            val (aiAction, aiAmount) = engine.aiDecision(_uiState.value)

            if (aiAction == "FOLD") {
                val wonPot = _uiState.value.pot
                val newBal = _uiState.value.balance + wonPot
                persistBalance(newBal)
                _uiState.update {
                    it.copy(
                        balance = newBal,
                        phase = PokerPhase.SHOWDOWN,
                        winnerMessage = L10n.trEn("RAKİP PAS GEÇTİ! POTU KAZANDINIZ (+$wonPot JETON)", "OPPONENT FOLDED! YOU WON +$wonPot COINS"),
                        message = L10n.trEn("TUR TAMAMLANDI", "ROUND COMPLETE")
                    )
                }
                return@launch
            } else if (aiAction == "RAISE" || aiAction == "CALL") {
                _uiState.update {
                    it.copy(pot = it.pot + aiAmount)
                }
            }

            delay(350)
            val advanced = engine.advanceToNextStreet(_uiState.value)
            _uiState.value = advanced

            if (advanced.phase == PokerPhase.SHOWDOWN) {
                persistBalance(advanced.balance)
            }
        }
    }

    fun resetRound() {
        _uiState.update {
            PokerState(balance = it.balance)
        }
    }

    private fun persistBalance(balance: Int) {
        viewModelScope.launch {
            walletRepository.updateBalance(balance)
        }
    }
}
