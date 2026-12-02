package com.cynorra.luxurycasino.games.solitaire

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cynorra.luxurycasino.core.sound.SoundManager
import com.cynorra.luxurycasino.core.wallet.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.cynorra.luxurycasino.core.i18n.L10n

class SolitaireViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val engine = SolitaireEngine()
    private val walletRepository = WalletRepository(application.applicationContext)
    private val soundManager = SoundManager(application.applicationContext)

    private val _uiState = MutableStateFlow(SolitaireState())
    val uiState: StateFlow<SolitaireState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            walletRepository.balanceFlow.collectLatest { persistentBalance ->
                _uiState.update { currentState ->
                    if (!currentState.isGameActive) {
                        currentState.copy(balance = persistentBalance)
                    } else {
                        currentState
                    }
                }
            }
        }
    }

    fun startNewGame() {
        val current = _uiState.value
        if (current.balance < current.deckPrice) return

        soundManager.playChipClick()
        val newState = engine.startNewGame(current)
        _uiState.value = newState
        persistBalance(newState.balance)
    }

    fun drawCard() {
        if (!_uiState.value.isGameActive) return
        soundManager.playCardDeal()
        _uiState.update { engine.drawCard(it) }
    }

    fun onWasteCardClick() {
        if (!_uiState.value.isGameActive) return

        // Önce Foundation'a (As yığınına) taşımayı dene
        val (stateAfterFoundation, movedToFoundation) = engine.moveWasteToFoundation(_uiState.value)
        if (movedToFoundation) {
            soundManager.playWin()
            _uiState.value = stateAfterFoundation
            persistBalance(stateAfterFoundation.balance)
            return
        }

        // Foundation'a gitmiyorsa uygun bir Tableau kolonuna taşımayı dene
        for (i in 0 until 7) {
            if (engine.moveWasteToTableau(_uiState.value, i)) {
                soundManager.playCardDeal()
                _uiState.value = engine.applyWasteToTableau(_uiState.value, i)
                return
            }
        }
    }

    fun onTableauCardClick(colIndex: Int) {
        if (!_uiState.value.isGameActive) return

        val (stateAfterFoundation, moved) = engine.moveTableauToFoundation(_uiState.value, colIndex)
        if (moved) {
            soundManager.playWin()
            _uiState.value = stateAfterFoundation
            persistBalance(stateAfterFoundation.balance)
        }
    }

    fun surrenderGame() {
        soundManager.playLoss()
        _uiState.update {
            it.copy(
                isGameActive = false,
                message = L10n.trEn("OYUN BİTTİ (KAZANÇ: ${it.totalWonInRound} JETON)", "ROUND OVER (WON: ${it.totalWonInRound} COINS)")
            )
        }
    }

    private fun persistBalance(balance: Int) {
        viewModelScope.launch {
            walletRepository.updateBalance(balance)
        }
    }
}
