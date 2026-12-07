package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.CasinoAudioEngine
import com.example.data.CasinoRepository
import com.example.data.VipTier
import com.example.data.local.MachineStatsEntity
import com.example.data.local.SpinRecordEntity
import com.example.data.local.WalletSnapshot
import com.example.domain.SlotMachineType
import com.example.domain.SlotMathEngine
import com.example.domain.WheelSliceSpec
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LobbyUiState(
    val wallet: WalletSnapshot = WalletSnapshot(),
    val vipTier: VipTier = VipTier.CLASSIC,
    val nextVipTier: VipTier? = VipTier.SILVER,
    val vipProgressFraction: Float = 0f,
    val machineStats: Map<String, MachineStatsEntity> = emptyMap(),
    val recentNotableSpins: List<SpinRecordEntity> = emptyList(),
    val wolfSavedFramesCount: Int = 0,
    val wolfSavedBricksCount: Int = 0,
    val dailyCooldownRemainingMs: Long = 0L,
    val activeMachine: SlotMachineType? = null,
    val showDailyWheel: Boolean = false,
    val dailyWheelSlices: List<WheelSliceSpec> = emptyList(),
    val dailyWheelTargetIndex: Int = 0,
    val showCashierVault: Boolean = false,
    val bannerNotice: String? = null,
) {
    val isDailyBonusReady: Boolean get() = dailyCooldownRemainingMs <= 0L
    val canClaimCourtesyRefill: Boolean get() = wallet.balanceCents < 50L
}

