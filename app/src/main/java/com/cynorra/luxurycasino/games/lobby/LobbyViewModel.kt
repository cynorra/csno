package com.cynorra.luxurycasino.games.lobby

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cynorra.luxurycasino.core.fortune.FortuneWheelRepository
import com.cynorra.luxurycasino.core.fortune.FortuneWheelState
import com.cynorra.luxurycasino.core.fortune.WheelSector
import com.cynorra.luxurycasino.core.history.CasinoTransaction
import com.cynorra.luxurycasino.core.history.GameCategory
import com.cynorra.luxurycasino.core.history.TransactionRepository
import com.cynorra.luxurycasino.core.history.TransactionType
import com.cynorra.luxurycasino.core.settings.SettingsRepository
import com.cynorra.luxurycasino.core.sound.SoundManager
import com.cynorra.luxurycasino.core.store.CoinPackage
import com.cynorra.luxurycasino.core.streak.DailyStreakRepository
import com.cynorra.luxurycasino.core.streak.DailyStreakState
import com.cynorra.luxurycasino.core.streak.StreakReward
import com.cynorra.luxurycasino.core.vip.AchievementId
import com.cynorra.luxurycasino.core.vip.UserProfileState
import com.cynorra.luxurycasino.core.vip.VipRepository
import com.cynorra.luxurycasino.core.wallet.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.R

class LobbyViewModel(application: Application) : AndroidViewModel(application) {

    private val walletRepository = WalletRepository(application.applicationContext)
    private val settingsRepository = SettingsRepository(application.applicationContext)
    private val vipRepository = VipRepository(application.applicationContext)
    private val fortuneRepository = FortuneWheelRepository(application.applicationContext)
    private val transactionRepository = TransactionRepository(application.applicationContext)
    private val streakRepository = DailyStreakRepository(application.applicationContext)
    private val soundManager = SoundManager(application.applicationContext)

