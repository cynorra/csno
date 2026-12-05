package com.cynorra.luxurycasino.games.slot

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

class SlotViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val engine = SlotEngine()
    private val walletRepository = WalletRepository(application.applicationContext)
    private val vipRepository = VipRepository(application.applicationContext)
    private val soundManager = SoundManager(application.applicationContext)

    private val _uiState = MutableStateFlow(SlotState())
    val uiState: StateFlow<SlotState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            walletRepository.balanceFlow.collectLatest { persistentBalance ->
                _uiState.update { currentState ->
                    if (currentState.phase == SlotPhase.IDLE) {
                        currentState.copy(
                            balance = persistentBalance,
                            betAmount = currentState.betAmount.coerceAtMost(persistentBalance)
                        )
                    } else {
                        currentState
                    }
                }
            }
        }
    }

    fun setBet(amount: Int) {
        if (_uiState.value.phase == SlotPhase.IDLE && amount <= _uiState.value.balance) {
            soundManager.playChipClick()
            _uiState.update { it.copy(betAmount = amount) }
        }
    }

    fun spin() {
        val current = _uiState.value
        if (current.phase == SlotPhase.SPINNING || current.balance < current.betAmount) return

        soundManager.playSpinTick()
        val cost = current.betAmount
        val tempBalance = current.balance - cost

        // Sonuç baştan belirlenir; ekran makaraları sırayla durdurarak gösterir
        val newGrid = engine.spinReels()
        _uiState.update {
            it.copy(
                balance = tempBalance,
                grid = newGrid,
                phase = SlotPhase.SPINNING,
                winningLines = emptyList(),
                totalWonAmount = 0,
                message = L10n.str(R.string.sl_msg_reels_spinning)
            )
        }

        viewModelScope.launch {
            walletRepository.updateBalance(tempBalance)
            // Her makara durduğunda tık sesi
            for (reel in 0..2) {
                launch {
                    delay(SlotTiming.stopAt(reel))
                    soundManager.playSpinTick()
                }
            }
            delay(SlotTiming.TOTAL_MS)

            val betPerLine = (cost / 5).coerceAtLeast(1)
            val (wins, totalWon) = engine.evaluateLines(newGrid, betPerLine)

            val finalBalance = tempBalance + totalWon
            walletRepository.updateBalance(finalBalance)
            vipRepository.incrementRoundsPlayed()
            vipRepository.unlockAchievement(AchievementId.FIRST_HAND)

            val isJackpot = wins.any { it.symbol == SlotSymbol.DIAMOND || it.symbol == SlotSymbol.SEVEN }
            if (isJackpot) {
                soundManager.playWin()
                vipRepository.unlockAchievement(AchievementId.SLOT_JACKPOT)
                vipRepository.addXp(600)
            } else if (totalWon > 0) {
                soundManager.playWin()
                vipRepository.addXp(150)
            } else {
                soundManager.playLoss()
                vipRepository.addXp(40)
            }

            val resultMsg = when {
                isJackpot -> L10n.str(R.string.sl_msg_jackpot_big_win_coins, totalWon)
                totalWon > 0 -> L10n.str(R.string.sl_msg_congrats_you_won_coins, totalWon)
                else -> L10n.str(R.string.sl_msg_try_again)
            }

            _uiState.update {
                it.copy(
                    balance = finalBalance,
                    grid = newGrid,
                    phase = SlotPhase.FINISHED,
                    winningLines = wins,
                    totalWonAmount = totalWon,
                    message = resultMsg
                )
            }
        }
    }

    fun resetRound() {
        soundManager.playChipClick()
        _uiState.update {
            it.copy(
                phase = SlotPhase.IDLE,
                winningLines = emptyList(),
                totalWonAmount = 0,
                message = L10n.str(R.string.sl_msg_select_bet_spin)
            )
        }
    }
}