class CasinoViewModel(
    val repository: CasinoRepository,
    val audioEngine: CasinoAudioEngine,
    val mathEngine: SlotMathEngine = SlotMathEngine(),
) : ViewModel() {

    private val activeMachineFlow = MutableStateFlow<SlotMachineType?>(null)
    private val showDailyWheelFlow = MutableStateFlow(false)
    private val dailyWheelTargetIdxFlow = MutableStateFlow(0)
    private val showCashierVaultFlow = MutableStateFlow(false)
    private val bannerNoticeFlow = MutableStateFlow<String?>(null)

    private val clockTickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1_000L)
        }
    }

    private val modalsFlow = combine(
        activeMachineFlow,
        showDailyWheelFlow,
        dailyWheelTargetIdxFlow,
        showCashierVaultFlow,
        bannerNoticeFlow,
    ) { active, daily, dailyIdx, vault, notice ->
        ModalTuple(active, daily, dailyIdx, vault, notice)
    }

    private data class ModalTuple(
        val activeMachine: SlotMachineType?,
        val showDailyWheel: Boolean,
        val dailyTargetIdx: Int,
        val showCashierVault: Boolean,
        val notice: String?,
    )

    val lobbyState: StateFlow<LobbyUiState> = combine(
        repository.walletFlow,
        repository.allMachineStatsFlow,
        repository.recentNotableSpinsFlow,
        repository.observeWolfFrameSummary(SlotMachineType.WOLF_FRAMES.id),
        combine(clockTickerFlow, modalsFlow) { now, modals -> now to modals },
    ) { wallet, statsList, notableSpins, wolfSummary, (nowMs, modals) ->
        audioEngine.enabled = wallet.soundEnabled
        val vipTier = VipTier.fromPoints(wallet.vipCompPoints)
        val nextTier = vipTier.nextTier()
        val vipProgress = if (nextTier == null) {
            1f
        } else {
            val span = (nextTier.minPoints - vipTier.minPoints).coerceAtLeast(1L)
            ((wallet.vipCompPoints - vipTier.minPoints).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
        val elapsedSinceDaily = nowMs - wallet.lastDailyBonusEpochMs
        val cooldown = if (wallet.lastDailyBonusEpochMs == 0L) {
            0L
        } else {
            (WalletSnapshot.DAILY_COOLDOWN_MS - elapsedSinceDaily).coerceAtLeast(0L)
        }
        val dailySlices = mathEngine.getDailyWheelSlices(vipTier.dailyBonusMultiplier)

        LobbyUiState(
            wallet = wallet,
            vipTier = vipTier,
            nextVipTier = nextTier,
            vipProgressFraction = vipProgress,
            machineStats = statsList.associateBy { it.machineId },
            recentNotableSpins = notableSpins,
            wolfSavedFramesCount = wolfSummary.first,
            wolfSavedBricksCount = wolfSummary.second,
            dailyCooldownRemainingMs = cooldown,
            activeMachine = modals.activeMachine,
            showDailyWheel = modals.showDailyWheel,
            dailyWheelSlices = dailySlices,
            dailyWheelTargetIndex = modals.dailyTargetIdx.coerceIn(0, (dailySlices.size - 1).coerceAtLeast(0)),
            showCashierVault = modals.showCashierVault,
            bannerNotice = modals.notice,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = LobbyUiState(),
    )

    fun openMachine(machine: SlotMachineType) {
        audioEngine.playUiClick()
        activeMachineFlow.value = machine
    }

    fun returnToLobby() {
        audioEngine.playUiClick()
        activeMachineFlow.value = null
    }

    fun toggleCreditsMode() {
        audioEngine.playUiClick()
        viewModelScope.launch { repository.toggleCreditsMode() }
    }

    fun toggleSound() {
        val next = !lobbyState.value.wallet.soundEnabled
        audioEngine.enabled = next
        if (next) audioEngine.playUiClick()
        viewModelScope.launch { repository.setSoundEnabled(next) }
    }

    fun toggleHaptics() {
        audioEngine.playUiClick()
        val next = !lobbyState.value.wallet.hapticsEnabled
        viewModelScope.launch { repository.setHapticsEnabled(next) }
    }

    fun openCashierVault() {
        audioEngine.playUiClick()
        showCashierVaultFlow.value = true
    }

    fun dismissCashierVault() {
        audioEngine.playUiClick()
        showCashierVaultFlow.value = false
    }

    fun openDailyBonusWheel() {
        val state = lobbyState.value
        if (!state.isDailyBonusReady) {
            showNotice("Daily Wheel resets soon — check back when timer hits 00:00:00")
            return
        }
        audioEngine.playUiClick()
        val slices = mathEngine.getDailyWheelSlices(state.vipTier.dailyBonusMultiplier)
        dailyWheelTargetIdxFlow.value = mathEngine.pickWeightedSliceIndex(slices)
        showDailyWheelFlow.value = true
    }

    fun dismissDailyWheel() {
        showDailyWheelFlow.value = false
    }

    fun completeDailyWheelAward(slice: WheelSliceSpec) {
        val prizeCents = slice.id.toLongOrNull() ?: 5_000L
        audioEngine.playBigWinFanfare(isGrand = prizeCents >= 25_000L)
        viewModelScope.launch {
            repository.claimDailyBonus(prizeCents)
            delay(650L)
            showDailyWheelFlow.value = false
            showNotice("Daily Bonus credited: ${slice.label}.00 added to bankroll!")
        }
    }

    fun claimCourtesyRefill() {
        viewModelScope.launch {
            val ok = repository.claimCourtesyRefill()
            if (ok) {
                audioEngine.playRegularWin(5.0)
                showNotice("$250.00 Courtesy House Refill credited!")
            } else {
                showNotice("Courtesy refill is available when balance drops below $0.50")
            }
        }
    }

    fun showNotice(message: String) {
        viewModelScope.launch {
            bannerNoticeFlow.value = message
            delay(2_800L)
            if (bannerNoticeFlow.value == message) {
                bannerNoticeFlow.value = null
            }
        }
    }

    class Factory(
        private val repository: CasinoRepository,
        private val audioEngine: CasinoAudioEngine,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CasinoViewModel(repository, audioEngine) as T
        }
    }
}
