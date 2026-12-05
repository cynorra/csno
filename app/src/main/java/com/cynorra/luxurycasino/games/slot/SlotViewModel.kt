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
        val isFree = current.freeSpinsLeft > 0
        if (current.phase == SlotPhase.SPINNING || (!isFree && current.balance < current.betAmount)) return

        soundManager.playSpinTick()
        val cost = if (isFree) 0 else current.betAmount
        val tempBalance = current.balance - cost

        // Sonuç baştan belirlenir; ekran makaraları sırayla durdurarak gösterir
        val newGrid = engine.spinReels()
        _uiState.update {
            it.copy(
                balance = tempBalance,
                grid = newGrid,
                freeSpinsLeft = if (isFree) it.freeSpinsLeft - 1 else it.freeSpinsLeft,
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

            val betPerLine = (current.betAmount / 5).coerceAtLeast(1)
            val (wins, totalWon) = engine.evaluateLines(newGrid, betPerLine)

            val finalBalance = tempBalance + totalWon
            walletRepository.updateBalance(finalBalance)
            vipRepository.incrementRoundsPlayed()
            val missions = com.cynorra.luxurycasino.core.missions.MissionRepository.get(getApplication<Application>())
            missions.report(com.cynorra.luxurycasino.core.missions.MissionType.SLOT_SPINS)
            if (totalWon > 0) missions.report(com.cynorra.luxurycasino.core.missions.MissionType.WIN_ROUNDS)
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

            val bonusTriggered = newGrid.flatten().count { it == SlotSymbol.BELL } >= SlotTiming.BONUS_SCATTER_COUNT
            if (bonusTriggered) soundManager.playWin()

            val resultMsg = when {
                bonusTriggered -> L10n.str(R.string.sl_msg_bonus_free_spins, SlotTiming.BONUS_FREE_SPINS)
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
                    freeSpinsLeft = it.freeSpinsLeft + if (bonusTriggered) SlotTiming.BONUS_FREE_SPINS else 0,
                    message = resultMsg
                )
            }

            // Bonus turu / otomatik çevirme: kısa bir bekleyişten sonra kendiliğinden devam
            val after = _uiState.value
            val canContinue = after.freeSpinsLeft > 0 || (after.autoSpin && after.balance >= after.betAmount)
            if (canContinue) {
                delay(SlotTiming.NEXT_SPIN_DELAY_MS)
                if (_uiState.value.phase == SlotPhase.FINISHED && (_uiState.value.freeSpinsLeft > 0 || _uiState.value.autoSpin)) spin()
            } else if (after.autoSpin) {
                _uiState.update { it.copy(autoSpin = false) }
            }
        }
    }

    fun toggleAuto() {
        val s = _uiState.value
        soundManager.playChipClick()
        _uiState.update { it.copy(autoSpin = !it.autoSpin) }
        // Idle/finished durumdayken açılırsa hemen başlat
        if (!s.autoSpin && s.phase != SlotPhase.SPINNING) spin()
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