    val balance: StateFlow<Int> = walletRepository.balanceFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WalletRepository.INITIAL_BALANCE
        )

    val profile: StateFlow<UserProfileState> = vipRepository.userProfileFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfileState()
        )

    val transactions: StateFlow<List<CasinoTransaction>> = transactionRepository.transactionsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val streakState: StateFlow<DailyStreakState> = streakRepository.streakStateFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DailyStreakState()
        )

    val soundEnabled: StateFlow<Boolean> = settingsRepository.soundEnabledFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    val hapticsEnabled: StateFlow<Boolean> = settingsRepository.hapticsEnabledFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    private val _fortuneState = MutableStateFlow(FortuneWheelState())
    val fortuneState: StateFlow<FortuneWheelState> = _fortuneState.asStateFlow()

    init {
        viewModelScope.launch {
            fortuneRepository.lastSpinTimestampFlow.collectLatest { lastSpin ->
                val now = System.currentTimeMillis()
                val diff = now - lastSpin
                val isFree = diff >= FortuneWheelRepository.COOLDOWN_MILLIS
                val remaining = if (isFree) 0L else FortuneWheelRepository.COOLDOWN_MILLIS - diff

                _fortuneState.update {
                    it.copy(
                        isAvailableFree = isFree,
                        remainingCooldownMs = remaining
                    )
                }
            }
        }
    }

    fun claimAdReward(amount: Int = 10_000) {
        viewModelScope.launch {
            soundManager.playWin()
            walletRepository.addCoins(amount)
            vipRepository.addXp(150)

            val newBal = balance.value + amount
            transactionRepository.recordTransaction(
                category = GameCategory.BONUS,
                type = TransactionType.BONUS,
                amount = amount,
                resultingBalance = newBal,
                description = L10n.ref(R.string.tx_desc_rewarded_video_ad, amount)
            )
        }
    }

    fun purchaseCoinPackage(pack: CoinPackage) {
        viewModelScope.launch {
            soundManager.playWin()
            val amount = pack.totalCoins
            walletRepository.addCoins(amount)
            vipRepository.addXp((amount / 10).toLong())

            val newBal = balance.value + amount
            transactionRepository.recordTransaction(
                category = GameCategory.SYSTEM,
                type = TransactionType.BONUS,
                amount = amount,
                resultingBalance = newBal,
                description = L10n.ref(R.string.tx_desc_coin_package, L10n.ResArg(pack.titleRes))
            )

            if (newBal >= 100_000) {
                vipRepository.unlockAchievement(AchievementId.HIGH_ROLLER)
            }
        }
    }

    fun claimStreakReward(reward: StreakReward) {
        viewModelScope.launch {
            soundManager.playWin()
            streakRepository.claimReward(reward.day)
            walletRepository.addCoins(reward.coins)
            vipRepository.addXp(reward.xp)

            val newBal = balance.value + reward.coins
            transactionRepository.recordTransaction(
                category = GameCategory.BONUS,
                type = TransactionType.BONUS,
                amount = reward.coins,
                resultingBalance = newBal,
                description = L10n.ref(R.string.tx_desc_daily_streak_reward_day, reward.day)
            )
        }
    }

    val missions: StateFlow<List<com.cynorra.luxurycasino.core.missions.MissionState>> =
        com.cynorra.luxurycasino.core.missions.MissionRepository.get(application.applicationContext).missionsFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun claimMission(type: com.cynorra.luxurycasino.core.missions.MissionType) {
        viewModelScope.launch {
            val reward = com.cynorra.luxurycasino.core.missions.MissionRepository
                .get(getApplication<android.app.Application>()).claim(type)
            if (reward > 0) {
                soundManager.playWin()
                walletRepository.addCoins(reward)
                vipRepository.addXp(100)
                transactionRepository.recordTransaction(
                    category = GameCategory.SYSTEM,
                    type = TransactionType.BONUS,
                    amount = reward,
                    resultingBalance = balance.value + reward,
                    description = L10n.ref(R.string.tx_desc_mission)
                )
            }
        }
    }

    fun applyWheelReward(sector: WheelSector, wasFree: Boolean) {
        viewModelScope.launch {
            soundManager.playWin()
            if (wasFree) {
                fortuneRepository.recordSpin()
            } else {
                walletRepository.deductCoins(_fortuneState.value.paidSpinCost)
            }

            walletRepository.addCoins(sector.rewardCoins)
            vipRepository.addXp(sector.rewardXp)
            com.cynorra.luxurycasino.core.missions.MissionRepository.get(getApplication<android.app.Application>())
                .report(com.cynorra.luxurycasino.core.missions.MissionType.SPIN_WHEEL)

            val newBal = balance.value + sector.rewardCoins
            transactionRepository.recordTransaction(
                category = GameCategory.WHEEL,
                type = TransactionType.WIN,
                amount = sector.rewardCoins,
                resultingBalance = newBal,
                description = L10n.ref(R.string.tx_desc_fortune_wheel_reward, sector.label)
            )

            if (sector.rewardCoins >= 25_000) {
                vipRepository.unlockAchievement(AchievementId.HIGH_ROLLER)
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setSoundEnabled(enabled)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHapticsEnabled(enabled)
        }
    }

    fun claimDailyBonus() {
        viewModelScope.launch {
            val tier = profile.value.tier
            val bonus = (5_000 * tier.dailyBonusMultiplier).toInt()
            walletRepository.addCoins(bonus)
            vipRepository.addXp(250)

            transactionRepository.recordTransaction(
                category = GameCategory.BONUS,
                type = TransactionType.BONUS,
                amount = bonus,
                resultingBalance = balance.value + bonus,
                description = L10n.ref(R.string.tx_desc_daily_vip_vault_bonus)
            )
        }
    }

    fun resetBalance() {
        viewModelScope.launch {
            walletRepository.resetToDefault()
            transactionRepository.recordTransaction(
                category = GameCategory.SYSTEM,
                type = TransactionType.BONUS,
                amount = WalletRepository.INITIAL_BALANCE,
                resultingBalance = WalletRepository.INITIAL_BALANCE,
                description = L10n.ref(R.string.tx_desc_vault_balance_reset)
            )
        }
    }

    fun checkBalanceAchievements(currentBalance: Int) {
        if (currentBalance >= 100_000) {
            viewModelScope.launch {
                vipRepository.unlockAchievement(AchievementId.HIGH_ROLLER)
            }
        }
    }
}
