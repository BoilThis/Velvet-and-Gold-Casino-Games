package com.example.ui

import androidx.annotation.DrawableRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.audio.CasinoAudioEngine
import com.example.data.CasinoRepository
import com.example.data.CurrencyFormatter
import com.example.data.VipTier
import com.example.data.local.WalletSnapshot
import com.example.domain.AutoSpinMode
import com.example.domain.BonusBuyOption
import com.example.domain.CoralCollectBeam
import com.example.domain.Denomination
import com.example.domain.DragonEmberFlight
import com.example.domain.DragonPotType
import com.example.domain.DragonPowerOrbType
import com.example.domain.EnvelopePickSlot
import com.example.domain.EnvelopeRewardType
import com.example.domain.FreeSpinsVolatilityOption
import com.example.domain.JackpotPickCoin
import com.example.domain.JackpotTier
import com.example.domain.SlotCell
import com.example.domain.SlotMachineType
import com.example.domain.SlotMathEngine
import com.example.domain.SlotSymbol
import com.example.domain.SpinEvaluation
import com.example.domain.WheelSliceSpec
import com.example.domain.WinCelebrationTier
import com.example.domain.WinLineHit
import com.example.domain.WolfBlowDownWave
import com.example.domain.WolfBuzzsawSweep
import com.example.domain.WolfFrameLevel
import com.example.domain.WolfHouseReveal
import com.example.domain.WolfOverflowArc
import com.example.domain.WolfWheelOutcome
import com.example.domain.ZeusOrbFlight
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class CabinetLedMode { IDLE, SPINNING, ANTICIPATION, WIN, BONUS }

data class WheelBonusState(
    val title: String,
    val subtitle: String,
    val slices: List<WheelSliceSpec>,
    val targetSliceIndex: Int,
    val isWolfWheel: Boolean,
    val isSuperOrInnerTier: Boolean = false,
    val activePointerCount: Int = 1,
    val wheelMultiplier: Int = 1,
)

data class EnvelopePickState(
    val envelopes: List<EnvelopePickSlot>,
    val picksRemaining: Int = 3,
    val activePointers: Int = 1,
    val wheelMultiplier: Int = 1,
    val upgradeBoostCount: Int = 0,
    val baseCarryCents: Long = 0L,
)

data class JackpotPickState(
    val coins: List<JackpotPickCoin>,
    val tierCounts: Map<JackpotTier, Int> = emptyMap(),
    val tensionTiers: Set<JackpotTier> = emptySet(),
    val wonTier: JackpotTier? = null,
    val carryBonusCents: Long = 0L,
    val sourceLabel: String = "JACKPOT PICK",
)

data class VolatilityPickerState(
    val title: String,
    val subtitle: String,
    val options: List<FreeSpinsVolatilityOption>,
    val isZeus: Boolean,
    val carryCents: Long = 0L,
)

data class CoralCashCollectState(
    val spinsLeft: Int,
    val totalSpinsAwarded: Int,
    val mantasCollected: Int = 0,
    val stage: Int = 1,
    val activeMultiplier: Int = 1,
    val isSuperMode: Boolean = false,
    val accumulatedWinCents: Long = 0L,
    val lineWinsTotalCents: Long = 0L,
    val pearlCollectTotalCents: Long = 0L,
    val totalPearlsCollected: Int = 0,
    val jackpotsWonLabels: List<String> = emptyList(),
    val activeCollectBeam: CoralCollectBeam? = null,
    val activeSweepTotalCents: Long = 0L,
    val tidalSurgeCells: Set<Int> = emptySet(),
    val levelUpBanner: String? = null,
    val baseWinCarryCents: Long = 0L,
)

data class WolfBlowDownState(
    val featureTitle: String,
    val reveals: List<WolfHouseReveal>,
    val revealedCount: Int = 0,
    val accumulatedBonusCents: Long = 0L,
    val isWindGustActive: Boolean = false,
    val isFinished: Boolean = false,
    val gridRows: Int = 3,
    val currentWave: WolfBlowDownWave = WolfBlowDownWave.STRAW,
    val activeMansionSpinIndex: Int? = null,
    val pendingJackpotPick: Boolean = false,
    val upgradeFlashBanner: String? = null,
)

data class HoldAndSpinState(
    val lockedOrbs: Map<Int, SlotCell>,
    val respinsLeft: Int = 3,
    val maxRespins: Int = 3,
    val isRespinning: Boolean = false,
    val isLastSpotGrandChase: Boolean = false,
    val collectorFlashIndex: Int? = null,
    val grandWon: Boolean = false,
    val finished: Boolean = false,
    val activePots: Set<DragonPotType> = emptySet(),
    val unlockedRows: Int = 3,
    val manualWaitForRespin: Boolean = false,
    val autoRespinEnabled: Boolean = false,
    val activePowerFxType: DragonPowerOrbType = DragonPowerOrbType.NONE,
    val activePowerFxSourceIndex: Int? = null,
    val activePowerFxTargetIndices: Set<Int> = emptySet(),
    val unlockingRowIndex: Int? = null,
    val rowUnlockFlashBanner: String? = null,
    val baseLineCarryCents: Long = 0L,
    val stoppedColumnsCount: Int = 5,
    val anticipatingLastLife: Boolean = false,
    val recentBoostDeltas: Map<Int, String> = emptyMap(),
) {
    val totalLockedCents: Long get() = lockedOrbs.values.sumOf { it.orbCents }
}

data class BonusIntroState(
    val title: String,
    val subtitle: String,
    @DrawableRes val heroPropResId: Int,
    val accentColorHex: Long,
    val rules: List<String> = emptyList(),
    val goalBadge: String = "",
    val awaitingUserStart: Boolean = false,
)

data class BonusSummaryState(
    val title: String,
    val breakdownRows: List<Pair<String, String>>,
    val totalCents: Long,
    @DrawableRes val heroPropResId: Int,
    val accentColorHex: Long,
)

data class WolfFeatureFxState(
    val outcome: WolfWheelOutcome,
)

data class WinCelebrationState(
    val tier: WinCelebrationTier,
    val targetWinCents: Long,
    val displayedWinCents: Long,
    val label: String,
)

data class SlotCabinetUiState(
    val machine: SlotMachineType,
    val denom: Denomination = Denomination.ONE_CENT,
    val betCents: Long = 150L,
    val grid: List<SlotCell> = emptyList(),
    val wolfFrames: List<Int> = List(15) { 0 },
    val wolfActiveGridRows: Int = 3,
    val dragonPotLevels: Map<DragonPotType, Int> = DragonPotType.entries.associateWith { 1 },
    val dragonPulsingPots: Set<DragonPotType> = emptySet(),
    val isSpinning: Boolean = false,
    val stoppedReelsCount: Int = 5,
    val anticipationReelIndex: Int? = null,
    val ledMode: CabinetLedMode = CabinetLedMode.IDLE,
    val metamorphicPulseTick: Int = 0,
    val lineHits: List<WinLineHit> = emptyList(),
    val highlightedHitIndex: Int = -1,
    val showAllLineWinsFlash: Boolean = false,
    val lastWinCents: Long = 0L,
    val displayedWinCents: Long = 0L,
    val statusBanner: String = "GOOD LUCK!",
    val autoSpinMode: AutoSpinMode = AutoSpinMode.OFF,
    val autoSpinsLeft: Int = 0,
    val showPaytable: Boolean = false,
    val showBonusGuide: Boolean = false,
    val showAutoMenu: Boolean = false,
    val showBonusBuySheet: Boolean = false,
    val bonusFastMode: Boolean = false,
    val showVipLockNotice: String? = null,
    val hapticTriggerTick: Int = 0,
    val cabinetShakeTick: Int = 0,
    val cabinetShakeIntensity: Float = 0f,
    // On-Reel Live Choreography States
    val activeWolfBuzzsawSweep: WolfBuzzsawSweep? = null,
    val wolfBuzzsawProgress: Float = 0f,
    val activeWolfMegaHatCells: List<Int> = emptyList(),
    val activeWolfMegaHatSuper: Boolean = false,
    val activeWolfMansionCells: List<Int> = emptyList(),
    val activeWolfOverflowArcs: List<WolfOverflowArc> = emptyList(),
    val activeDragonEmberFlights: List<DragonEmberFlight> = emptyList(),
    val activeImperialExpandingCols: Set<Int> = emptySet(),
    val activeZeusOrbFlight: ZeusOrbFlight? = null,
    val zeusClusterCallout: String? = null,
    // Bonus & Feature States
    val bonusIntro: BonusIntroState? = null,
    val bonusSummary: BonusSummaryState? = null,
    val wolfFeatureFx: WolfFeatureFxState? = null,
    val envelopePick: EnvelopePickState? = null,
    val jackpotPick: JackpotPickState? = null,
    val volatilityPicker: VolatilityPickerState? = null,
    val activeWheelBonus: WheelBonusState? = null,
    val isWolfFreeSpinsActive: Boolean = false,
    val wolfFreeSpinsLeft: Int = 0,
    val wolfFreeSpinsFeatureLabel: String = "",
    val wolfFreeSpinsBaseWinCents: Long = 0L,
    val wolfBlowDown: WolfBlowDownState? = null,
    val coralCashCollect: CoralCashCollectState? = null,
    val holdAndSpin: HoldAndSpinState? = null,
    val imperialFreeSpinsLeft: Int = 0,
    val imperialStickyWilds: Map<Int, Int> = emptyMap(),
    val imperialBonusAccumulatedCents: Long = 0L,
    val zeusFreeSpinsLeft: Int = 0,
    val zeusPersistentMultiplier: Int = 1,
    val zeusBonusAccumulatedCents: Long = 0L,
    val zeusShatteringIndices: Set<Int> = emptySet(),
    val zeusCascadeCount: Int = 0,
    val zeusOrbMultiplierSum: Int = 1,
    val zeusLightningStrikeActive: Boolean = false,
    val celebration: WinCelebrationState? = null,
) {
    val isBusy: Boolean
        get() = isSpinning ||
            activeWolfBuzzsawSweep != null ||
            activeWolfMegaHatCells.isNotEmpty() ||
            activeWolfMansionCells.isNotEmpty() ||
            bonusIntro != null ||
            bonusSummary != null ||
            wolfFeatureFx != null ||
            envelopePick != null ||
            jackpotPick != null ||
            volatilityPicker != null ||
            activeWheelBonus != null ||
            wolfBlowDown != null ||
            coralCashCollect != null ||
            holdAndSpin != null ||
            isWolfFreeSpinsActive ||
            imperialFreeSpinsLeft > 0 ||
            zeusFreeSpinsLeft > 0
}

class SlotCabinetViewModel(
    private val initialMachine: SlotMachineType,
    private val repository: CasinoRepository,
    val audioEngine: CasinoAudioEngine,
    private val mathEngine: SlotMathEngine = SlotMathEngine(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SlotCabinetUiState(
            machine = initialMachine,
            stoppedReelsCount = initialMachine.gridCols,
            grid = mathEngine.createInitialGrid(initialMachine, 150L, Denomination.ONE_CENT),
        )
    )
    val uiState: StateFlow<SlotCabinetUiState> = _uiState.asStateFlow()

    private var spinJob: Job? = null
    private var lineCycleJob: Job? = null
    private var countUpJob: Job? = null
    private var blowDownJob: Job? = null
    private var holdRespinJob: Job? = null

    private var bonusStartGate: CompletableDeferred<Unit>? = null
    private var bonusSummaryGate: CompletableDeferred<Unit>? = null

    @Volatile
    private var slamStopRequested = false

    @Volatile
    private var skipCountUpRequested = false

    @Volatile
    private var slowRollSpeedUpRequested = false

    fun getBonusBuyOptions(): List<BonusBuyOption> =
        mathEngine.getBonusBuyOptions(_uiState.value.machine)

    fun toggleBonusGuide(show: Boolean) {
        audioEngine.playUiClick()
        _uiState.update { it.copy(showBonusGuide = show) }
    }

    fun toggleBonusFastMode() {
        audioEngine.playUiClick()
        _uiState.update { it.copy(bonusFastMode = !it.bonusFastMode) }
    }

    fun onConfirmStartBonus() {
        audioEngine.playUiClick()
        bonusStartGate?.complete(Unit)
    }

    fun onCollectBonusSummary() {
        audioEngine.playUiClick()
        bonusSummaryGate?.complete(Unit)
    }

    fun onTapSpeedUp() {
        slowRollSpeedUpRequested = true
    }

    private fun bonusReelStepMs(baseMs: Long): Long =
        if (_uiState.value.bonusFastMode) (baseMs * 0.52f).toLong().coerceAtLeast(85L) else baseMs

    private suspend fun speedUpDelay(totalMs: Long) {
        slowRollSpeedUpRequested = false
        val scaledMs = if (_uiState.value.bonusFastMode) (totalMs * 0.55f).toLong().coerceAtLeast(90L) else totalMs
        var elapsed = 0L
        while (elapsed < scaledMs && !slowRollSpeedUpRequested) {
            val step = minOf(45L, scaledMs - elapsed)
            delay(step)
            elapsed += step
        }
    }

    fun selectDenomination(denom: Denomination, currentVipTier: VipTier) {
        if (_uiState.value.isBusy) return
        audioEngine.playUiClick()
        val allowedBets = denom.betLadderCents.filter { it <= currentVipTier.maxUnlockedBetCents }
        if (allowedBets.isEmpty()) {
            showVipNotice("Reach Gold VIP ($1,000+ wagered) to unlock High-Limit bets!")
            return
        }
        val nextBet = allowedBets.firstOrNull { it >= _uiState.value.betCents } ?: allowedBets.last()
        _uiState.update {
            it.copy(
                denom = denom,
                betCents = nextBet,
                lineHits = emptyList(),
                highlightedHitIndex = -1,
                showAllLineWinsFlash = false,
                statusBanner = "${denom.label} DENOM • BET ${CurrencyFormatter.formatDollars(nextBet)}",
            )
        }
    }

    fun stepBet(delta: Int, currentVipTier: VipTier) {
        if (_uiState.value.isBusy) return
        val state = _uiState.value
        val ladder = state.denom.betLadderCents
        val currentIdx = ladder.indexOf(state.betCents).takeIf { it >= 0 } ?: 0
        val targetIdx = (currentIdx + delta).coerceIn(0, ladder.lastIndex)
        val targetBet = ladder[targetIdx]
        if (targetBet > currentVipTier.maxUnlockedBetCents) {
            val reqTier = if (targetBet >= 10_000L) "Platinum Salon" else "Gold High-Limit"
            showVipNotice("${CurrencyFormatter.formatDollars(targetBet)} unlocks at $reqTier VIP!")
            return
        }
        if (targetBet != state.betCents) {
            audioEngine.playUiClick()
            _uiState.update {
                it.copy(
                    betCents = targetBet,
                    lineHits = emptyList(),
                    highlightedHitIndex = -1,
                    showAllLineWinsFlash = false,
                    statusBanner = "BET SET TO ${CurrencyFormatter.formatDollars(targetBet)}",
                )
            }
        }
    }

    fun selectMaxBet(currentVipTier: VipTier) {
        if (_uiState.value.isBusy) return
        val state = _uiState.value
        val maxAllowed = state.denom.betLadderCents
            .filter { it <= currentVipTier.maxUnlockedBetCents }
            .maxOrNull() ?: state.betCents
        audioEngine.playUiClick()
        _uiState.update {
            it.copy(
                betCents = maxAllowed,
                statusBanner = "MAX BET ${CurrencyFormatter.formatDollars(maxAllowed)}",
            )
        }
    }

    fun togglePaytable(show: Boolean) {
        audioEngine.playUiClick()
        _uiState.update { it.copy(showPaytable = show) }
    }

    fun toggleAutoMenu(show: Boolean) {
        audioEngine.playUiClick()
        _uiState.update { it.copy(showAutoMenu = show) }
    }

    fun toggleBonusBuySheet(show: Boolean) {
        if (show && _uiState.value.isBusy) return
        audioEngine.playUiClick()
        _uiState.update { it.copy(showBonusBuySheet = show) }
    }

    fun purchaseVirtualBonus(option: BonusBuyOption) {
        val state = _uiState.value
        if (state.isBusy) return
        val costCents = state.betCents * option.costMultiplier
        _uiState.update { it.copy(showBonusBuySheet = false) }
        pauseAutoSpinOnBonus()
        lineCycleJob?.cancel()
        countUpJob?.cancel()

        viewModelScope.launch {
            val deducted = repository.deductWager(costCents)
            if (!deducted) {
                showVipNotice("Insufficient virtual credits! Lower bet or visit Cashier refill.")
                return@launch
            }
            audioEngine.playBigWinFanfare(isGrand = false)
            val wallet = repository.walletFlow.first()
            when (option.id) {
                "CORAL_COLLECT_SPINS" -> launchCoralCashCollectFreeSpins(
                    initialSpins = 10,
                    startStage2 = false,
                    baseWinCarryCents = 0L,
                )
                "CORAL_SUPER_TIDE" -> launchCoralCashCollectFreeSpins(
                    initialSpins = 10,
                    startStage2 = true,
                    baseWinCarryCents = 0L,
                )
                "DRAGON_HOLD_2POT" -> {
                    val orbs = mathEngine.generateFeatureBuyDragonOrbs(state.betCents, state.denom, wallet.majorPoolCents)
                    val twoPots = DragonPotType.entries.shuffled().take(2).toSet()
                    launchDragonHoldAndSpin(orbs, activePots = twoPots, baseLineWinCents = 0L)
                }
                "DRAGON_HOLD_ALL3" -> {
                    val orbs = mathEngine.generateFeatureBuyDragonOrbs(state.betCents, state.denom, wallet.majorPoolCents)
                    launchDragonHoldAndSpin(orbs, activePots = DragonPotType.entries.toSet(), baseLineWinCents = 0L)
                }
                "DRAGON_JACKPOT_PICK" -> {
                    launchMatchThreeJackpotPick(carryBonusCents = 0L, sourceLabel = "ROYAL JACKPOT VAULT")
                }
                "IMPERIAL_ENVELOPES" -> launchImperialEnvelopePick(baseLineWinCents = 0L)
                "IMPERIAL_VOLATILITY" -> openImperialVolatilityPicker(carryCents = 0L)
                "ZEUS_FREE_SPINS" -> openZeusVolatilityPicker(carryCents = 0L)
                "ZEUS_SUPER_15X" -> {
                    val superOpt = FreeSpinsVolatilityOption(
                        id = "ZEUS_SUPER_15X",
                        title = "SUPER ALCHEMY",
                        subtitle = "12 Spins starting at 5× Persistent Multiplier!",
                        badgeText = "12 SPINS • 5× START",
                        spinsCount = 12,
                        startingMultiplier = 5,
                        accentHex = 0xFFF4D078,
                    )
                    runZeusOlympusFreeSpins(superOpt, carryCents = 0L)
                }
            }
        }
    }

    fun startAutoSpin(mode: AutoSpinMode) {
        audioEngine.playUiClick()
        _uiState.update {
            it.copy(
                showAutoMenu = false,
                autoSpinMode = mode,
                autoSpinsLeft = mode.spinsRemaining,
            )
        }
        if (mode != AutoSpinMode.OFF && !_uiState.value.isBusy) {
            onSpinOrSlamStopPressed()
        }
    }

    fun cancelAutoSpin() {
        audioEngine.playUiClick()
        _uiState.update { it.copy(autoSpinMode = AutoSpinMode.OFF, autoSpinsLeft = 0) }
    }

    fun onTapCountUpOrCelebration() {
        if (_uiState.value.celebration != null || countUpJob?.isActive == true) {
            skipCountUpRequested = true
        }
    }

    fun onSpinOrSlamStopPressed() {
        val state = _uiState.value
        if (state.celebration != null) {
            skipCountUpRequested = true
            return
        }
        if (state.isSpinning) {
            if (state.anticipationReelIndex == null) {
                slamStopRequested = true
            }
            return
        }
        if (state.isBusy) return

        lineCycleJob?.cancel()
        countUpJob?.cancel()
        spinJob = viewModelScope.launch {
            executeBaseSpinCycle()
        }
    }

    private suspend fun executeBaseSpinCycle() {
        val state = _uiState.value
        val deducted = repository.deductWager(state.betCents)
        if (!deducted) {
            _uiState.update {
                it.copy(
                    autoSpinMode = AutoSpinMode.OFF,
                    autoSpinsLeft = 0,
                    statusBanner = "LOW BALANCE — LOWER BET OR VISIT CASHIER REFILL",
                )
            }
            return
        }

        slamStopRequested = false
        skipCountUpRequested = false
        audioEngine.playSpinStart()

        val eval = mathEngine.evaluateBaseSpin(
            machine = state.machine,
            betCents = state.betCents,
            denom = state.denom,
            currentWolfFrames = state.wolfFrames,
        )

        _uiState.update {
            it.copy(
                isSpinning = true,
                stoppedReelsCount = 0,
                anticipationReelIndex = null,
                ledMode = CabinetLedMode.SPINNING,
                lineHits = emptyList(),
                highlightedHitIndex = -1,
                showAllLineWinsFlash = false,
                lastWinCents = 0L,
                displayedWinCents = 0L,
                zeusShatteringIndices = emptySet(),
                zeusCascadeCount = 0,
                zeusOrbMultiplierSum = 1,
                dragonPulsingPots = emptySet(),
                statusBanner = "GOOD LUCK!",
                grid = eval.finalGrid,
            )
        }

        val totalCols = state.machine.gridCols
        for (col in 0 until totalCols) {
            val inAnticipation = eval.anticipationFromReel != null && col >= eval.anticipationFromReel
            if (inAnticipation) {
                _uiState.update {
                    it.copy(
                        anticipationReelIndex = col,
                        ledMode = CabinetLedMode.ANTICIPATION,
                        statusBanner = "BONUS ANTICIPATION!",
                        hapticTriggerTick = it.hapticTriggerTick + 1,
                    )
                }
                for (pulse in 0 until 5) {
                    audioEngine.playAnticipationPulse(pulse + col)
                    delay(165L)
                }
            } else if (!slamStopRequested) {
                delay(if (col == 0) 340L else 175L)
            } else {
                delay(35L)
            }

            _uiState.update { it.copy(stoppedReelsCount = col + 1) }
            audioEngine.playReelStop(col)

            if (col in eval.scatterLandReels) {
                val scattersSoFar = eval.scatterLandReels.count { it <= col }
                audioEngine.playScatterLand(scattersSoFar)
                _uiState.update {
                    it.copy(
                        metamorphicPulseTick = it.metamorphicPulseTick + 1,
                        hapticTriggerTick = it.hapticTriggerTick + 1,
                    )
                }
            }
        }

        _uiState.update {
            it.copy(
                isSpinning = false,
                anticipationReelIndex = null,
            )
        }

        // Launch blazing Dragon Ember-to-Pot Flight Arcs before swelling the Metamorphic Pots!
        if (state.machine == SlotMachineType.DRAGON_HOLD_SPIN && eval.dragonPotEmbers.isNotEmpty()) {
            if (eval.dragonEmberFlights.isNotEmpty()) {
                audioEngine.playEmberLaunch()
                _uiState.update { it.copy(activeDragonEmberFlights = eval.dragonEmberFlights) }
                speedUpDelay(480L)
            }
            _uiState.update { cur ->
                val updatedLevels = cur.dragonPotLevels.toMutableMap()
                eval.dragonPotEmbers.forEach { pot ->
                    val next = ((updatedLevels[pot] ?: 1) + 1).coerceAtMost(5)
                    updatedLevels[pot] = next
                }
                cur.copy(
                    activeDragonEmberFlights = emptyList(),
                    dragonPotLevels = updatedLevels,
                    dragonPulsingPots = eval.dragonPotEmbers,
                    hapticTriggerTick = cur.hapticTriggerTick + 1,
                )
            }
        }

        // Handle Zeus Cascading Tumble sequence if winning clusters formed
        if (state.machine == SlotMachineType.ZEUS_CASCADES && eval.zeusCascadeSteps.isNotEmpty()) {
            playZeusCascadeSequence(eval, isFreeSpin = false)
        }

        // Check for Multi-Stage Bonus Round triggers
        when {
            eval.coralTriggerFreeSpinsCount > 0 -> {
                pauseAutoSpinOnBonus()
                launchCoralCashCollectFreeSpins(
                    initialSpins = eval.coralTriggerFreeSpinsCount,
                    startStage2 = false,
                    baseWinCarryCents = eval.totalWinCents,
                )
                return
            }
            eval.triggerHoldAndSpin -> {
                pauseAutoSpinOnBonus()
                val initialLocked = eval.finalGrid.withIndex()
                    .filter { it.value.symbol == SlotSymbol.FIREBALL_ORB }
                    .associate { it.index to it.value }
                launchDragonHoldAndSpin(
                    initialLocked = initialLocked,
                    activePots = eval.triggerDragonPots.ifEmpty { setOf(DragonPotType.CRIMSON_EXPAND) },
                    baseLineWinCents = eval.totalWinCents,
                )
                return
            }
            eval.triggerJackpotPick -> {
                pauseAutoSpinOnBonus()
                launchMatchThreeJackpotPick(
                    carryBonusCents = eval.totalWinCents,
                    sourceLabel = "GOLD POT JACKPOT PICK",
                )
                return
            }
            eval.triggerImperialWheel -> {
                pauseAutoSpinOnBonus()
                launchImperialEnvelopePick(baseLineWinCents = eval.totalWinCents)
                return
            }
            eval.triggerZeusFreeSpins -> {
                pauseAutoSpinOnBonus()
                openZeusVolatilityPicker(carryCents = eval.totalWinCents)
                return
            }
        }

        // Standard spin resolution & count-up
        val finalWin = eval.totalWinCents
        repository.recordSpinOutcome(
            machineId = state.machine.id,
            machineTitle = state.machine.title,
            betCents = state.betCents,
            winCents = finalWin,
            bonusTriggered = false,
            bonusLabel = eval.bonusLabel,
        )

        if (finalWin > 0L) {
            val hasMultiLines = eval.lineHits.size > 1
            val statusMsg = when {
                eval.wolfOverflowBonusCents > 0L -> "VAULT OVERFLOW +${CurrencyFormatter.formatDollars(eval.wolfOverflowBonusCents)}!"
                eval.zeusTotalOrbMultiplier > 1 -> "${eval.zeusCascadeCountLabel()} • ${eval.zeusTotalOrbMultiplier}× ELIXIR WIN!"
                hasMultiLines -> "${eval.lineHits.size} WINNING LINES • ${CurrencyFormatter.formatDollars(finalWin)}"
                eval.lineHits.isNotEmpty() -> "${eval.lineHits.first().label} • ${CurrencyFormatter.formatDollars(finalWin)}"
                else -> "WIN ${CurrencyFormatter.formatDollars(finalWin)}"
            }
            _uiState.update {
                it.copy(
                    lineHits = eval.lineHits,
                    highlightedHitIndex = if (eval.lineHits.isNotEmpty()) 0 else -1,
                    showAllLineWinsFlash = hasMultiLines,
                    lastWinCents = finalWin,
                    ledMode = CabinetLedMode.WIN,
                    statusBanner = statusMsg,
                )
            }
            startLineHitCycling()
            animateWinCountUp(finalWin, state.betCents, hitJackpot = false)
        } else {
            _uiState.update {
                it.copy(
                    showAllLineWinsFlash = false,
                    ledMode = CabinetLedMode.IDLE,
                    statusBanner = "SPIN AGAIN",
                )
            }
        }

        scheduleNextAutoSpinIfActive()
    }

    private fun SpinEvaluation.zeusCascadeCountLabel(): String = "${zeusCascadeSteps.size}× TUMBLE"

    private suspend fun playZeusCascadeSequence(
        eval: SpinEvaluation,
        isFreeSpin: Boolean = false,
        startingPersistentMult: Int = 1,
    ) {
        var runningBaseCents = 0L
        eval.zeusCascadeSteps.forEachIndexed { stepIdx, step ->
            audioEngine.playThunderCascade(stepIdx + 1)
            runningBaseCents += step.stepBaseWinCents
            val callout = "${step.matchCount}× ${step.winningSymbol.shortLabel} • +${CurrencyFormatter.formatDollars(step.stepBaseWinCents)}"
            _uiState.update {
                it.copy(
                    grid = step.gridBeforeShatter,
                    zeusShatteringIndices = step.winningIndices,
                    zeusCascadeCount = stepIdx + 1,
                    zeusClusterCallout = callout,
                    ledMode = CabinetLedMode.WIN,
                    displayedWinCents = runningBaseCents,
                    statusBanner = "TUMBLE ${stepIdx + 1}: $callout",
                    hapticTriggerTick = it.hapticTriggerTick + 1,
                    cabinetShakeTick = it.cabinetShakeTick + 1,
                    cabinetShakeIntensity = 4.5f,
                )
            }
            speedUpDelay(680L)
            _uiState.update { it.copy(zeusShatteringIndices = emptySet(), zeusClusterCallout = null) }
            speedUpDelay(210L)
        }

        _uiState.update { it.copy(grid = eval.zeusFinalGrid) }

        val orbCells = eval.zeusFinalGrid.withIndex()
            .filter { it.value.symbol == SlotSymbol.LIGHTNING_ORB }
            .mapIndexed { seqIdx, indexed ->
                ZeusOrbFlight(
                    fromCell = indexed.index,
                    multiplierValue = indexed.value.multiplierValue,
                    sequenceIndex = seqIdx,
                )
            }

        // Sequential Orb-to-Pedestal Lightning Flight choreography!
        if (orbCells.isNotEmpty() && eval.zeusAddedOrbMultiplier > 0) {
            var runningMult = if (isFreeSpin) startingPersistentMult else 0
            orbCells.forEachIndexed { i, flight ->
                audioEngine.playOrbTransfer(i)
                _uiState.update {
                    it.copy(
                        activeZeusOrbFlight = flight,
                        zeusLightningStrikeActive = true,
                        cabinetShakeTick = it.cabinetShakeTick + 1,
                        cabinetShakeIntensity = 7.5f,
                        hapticTriggerTick = it.hapticTriggerTick + 1,
                        statusBanner = "✦ ELIXIR +${flight.multiplierValue}× CHARGING CHALICE!",
                    )
                }
                speedUpDelay(460L)
                runningMult += flight.multiplierValue
                _uiState.update {
                    it.copy(
                        zeusPersistentMultiplier = if (isFreeSpin) runningMult else it.zeusPersistentMultiplier,
                        zeusOrbMultiplierSum = runningMult.coerceAtLeast(1),
                        statusBanner = if (isFreeSpin) {
                            "✦ CHALICE CHARGED TO ${runningMult}×! (${CurrencyFormatter.formatDollars(runningBaseCents)} × ${runningMult}×)"
                        } else {
                            "✦ ${CurrencyFormatter.formatDollars(runningBaseCents)} × ${runningMult}× = ${CurrencyFormatter.formatDollars(eval.totalWinCents)}!"
                        },
                    )
                }
            }
            _uiState.update { it.copy(activeZeusOrbFlight = null) }
            audioEngine.playBigWinFanfare(isGrand = eval.zeusTotalOrbMultiplier >= 25)
            speedUpDelay(580L)
            _uiState.update { it.copy(zeusLightningStrikeActive = false) }
        } else if (eval.zeusTotalOrbMultiplier > 1) {
            _uiState.update {
                it.copy(
                    zeusOrbMultiplierSum = eval.zeusTotalOrbMultiplier,
                    zeusLightningStrikeActive = true,
                    cabinetShakeTick = it.cabinetShakeTick + 1,
                    cabinetShakeIntensity = 6f,
                    hapticTriggerTick = it.hapticTriggerTick + 1,
                    statusBanner = "✦ ${CurrencyFormatter.formatDollars(runningBaseCents)} × ${eval.zeusTotalOrbMultiplier}× = ${CurrencyFormatter.formatDollars(eval.totalWinCents)}!",
                )
            }
            audioEngine.playThunderCascade(4)
            speedUpDelay(680L)
            _uiState.update { it.copy(zeusLightningStrikeActive = false) }
        }
    }

    private suspend fun showBonusIntroSplash(
        title: String,
        subtitle: String,
        @DrawableRes heroPropResId: Int,
        accentColorHex: Long,
        rules: List<String> = emptyList(),
        goalBadge: String = "",
        awaitUserStart: Boolean = false,
    ) {
        audioEngine.playBigWinFanfare(isGrand = false)
        val gate = if (awaitUserStart) CompletableDeferred<Unit>().also { bonusStartGate = it } else null
        _uiState.update {
            it.copy(
                ledMode = CabinetLedMode.BONUS,
                hapticTriggerTick = it.hapticTriggerTick + 1,
                bonusIntro = BonusIntroState(
                    title = title,
                    subtitle = subtitle,
                    heroPropResId = heroPropResId,
                    accentColorHex = accentColorHex,
                    rules = rules,
                    goalBadge = goalBadge,
                    awaitingUserStart = awaitUserStart,
                ),
            )
        }
        if (gate != null) {
            gate.await()
            bonusStartGate = null
        } else {
            speedUpDelay(1_200L)
        }
        _uiState.update { it.copy(bonusIntro = null) }
    }

    private suspend fun showBonusSummaryReceipt(
        title: String,
        subtitle: String,
        @DrawableRes heroPropResId: Int,
        accentColorHex: Long,
        totalWinCents: Long,
        breakdownLines: List<Pair<String, String>>,
    ) {
        val gate = CompletableDeferred<Unit>().also { bonusSummaryGate = it }
        val rows = buildList {
            if (subtitle.isNotBlank()) add("Feature" to subtitle)
            addAll(breakdownLines)
        }
        _uiState.update {
            it.copy(
                bonusSummary = BonusSummaryState(
                    title = title,
                    breakdownRows = rows,
                    totalCents = totalWinCents,
                    heroPropResId = heroPropResId,
                    accentColorHex = accentColorHex,
                ),
            )
        }
        gate.await()
        bonusSummaryGate = null
        _uiState.update { it.copy(bonusSummary = null) }
    }

    // region --- Sunken Coral Kingdom: Cash-Collect Free Spins (Big Bass Style) ---

    private fun launchCoralCashCollectFreeSpins(
        initialSpins: Int,
        startStage2: Boolean,
        baseWinCarryCents: Long,
    ) {
        viewModelScope.launch {
            val featureLabel = if (startStage2) "SUPER TIDE FREE SPINS" else "CORAL CASH-COLLECT SPINS"
            val startMantas = if (startStage2) 4 else 0
            val startStage = mathEngine.coralTrailStageForMantas(startMantas)
            val startMult = mathEngine.coralTrailMultiplierForMantas(startMantas)

            showBonusIntroSplash(
                title = featureLabel,
                subtitle = if (startStage2) {
                    "$initialSpins FREE SPINS STARTING AT 2× CASH + BOOSTED PEARLS!"
                } else {
                    "$initialSpins FREE SPINS • GOLDEN MANTA COLLECTS EVERY PEARL!"
                },
                heroPropResId = R.drawable.prop_coral_tidal_manta,
                accentColorHex = 0xFF2DD4BF,
                goalBadge = "$initialSpins CASH-COLLECT SPINS",
                rules = listOf(
                    "Treasure Pearls display instant Cash prizes plus MINI, MINOR, MAJOR & GRAND Jackpots.",
                    "Golden Manta Collectors act as WILDS and sweep up EVERY visible Pearl on screen!",
                    "Every 4 Mantas collected on the Tidal Trail awards +10 Extra Spins and upgrades Cash to 2× → 3× → 10×!",
                ),
                awaitUserStart = true,
            )

            var spinsLeft = initialSpins
            var totalSpinsAwarded = initialSpins
            var mantasCollected = startMantas
            var stage = startStage
            var activeMult = startMult
            var accumWin = baseWinCarryCents
            var lineWinsTotal = 0L
            var pearlCollectTotal = 0L
            var totalPearlsCollected = 0
            val jackpotsWonLabels = mutableListOf<String>()
            var hitMajor = false
            var hitGrand = false

            _uiState.update {
                it.copy(
                    ledMode = CabinetLedMode.BONUS,
                    lineHits = emptyList(),
                    highlightedHitIndex = -1,
                    showAllLineWinsFlash = false,
                    displayedWinCents = accumWin,
                    coralCashCollect = CoralCashCollectState(
                        spinsLeft = spinsLeft,
                        totalSpinsAwarded = totalSpinsAwarded,
                        mantasCollected = mantasCollected,
                        stage = stage,
                        activeMultiplier = activeMult,
                        isSuperMode = startStage2,
                        accumulatedWinCents = accumWin,
                        baseWinCarryCents = baseWinCarryCents,
                    ),
                    statusBanner = "$featureLabel • $spinsLeft FREE SPINS AT ${activeMult}×!",
                )
            }
            speedUpDelay(550L)

            while (spinsLeft > 0) {
                spinsLeft--
                audioEngine.playSpinStart()
                val curState = _uiState.value
                val wallet = repository.walletFlow.first()

                val eval = mathEngine.evaluateCoralCashCollectFreeSpin(
                    betCents = curState.betCents,
                    denom = curState.denom,
                    stageMultiplier = activeMult,
                    majorPoolCents = wallet.majorPoolCents,
                    grandPoolCents = wallet.grandPoolCents,
                    isSuperBoost = startStage2,
                )

                // If Tidal Surge Rescue triggered, show the pre-surge grid first so the rescue splash is visible!
                val reelStopGrid = if (eval.coralTidalSurgeIndices.isNotEmpty()) {
                    val surgeSet = eval.coralTidalSurgeIndices.toSet()
                    eval.finalGrid.mapIndexed { idx, cell ->
                        if (idx in surgeSet) SlotCell(SlotSymbol.WOLF_STRAW) else cell
                    }
                } else {
                    eval.finalGrid
                }

                _uiState.update {
                    it.copy(
                        isSpinning = true,
                        stoppedReelsCount = 0,
                        lineHits = emptyList(),
                        highlightedHitIndex = -1,
                        showAllLineWinsFlash = false,
                        grid = reelStopGrid,
                        coralCashCollect = it.coralCashCollect?.copy(
                            spinsLeft = spinsLeft,
                            activeCollectBeam = null,
                            activeSweepTotalCents = 0L,
                            tidalSurgeCells = emptySet(),
                            levelUpBanner = null,
                        ),
                        statusBanner = "STAGE $stage (${activeMult}×) • $spinsLeft SPINS LEFT • TAP REELS TO SPEED UP",
                    )
                }

                for (c in 0 until 5) {
                    speedUpDelay(bonusReelStepMs(if (c == 0) 290L else 210L))
                    _uiState.update { it.copy(stoppedReelsCount = c + 1) }
                    audioEngine.playReelStop(c)
                    if (c in eval.scatterLandReels) {
                        val collectorsSoFar = eval.scatterLandReels.count { it <= c }
                        audioEngine.playScatterLand(collectorsSoFar.coerceAtMost(4))
                        _uiState.update { it.copy(hapticTriggerTick = it.hapticTriggerTick + 1) }
                    }
                }

                _uiState.update { it.copy(isSpinning = false) }

                // 1) Tidal Surge Rescue Splash (when Golden Manta lands alone and washes new Cash Pearls onto the reels!)
                if (eval.coralTidalSurgeIndices.isNotEmpty()) {
                    audioEngine.playBigWinFanfare(isGrand = false)
                    _uiState.update {
                        it.copy(
                            coralCashCollect = it.coralCashCollect?.copy(
                                tidalSurgeCells = eval.coralTidalSurgeIndices.toSet(),
                            ),
                            cabinetShakeTick = it.cabinetShakeTick + 1,
                            cabinetShakeIntensity = 5.5f,
                            hapticTriggerTick = it.hapticTriggerTick + 1,
                            statusBanner = "✦ TIDAL SURGE! ${eval.coralTidalSurgeIndices.size} CASH PEARLS WASHED ASHORE!",
                        )
                    }
                    speedUpDelay(460L)
                    _uiState.update {
                        it.copy(
                            grid = eval.finalGrid,
                            coralCashCollect = it.coralCashCollect?.copy(
                                tidalSurgeCells = eval.coralTidalSurgeIndices.toSet(),
                            ),
                        )
                    }
                    speedUpDelay(420L)
                    _uiState.update {
                        it.copy(coralCashCollect = it.coralCashCollect?.copy(tidalSurgeCells = emptySet()))
                    }
                }

                // 2) 243-Ways Line Wins (Golden Manta Collector also acts as Wild!)
                val lineWin = eval.lineHits.sumOf { it.payoutCents }
                if (lineWin > 0L) {
                    lineWinsTotal += lineWin
                    accumWin += lineWin
                    audioEngine.playRegularWin(lineWin.toDouble() / curState.betCents.coerceAtLeast(1L))
                    _uiState.update {
                        it.copy(
                            lineHits = eval.lineHits,
                            highlightedHitIndex = 0,
                            showAllLineWinsFlash = eval.lineHits.size > 1,
                            displayedWinCents = accumWin,
                            coralCashCollect = it.coralCashCollect?.copy(
                                accumulatedWinCents = accumWin,
                                lineWinsTotalCents = lineWinsTotal,
                            ),
                            statusBanner = "243-WAYS WIN +${CurrencyFormatter.formatDollars(lineWin)}!",
                        )
                    }
                    speedUpDelay(if (eval.coralCollectBeams.isNotEmpty()) 480L else 700L)
                    _uiState.update {
                        it.copy(
                            lineHits = emptyList(),
                            highlightedHitIndex = -1,
                            showAllLineWinsFlash = false,
                        )
                    }
                }

                // 3) Sequential Pearl-to-Manta Cash & Jackpot Collect Beams!
                if (eval.coralCollectBeams.isNotEmpty()) {
                    var spinSweepRunning = 0L
                    val perBeamMs = when {
                        eval.coralCollectBeams.size >= 8 -> 150L
                        eval.coralCollectBeams.size >= 5 -> 200L
                        else -> 280L
                    }
                    eval.coralCollectBeams.forEachIndexed { idx, beam ->
                        spinSweepRunning += beam.multipliedCents
                        pearlCollectTotal += beam.multipliedCents
                        accumWin += beam.multipliedCents
                        totalPearlsCollected++

                        val jp = beam.jackpotTier
                        if (jp != null) {
                            jackpotsWonLabels.add(jp.label)
                            if (jp == JackpotTier.MAJOR) hitMajor = true
                            if (jp == JackpotTier.GRAND) hitGrand = true
                            audioEngine.playBigWinFanfare(isGrand = jp == JackpotTier.GRAND || jp == JackpotTier.MAJOR)
                        } else {
                            audioEngine.playCoinTick(idx + 2)
                        }

                        val multSuffix = if (jp == null && activeMult > 1) " (${activeMult}×)" else ""
                        val statusMsg = if (jp != null) {
                            "★ ${jp.label} JACKPOT PEARL • +${CurrencyFormatter.formatDollars(beam.multipliedCents)}!"
                        } else {
                            "✦ MANTA COLLECTED +${CurrencyFormatter.formatDollars(beam.multipliedCents)}$multSuffix!"
                        }

                        _uiState.update {
                            it.copy(
                                displayedWinCents = accumWin,
                                hapticTriggerTick = it.hapticTriggerTick + 1,
                                cabinetShakeTick = if (jp != null) it.cabinetShakeTick + 1 else it.cabinetShakeTick,
                                cabinetShakeIntensity = if (jp != null) 7.5f else it.cabinetShakeIntensity,
                                coralCashCollect = it.coralCashCollect?.copy(
                                    accumulatedWinCents = accumWin,
                                    pearlCollectTotalCents = pearlCollectTotal,
                                    totalPearlsCollected = totalPearlsCollected,
                                    jackpotsWonLabels = jackpotsWonLabels.toList(),
                                    activeCollectBeam = beam,
                                    activeSweepTotalCents = spinSweepRunning,
                                ),
                                statusBanner = statusMsg,
                            )
                        }
                        speedUpDelay(if (jp != null) 620L else perBeamMs)
                    }

                    _uiState.update {
                        it.copy(
                            coralCashCollect = it.coralCashCollect?.copy(
                                activeCollectBeam = null,
                            ),
                            statusBanner = "✦ TOTAL COLLECTED THIS SPIN: +${CurrencyFormatter.formatDollars(spinSweepRunning)}!",
                        )
                    }
                    speedUpDelay(460L)
                }

                // 4) Advance 4-Stage Tidal Collector Trail (every 4 Mantas = +10 Spins & next multiplier 2x -> 3x -> 10x!)
                if (eval.coralMantasLanded > 0) {
                    val prevMantas = mantasCollected
                    mantasCollected += eval.coralMantasLanded
                    val milestonesCrossed = listOf(4, 8, 12).count { m -> prevMantas < m && mantasCollected >= m }

                    if (milestonesCrossed > 0) {
                        val extraSpins = milestonesCrossed * 10
                        spinsLeft += extraSpins
                        totalSpinsAwarded += extraSpins
                        stage = mathEngine.coralTrailStageForMantas(mantasCollected)
                        activeMult = mathEngine.coralTrailMultiplierForMantas(mantasCollected)
                        audioEngine.playBigWinFanfare(isGrand = stage >= 4)
                        val banner = "✦ STAGE $stage UNLOCKED! +$extraSpins FREE SPINS & ${activeMult}× PEARLS!"
                        _uiState.update {
                            it.copy(
                                coralCashCollect = it.coralCashCollect?.copy(
                                    spinsLeft = spinsLeft,
                                    totalSpinsAwarded = totalSpinsAwarded,
                                    mantasCollected = mantasCollected,
                                    stage = stage,
                                    activeMultiplier = activeMult,
                                    activeSweepTotalCents = 0L,
                                    levelUpBanner = banner,
                                ),
                                cabinetShakeTick = it.cabinetShakeTick + 1,
                                cabinetShakeIntensity = 8f,
                                hapticTriggerTick = it.hapticTriggerTick + 1,
                                statusBanner = banner,
                            )
                        }
                        speedUpDelay(1_050L)
                    } else {
                        _uiState.update {
                            it.copy(
                                coralCashCollect = it.coralCashCollect?.copy(
                                    mantasCollected = mantasCollected,
                                    activeSweepTotalCents = 0L,
                                ),
                            )
                        }
                        if (eval.coralCollectBeams.isEmpty()) {
                            speedUpDelay(360L)
                        }
                    }
                } else if (lineWin == 0L) {
                    speedUpDelay(340L)
                }
            }

            // Finalize Cash-Collect Free Spins & present itemized receipt!
            val finalState = _uiState.value
            val hitAnyJp = jackpotsWonLabels.isNotEmpty()
            repository.recordSpinOutcome(
                machineId = finalState.machine.id,
                machineTitle = finalState.machine.title,
                betCents = finalState.betCents,
                winCents = accumWin,
                bonusTriggered = true,
                bonusLabel = featureLabel,
                resetMajorPool = hitMajor,
                resetGrandPool = hitGrand,
            )
            _uiState.update {
                it.copy(
                    coralCashCollect = null,
                    lastWinCents = accumWin,
                    ledMode = CabinetLedMode.WIN,
                    statusBanner = "$featureLabel PAID ${CurrencyFormatter.formatDollars(accumWin)}!",
                )
            }
            val breakdown = buildList {
                if (baseWinCarryCents > 0L) add("Trigger Spin Win" to CurrencyFormatter.formatDollars(baseWinCarryCents))
                if (lineWinsTotal > 0L) add("243-Ways Line Wins" to CurrencyFormatter.formatDollars(lineWinsTotal))
                add("Pearls Collected ($totalPearlsCollected)" to CurrencyFormatter.formatDollars(pearlCollectTotal))
                add("Tidal Trail Reached" to "Stage $stage (${activeMult}× Cash)")
                if (jackpotsWonLabels.isNotEmpty()) {
                    add("Jackpots Won" to jackpotsWonLabels.joinToString(", "))
                }
            }
            animateWinCountUp(accumWin, finalState.betCents, hitJackpot = hitAnyJp)
            showBonusSummaryReceipt(
                title = "CASH-COLLECT COMPLETE",
                subtitle = "$totalSpinsAwarded FREE SPINS • ${mantasCollected} MANTAS COLLECTED",
                heroPropResId = R.drawable.prop_coral_pearl_vault,
                accentColorHex = 0xFF2DD4BF,
                totalWinCents = accumWin,
                breakdownLines = breakdown,
            )
        }
    }

    // endregion

    // region --- Dragon Fire Triple-Pot Hold & Spin (5x6 Expanding Rows + Jade Power Orbs + Manual Respin) ---

    private fun launchDragonHoldAndSpin(
        initialLocked: Map<Int, SlotCell>,
        activePots: Set<DragonPotType>,
        baseLineWinCents: Long,
    ) {
        viewModelScope.launch {
            val potNames = activePots.joinToString(" + ") { it.shortTitle }
            showBonusIntroSplash(
                title = if (activePots.size == 3) "TRIPLE-CAULDRON ERUPTION!" else "MAGMA CAVERN HOLD & SPIN",
                subtitle = "ACTIVE CAULDRONS: $potNames!",
                heroPropResId = R.drawable.prop_magma_serpent,
                accentColorHex = 0xFFFF6B1A,
                goalBadge = "HOLD & SPIN VAULT",
                rules = listOf(
                    "Start with 3 Respins. Every new Magma Orb locks in place and resets Respins to 3.",
                    "Reach 8, 12, and 16 Orbs to shatter Padlocks and expand up to 6 vault rows.",
                    "Power Orbs double prizes (2×), add cash to every orb (+PAY), or absorb the full board!",
                ),
                awaitUserStart = true,
            )
            val unlocked = computeDragonUnlockedRows(activePots, initialLocked.size)
            _uiState.update { cur ->
                val resetPots = cur.dragonPotLevels.toMutableMap()
                activePots.forEach { resetPots[it] = 1 }
                cur.copy(
                    ledMode = CabinetLedMode.BONUS,
                    dragonPotLevels = resetPots,
                    dragonPulsingPots = emptySet(),
                    statusBanner = "MAGMA CAVERN VAULT • TAP RESPIN OR AUTO!",
                    holdAndSpin = HoldAndSpinState(
                        lockedOrbs = initialLocked,
                        respinsLeft = 3,
                        maxRespins = 3,
                        activePots = activePots,
                        unlockedRows = unlocked,
                        manualWaitForRespin = true,
                        autoRespinEnabled = false,
                        baseLineCarryCents = baseLineWinCents,
                        stoppedColumnsCount = 5,
                    ),
                )
            }
        }
    }

    private fun computeDragonUnlockedRows(activePots: Set<DragonPotType>, lockedCount: Int): Int {
        if (DragonPotType.CRIMSON_EXPAND !in activePots) return 3
        return when {
            lockedCount >= 16 -> 6
            lockedCount >= 12 -> 5
            lockedCount >= 8 -> 4
            else -> 3
        }
    }

    fun onDragonManualRespin() {
        val hs = _uiState.value.holdAndSpin ?: return
        if (!hs.manualWaitForRespin || hs.isRespinning || hs.finished || holdRespinJob?.isActive == true) return
        holdRespinJob = viewModelScope.launch {
            executeSingleDragonRespinStep()
        }
    }

    fun onDragonToggleAutoRespin() {
        val hs = _uiState.value.holdAndSpin ?: return
        if (hs.finished) return
        audioEngine.playUiClick()
        val nextAuto = !hs.autoRespinEnabled
        _uiState.update { it.copy(holdAndSpin = it.holdAndSpin?.copy(autoRespinEnabled = nextAuto)) }
        if (nextAuto && hs.manualWaitForRespin && !hs.isRespinning && holdRespinJob?.isActive != true) {
            holdRespinJob = viewModelScope.launch {
                executeSingleDragonRespinStep()
            }
        }
    }

    private suspend fun executeSingleDragonRespinStep() {
        val state = _uiState.value
        val hs = state.holdAndSpin ?: return
        if (hs.finished || hs.respinsLeft <= 0) return

        val wallet = repository.walletFlow.first()
        val locked = hs.lockedOrbs.toMutableMap()
        val wasLastLife = hs.respinsLeft == 1
        var respins = hs.respinsLeft - 1
        var maxRespins = hs.maxRespins
        var unlockedRows = hs.unlockedRows
        val totalSpots = unlockedRows * 5
        val isGrandChase = locked.size == totalSpots - 1

        // Pre-roll this respin so icons roll crisply and lock in column-by-column left-to-right!
        val newOrbs = mathEngine.rollHoldAndSpinRespin(
            lockedOrbs = locked,
            betCents = state.betCents,
            denom = state.denom,
            majorPoolCents = wallet.majorPoolCents,
            activePots = hs.activePots,
            unlockedRows = unlockedRows,
        )

        _uiState.update {
            it.copy(
                holdAndSpin = it.holdAndSpin?.copy(
                    respinsLeft = respins,
                    isRespinning = true,
                    stoppedColumnsCount = 0,
                    anticipatingLastLife = wasLastLife,
                    recentBoostDeltas = emptyMap(),
                    manualWaitForRespin = false,
                    isLastSpotGrandChase = isGrandChase,
                    collectorFlashIndex = null,
                    activePowerFxType = DragonPowerOrbType.NONE,
                    activePowerFxSourceIndex = null,
                    activePowerFxTargetIndices = emptySet(),
                    rowUnlockFlashBanner = if (wasLastLife) "🔥 LAST RESPIN — LAND ANY ORB TO SAVE THE VAULT!" else null,
                ),
                statusBanner = when {
                    isGrandChase -> "GRAND CHASE — ONE SPOT LEFT FOR GRAND!"
                    wasLastLife -> "FINAL RESPIN! ANY ORB RESETS TO $maxRespins!"
                    else -> "HOLD & SPIN • $respins RESPINS REMAINING"
                },
            )
        }

        if (isGrandChase) {
            slowRollSpeedUpRequested = false
            for (beat in 0 until 5) {
                if (slowRollSpeedUpRequested) break
                audioEngine.playAnticipationPulse(beat + 3)
                _uiState.update { it.copy(hapticTriggerTick = it.hapticTriggerTick + 1) }
                speedUpDelay(280L)
            }
        } else {
            audioEngine.playSpinStart()
        }

        // Stop columns 0 -> 4 sequentially so players visibly watch crisp rolling icons lock into place!
        val landedPowerOrbs = mutableListOf<Pair<Int, SlotCell>>()
        for (col in 0 until 5) {
            val isLastLifeDramaCol = wasLastLife && col >= 3 && !isGrandChase
            if (isLastLifeDramaCol) {
                audioEngine.playAnticipationPulse(col + 2)
                speedUpDelay(bonusReelStepMs(330L))
            } else {
                speedUpDelay(bonusReelStepMs(if (col == 0) 240L else 175L))
            }

            val colLanded = newOrbs.filter { (idx, _) -> idx % 5 == col }
            colLanded.forEach { (idx, orb) ->
                locked[idx] = orb
                if (orb.powerOrbType != DragonPowerOrbType.NONE) {
                    landedPowerOrbs.add(idx to orb)
                }
            }
            if (colLanded.isNotEmpty()) {
                audioEngine.playOrbLock(isCollector = colLanded.any { it.value.powerOrbType != DragonPowerOrbType.NONE })
            } else {
                audioEngine.playReelStop(col)
            }
            _uiState.update { cur ->
                cur.copy(
                    holdAndSpin = cur.holdAndSpin?.copy(
                        lockedOrbs = locked.toMap(),
                        stoppedColumnsCount = col + 1,
                    ),
                    displayedWinCents = locked.values.sumOf { o -> o.orbCents } + hs.baseLineCarryCents,
                    hapticTriggerTick = if (colLanded.isNotEmpty()) cur.hapticTriggerTick + 1 else cur.hapticTriggerTick,
                )
            }
        }

        if (newOrbs.isNotEmpty()) {
            // Clutch save celebration if an orb rescued the final respin!
            if (wasLastLife) {
                audioEngine.playScatterLand(4)
                _uiState.update { cur ->
                    cur.copy(
                        holdAndSpin = cur.holdAndSpin?.copy(
                            respinsLeft = maxRespins,
                            isRespinning = false,
                            anticipatingLastLife = false,
                            rowUnlockFlashBanner = "✦ SAVED! RESPINS RESET TO $maxRespins!",
                        ),
                        hapticTriggerTick = cur.hapticTriggerTick + 1,
                    )
                }
                speedUpDelay(620L)
            }

            // Trigger any landed Power Orb animations with floating +$ / ×2 boost deltas!
            for ((idx, orb) in landedPowerOrbs) {
                when (orb.powerOrbType) {
                    DragonPowerOrbType.DOUBLE_BOOSTER -> {
                        val candidates = locked.entries
                            .filter { it.key != idx && it.value.orbJackpot == null }
                            .shuffled()
                            .take(2)
                        val targetIds = candidates.map { it.key }.toSet()
                        val deltas = mutableMapOf<Int, String>()
                        candidates.forEach { (k, cell) ->
                            locked[k] = cell.copy(orbCents = cell.orbCents * 2L)
                            deltas[k] = "×2!"
                        }
                        audioEngine.playBigWinFanfare(isGrand = false)
                        _uiState.update {
                            it.copy(
                                holdAndSpin = it.holdAndSpin?.copy(
                                    lockedOrbs = locked.toMap(),
                                    respinsLeft = maxRespins,
                                    isRespinning = false,
                                    anticipatingLastLife = false,
                                    activePowerFxType = DragonPowerOrbType.DOUBLE_BOOSTER,
                                    activePowerFxSourceIndex = idx,
                                    activePowerFxTargetIndices = targetIds,
                                    recentBoostDeltas = deltas,
                                    rowUnlockFlashBanner = "⚡ 2× BOOSTER DOUBLED ${targetIds.size} ORBS!",
                                ),
                                displayedWinCents = locked.values.sumOf { o -> o.orbCents } + hs.baseLineCarryCents,
                                hapticTriggerTick = it.hapticTriggerTick + 1,
                            )
                        }
                        speedUpDelay(1_050L)
                    }
                    DragonPowerOrbType.PAYER -> {
                        val boost = orb.orbCents
                        val targetIds = locked.keys.filter { it != idx }.toSet()
                        val deltaLabel = "+${CurrencyFormatter.formatCompactDollars(boost)}"
                        val deltas = targetIds.associateWith { deltaLabel }
                        targetIds.forEach { k ->
                            val existing = locked[k] ?: return@forEach
                            locked[k] = existing.copy(orbCents = existing.orbCents + boost)
                        }
                        audioEngine.playBigWinFanfare(isGrand = false)
                        _uiState.update {
                            it.copy(
                                holdAndSpin = it.holdAndSpin?.copy(
                                    lockedOrbs = locked.toMap(),
                                    respinsLeft = maxRespins,
                                    isRespinning = false,
                                    anticipatingLastLife = false,
                                    activePowerFxType = DragonPowerOrbType.PAYER,
                                    activePowerFxSourceIndex = idx,
                                    activePowerFxTargetIndices = targetIds,
                                    recentBoostDeltas = deltas,
                                    rowUnlockFlashBanner = "💎 PAYER ADDED $deltaLabel TO ALL ORBS!",
                                ),
                                displayedWinCents = locked.values.sumOf { o -> o.orbCents } + hs.baseLineCarryCents,
                                hapticTriggerTick = it.hapticTriggerTick + 1,
                            )
                        }
                        speedUpDelay(1_050L)
                    }
                    DragonPowerOrbType.EXTRA_SPIN_HEART -> {
                        maxRespins = 4
                        audioEngine.playScatterLand(4)
                        _uiState.update {
                            it.copy(
                                holdAndSpin = it.holdAndSpin?.copy(
                                    lockedOrbs = locked.toMap(),
                                    maxRespins = 4,
                                    respinsLeft = 4,
                                    isRespinning = false,
                                    anticipatingLastLife = false,
                                    activePowerFxType = DragonPowerOrbType.EXTRA_SPIN_HEART,
                                    activePowerFxSourceIndex = idx,
                                    recentBoostDeltas = mapOf(idx to "+1 LIFE"),
                                    rowUnlockFlashBanner = "♥ MAGMA HEART! MAX RESPINS UPGRADED TO 4!",
                                ),
                                hapticTriggerTick = it.hapticTriggerTick + 1,
                            )
                        }
                        speedUpDelay(950L)
                    }
                    DragonPowerOrbType.COLLECTOR -> {
                        val absorbed = locked.entries.filter { it.key != idx }.sumOf { it.value.orbCents }
                        locked[idx] = orb.copy(orbCents = maxOf(orb.orbCents, absorbed))
                        audioEngine.playBigWinFanfare(isGrand = false)
                        _uiState.update {
                            it.copy(
                                holdAndSpin = it.holdAndSpin?.copy(
                                    lockedOrbs = locked.toMap(),
                                    respinsLeft = maxRespins,
                                    isRespinning = false,
                                    anticipatingLastLife = false,
                                    collectorFlashIndex = idx,
                                    activePowerFxType = DragonPowerOrbType.COLLECTOR,
                                    activePowerFxSourceIndex = idx,
                                    recentBoostDeltas = mapOf(idx to "+${CurrencyFormatter.formatCompactDollars(locked[idx]!!.orbCents)}"),
                                    rowUnlockFlashBanner = "★ COLLECTOR ABSORBED ${CurrencyFormatter.formatCompactDollars(locked[idx]!!.orbCents)}!",
                                ),
                                displayedWinCents = locked.values.sumOf { o -> o.orbCents } + hs.baseLineCarryCents,
                                hapticTriggerTick = it.hapticTriggerTick + 1,
                            )
                        }
                        speedUpDelay(1_050L)
                    }
                    DragonPowerOrbType.NONE -> Unit
                }
            }
            respins = maxRespins
        }

        // Check Crimson Expanding Row Unlocks (8 -> Row 4, 12 -> Row 5, 16 -> Row 6) with Padlock Chain Shatter FX!
        val nextUnlocked = computeDragonUnlockedRows(hs.activePots, locked.size)
        var unlockBanner: String? = null
        if (nextUnlocked > unlockedRows) {
            for (rowToUnlock in unlockedRows until nextUnlocked) {
                audioEngine.playPadlockShatter()
                _uiState.update { cur ->
                    cur.copy(
                        holdAndSpin = cur.holdAndSpin?.copy(
                            lockedOrbs = locked.toMap(),
                            respinsLeft = respins,
                            maxRespins = maxRespins,
                            unlockedRows = rowToUnlock,
                            unlockingRowIndex = rowToUnlock,
                            isRespinning = false,
                            anticipatingLastLife = false,
                            recentBoostDeltas = emptyMap(),
                            rowUnlockFlashBanner = "⛓ SHATTERING ROW ${rowToUnlock + 1} PADLOCK!",
                        ),
                        hapticTriggerTick = cur.hapticTriggerTick + 1,
                    )
                }
                speedUpDelay(720L)
            }
            unlockedRows = nextUnlocked
            unlockBanner = "🔓 ROW $unlockedRows UNLOCKED! (${unlockedRows * 5} VAULT SPOTS!)"
            audioEngine.playBigWinFanfare(isGrand = false)
        }

        val currentSpots = unlockedRows * 5
        val boardFull = locked.size >= currentSpots
        val done = boardFull || respins <= 0

        _uiState.update { cur ->
            val currentAuto = cur.holdAndSpin?.autoRespinEnabled ?: false
            cur.copy(
                holdAndSpin = cur.holdAndSpin?.copy(
                    lockedOrbs = locked.toMap(),
                    respinsLeft = respins,
                    maxRespins = maxRespins,
                    unlockedRows = unlockedRows,
                    unlockingRowIndex = null,
                    isRespinning = false,
                    stoppedColumnsCount = 5,
                    anticipatingLastLife = false,
                    recentBoostDeltas = emptyMap(),
                    manualWaitForRespin = !done && !currentAuto,
                    isLastSpotGrandChase = !done && locked.size == currentSpots - 1,
                    collectorFlashIndex = null,
                    activePowerFxSourceIndex = null,
                    activePowerFxTargetIndices = emptySet(),
                    rowUnlockFlashBanner = unlockBanner,
                ),
                displayedWinCents = locked.values.sumOf { o -> o.orbCents } + hs.baseLineCarryCents,
            )
        }

        if (unlockBanner != null) {
            speedUpDelay(580L)
        }

        if (done) {
            finalizeDragonHoldAndSpin(locked, hs.activePots, hs.baseLineCarryCents, boardFull, wallet)
        } else if (_uiState.value.holdAndSpin?.autoRespinEnabled == true) {
            speedUpDelay(if (newOrbs.isNotEmpty()) 580L else 380L)
            if (_uiState.value.holdAndSpin?.autoRespinEnabled == true && _uiState.value.holdAndSpin?.finished == false) {
                executeSingleDragonRespinStep()
            } else {
                _uiState.update { it.copy(holdAndSpin = it.holdAndSpin?.copy(manualWaitForRespin = true)) }
            }
        }
    }

    private suspend fun finalizeDragonHoldAndSpin(
        locked: Map<Int, SlotCell>,
        activePots: Set<DragonPotType>,
        baseLineWinCents: Long,
        grandWon: Boolean,
        wallet: WalletSnapshot,
    ) {
        val state = _uiState.value
        val grandAward = if (grandWon) wallet.grandPoolCents else 0L
        val hitMajor = locked.values.any { it.orbJackpot == JackpotTier.MAJOR }
        val hitAnyJp = grandWon || locked.values.any { it.orbJackpot != null }
        val orbsSum = locked.values.sumOf { it.orbCents }
        val totalBonusCents = orbsSum + grandAward + baseLineWinCents

        _uiState.update {
            it.copy(
                holdAndSpin = it.holdAndSpin?.copy(
                    grandWon = grandWon,
                    finished = true,
                    manualWaitForRespin = false,
                ),
                statusBanner = if (grandWon) "FULL VAULT! GRAND JACKPOT WON!" else "HOLD & SPIN COMPLETE!",
            )
        }
        speedUpDelay(850L)

        // If Gold Jackpot Pick Pot was active, chain straight into the 12-Coin Match-3 Jackpot Pick!
        if (DragonPotType.GOLD_JACKPOT_PICK in activePots) {
            _uiState.update { it.copy(holdAndSpin = null) }
            launchMatchThreeJackpotPick(
                carryBonusCents = totalBonusCents,
                sourceLabel = "TRIPLE-POT + JACKPOT PICK",
            )
            return
        }

        repository.recordSpinOutcome(
            machineId = state.machine.id,
            machineTitle = state.machine.title,
            betCents = state.betCents,
            winCents = totalBonusCents,
            bonusTriggered = true,
            bonusLabel = if (grandWon) "GRAND HOLD & SPIN" else "TRIPLE-POT HOLD & SPIN",
            resetMajorPool = hitMajor,
            resetGrandPool = grandWon,
        )
        _uiState.update {
            it.copy(
                holdAndSpin = null,
                lastWinCents = totalBonusCents,
                ledMode = CabinetLedMode.WIN,
                statusBanner = "HOLD & SPIN PAID ${CurrencyFormatter.formatDollars(totalBonusCents)}!",
            )
        }
        val breakdown = buildList {
            add("Locked Magma Orbs (${locked.size})" to CurrencyFormatter.formatDollars(orbsSum))
            if (grandAward > 0L) add("Full Vault GRAND Jackpot" to CurrencyFormatter.formatDollars(grandAward))
            if (baseLineWinCents > 0L) add("Trigger Spin Win" to CurrencyFormatter.formatDollars(baseLineWinCents))
        }
        animateWinCountUp(totalBonusCents, state.betCents, hitJackpot = hitAnyJp)
        showBonusSummaryReceipt(
            title = "MAGMA VAULT COMPLETE",
            subtitle = if (grandWon) "FULL VAULT GRAND ERUPTION" else "${locked.size} LOCKED ORBS COLLECTED",
            heroPropResId = R.drawable.prop_magma_serpent,
            accentColorHex = 0xFFFF6B1A,
            totalWinCents = totalBonusCents,
            breakdownLines = breakdown,
        )
    }

    // endregion

    // region --- Imperial Envelope Pick -> 2-Tier Multi-Pointer Wheel -> Free Spins Volatility Picker ---

    private fun launchImperialEnvelopePick(baseLineWinCents: Long) {
        viewModelScope.launch {
            showBonusIntroSplash(
                title = "VELVET MASK PICK",
                subtitle = "ARM THE CLOCKTOWER WHEEL BEFORE IT SPINS!",
                heroPropResId = R.drawable.prop_masq_mask,
                accentColorHex = 0xFFF4D078,
                goalBadge = "MASQUERADE BONUS",
                rules = listOf(
                    "Step 1: Pick 3 Velvet Masks to unlock up to 3 Wheel Pointers and 2×–10× Multipliers.",
                    "Step 2: Flick the Venetian Clocktower Wheel — every armed Pointer pays at once!",
                    "Step 3: Hit Palazzo ↑ for the Inner Wheel, or unlock Sticky/Expanding Wild Gala Spins.",
                ),
                awaitUserStart = true,
            )
            val envelopes = mathEngine.generateImperialEnvelopes()
            _uiState.update {
                it.copy(
                    ledMode = CabinetLedMode.BONUS,
                    imperialBonusAccumulatedCents = baseLineWinCents,
                    envelopePick = EnvelopePickState(
                        envelopes = envelopes,
                        picksRemaining = 3,
                        activePointers = 1,
                        wheelMultiplier = 1,
                        upgradeBoostCount = 0,
                        baseCarryCents = baseLineWinCents,
                    ),
                    statusBanner = "PICK 3 VELVET MASKS TO SUPERCHARGE THE CLOCKTOWER WHEEL!",
                )
            }
        }
    }

    fun onPickImperialEnvelope(index: Int) {
        val pickState = _uiState.value.envelopePick ?: return
        if (pickState.picksRemaining <= 0) return
        val slot = pickState.envelopes.getOrNull(index) ?: return
        if (slot.isOpened) return

        audioEngine.playScatterLand(4 - pickState.picksRemaining)
        val updatedList = pickState.envelopes.map {
            if (it.index == index) it.copy(isOpened = true) else it
        }
        var pointers = pickState.activePointers
        var mult = pickState.wheelMultiplier
        var upgrades = pickState.upgradeBoostCount
        when (slot.reward) {
            EnvelopeRewardType.EXTRA_POINTER -> pointers = (pointers + 1).coerceAtMost(3)
            EnvelopeRewardType.WHEEL_MULT_2X -> mult = if (mult == 1) 2 else (mult + 1).coerceAtMost(5)
            EnvelopeRewardType.WHEEL_MULT_3X -> mult = if (mult == 1) 3 else (mult + 2).coerceAtMost(5)
            EnvelopeRewardType.WHEEL_MULT_5X -> mult = 5
            EnvelopeRewardType.UPGRADE_BOOST -> upgrades++
        }
        val nextPicks = pickState.picksRemaining - 1

        _uiState.update {
            it.copy(
                envelopePick = pickState.copy(
                    envelopes = updatedList,
                    picksRemaining = nextPicks,
                    activePointers = pointers,
                    wheelMultiplier = mult,
                    upgradeBoostCount = upgrades,
                ),
                hapticTriggerTick = it.hapticTriggerTick + 1,
            )
        }

        if (nextPicks == 0) {
            viewModelScope.launch {
                speedUpDelay(750L)
                val slices = mathEngine.getImperialWheelSlices(upgradeBoostCount = upgrades)
                val targetIdx = mathEngine.pickWeightedSliceIndex(slices)
                _uiState.update {
                    it.copy(
                        envelopePick = null,
                        statusBanner = "SPINNING WITH $pointers POINTER${if (pointers > 1) "S" else ""} & ${mult}× MULT!",
                        activeWheelBonus = WheelBonusState(
                            title = "VENETIAN CLOCKTOWER WHEEL",
                            subtitle = "All $pointers active pointer${if (pointers > 1) "s pay" else " pays"}! Hit PALAZZO ↑ for the Inner Clock Wheel!",
                            slices = slices,
                            targetSliceIndex = targetIdx,
                            isWolfWheel = false,
                            isSuperOrInnerTier = false,
                            activePointerCount = pointers,
                            wheelMultiplier = mult,
                        ),
                    )
                }
            }
        }
    }

    fun onCabinetWheelMultiFinished(landedSlices: List<WheelSliceSpec>) {
        val wheel = _uiState.value.activeWheelBonus ?: return
        _uiState.update { it.copy(activeWheelBonus = null) }
        if (landedSlices.isEmpty()) return

        viewModelScope.launch {
            val state = _uiState.value
            val wallet = repository.walletFlow.first()
            handleImperialMultiPointerOutcome(wheel, landedSlices, state, wallet)
        }
    }

    fun onCabinetWheelFinished(slice: WheelSliceSpec) {
        onCabinetWheelMultiFinished(listOf(slice))
    }

    private suspend fun handleImperialMultiPointerOutcome(
        wheel: WheelBonusState,
        slices: List<WheelSliceSpec>,
        state: SlotCabinetUiState,
        wallet: WalletSnapshot,
    ) {
        var accumulated = state.imperialBonusAccumulatedCents
        var hitUpgradeToInner = false
        var hitFreeSpinsPicker = false
        var hitJackpot = false
        var resetMajor = false
        var resetGrand = false

        val wheelMult = wheel.wheelMultiplier.coerceAtLeast(1)
        slices.forEach { s ->
            when (s.id) {
                "INNER_UPGRADE" -> if (!wheel.isSuperOrInnerTier) hitUpgradeToInner = true
                "SPINS_PICK", "SPINS_8", "SPINS_12" -> hitFreeSpinsPicker = true
                "CASH_3X" -> accumulated += state.betCents * 3L * wheelMult
                "CASH_5X" -> accumulated += state.betCents * 5L * wheelMult
                "CASH_8X" -> accumulated += state.betCents * 8L * wheelMult
                "CASH_10X" -> accumulated += state.betCents * 10L * wheelMult
                "CASH_12X" -> accumulated += state.betCents * 12L * wheelMult
                "CASH_15X" -> accumulated += state.betCents * 15L * wheelMult
                "CASH_20X" -> accumulated += state.betCents * 20L * wheelMult
                "CASH_25X" -> accumulated += state.betCents * 25L * wheelMult
                "CASH_35X" -> accumulated += state.betCents * 35L * wheelMult
                "CASH_50X" -> accumulated += state.betCents * 50L * wheelMult
                "CASH_60X" -> accumulated += state.betCents * 60L * wheelMult
                "CASH_120X" -> accumulated += state.betCents * 120L * wheelMult
                "MINI" -> {
                    accumulated += state.denom.miniCents
                    hitJackpot = true
                }
                "MINOR" -> {
                    accumulated += state.denom.minorCents
                    hitJackpot = true
                }
                "MAJOR" -> {
                    accumulated += wallet.majorPoolCents
                    hitJackpot = true
                    resetMajor = true
                }
                "GRAND" -> {
                    accumulated += wallet.grandPoolCents
                    hitJackpot = true
                    resetGrand = true
                }
                else -> accumulated += state.betCents * 5L * wheelMult
            }
        }

        _uiState.update { it.copy(imperialBonusAccumulatedCents = accumulated, displayedWinCents = accumulated) }

        if (hitUpgradeToInner) {
            val innerMult = wheelMult.coerceAtMost(3)
            showBonusIntroSplash(
                title = "INNER PALAZZO CLOCK WHEEL!",
                subtitle = "SOVEREIGN INNER TIER • 12×–35× CASH, GALA SPINS, MAJOR & GRAND!",
                heroPropResId = R.drawable.sym_masq_wheel,
                accentColorHex = 0xFFC084FC,
            )
            val innerSlices = mathEngine.getImperialInnerWheelSlices(
                betCents = state.betCents,
                majorPoolCents = wallet.majorPoolCents,
                grandPoolCents = wallet.grandPoolCents,
            )
            val targetIdx = mathEngine.pickWeightedSliceIndex(innerSlices)
            _uiState.update {
                it.copy(
                    activeWheelBonus = WheelBonusState(
                        title = "INNER PALAZZO CLOCK WHEEL",
                        subtitle = "Sovereign Crown Pointer active at ${innerMult}× Multiplier!",
                        slices = innerSlices,
                        targetSliceIndex = targetIdx,
                        isWolfWheel = false,
                        isSuperOrInnerTier = true,
                        activePointerCount = 1,
                        wheelMultiplier = innerMult,
                    ),
                )
            }
            return
        }

        if (hitFreeSpinsPicker) {
            openImperialVolatilityPicker(carryCents = accumulated)
            return
        }

        val label = if (wheel.isSuperOrInnerTier) "INNER PALAZZO WHEEL" else "VENETIAN CLOCK WHEEL"
        creditDirectWheelPrize(
            state = state,
            prizeCents = accumulated,
            label = label,
            hitJackpot = hitJackpot,
            resetMajor = resetMajor,
            resetGrand = resetGrand,
        )
    }

    private fun openImperialVolatilityPicker(carryCents: Long) {
        _uiState.update {
            it.copy(
                ledMode = CabinetLedMode.BONUS,
                volatilityPicker = VolatilityPickerState(
                    title = "CHOOSE MASQUERADE SPINS",
                    subtitle = "Select your risk profile before the gala ignites!",
                    options = mathEngine.getImperialVolatilityOptions(),
                    isZeus = false,
                    carryCents = carryCents,
                ),
            )
        }
    }

    private fun openZeusVolatilityPicker(carryCents: Long) {
        viewModelScope.launch {
            showBonusIntroSplash(
                title = "MOONLIT FREE SPINS!",
                subtitle = "ARCANE ORBS PERMANENTLY CHARGE YOUR ELIXIR MULTIPLIER!",
                heroPropResId = R.drawable.prop_alchemy_chalice,
                accentColorHex = 0xFFC084FC,
                goalBadge = "ALCHEMY BONUS",
                rules = listOf(
                    "Any 8+ matching icons anywhere on the 6×5 board shatter and tumble for chains.",
                    "Arcane Elixir Orbs (2×–50×) fly up and permanently charge the Golden Chalice.",
                    "Every winning spin multiplies by the FULL Chalice total — it never resets!",
                ),
                awaitUserStart = true,
            )
            _uiState.update {
                it.copy(
                    ledMode = CabinetLedMode.BONUS,
                    volatilityPicker = VolatilityPickerState(
                        title = "CHOOSE ALCHEMY VOLATILITY",
                        subtitle = "Pick more spins or start with a charged Elixir Multiplier!",
                        options = mathEngine.getZeusVolatilityOptions(),
                        isZeus = true,
                        carryCents = carryCents,
                    ),
                )
            }
        }
    }

    fun onSelectVolatilityOption(option: FreeSpinsVolatilityOption) {
        val picker = _uiState.value.volatilityPicker ?: return
        audioEngine.playBigWinFanfare(isGrand = false)
        _uiState.update { it.copy(volatilityPicker = null) }
        viewModelScope.launch {
            if (picker.isZeus) {
                runZeusOlympusFreeSpins(option, carryCents = picker.carryCents)
            } else {
                runImperialStickyWildFreeSpins(option, carryCents = picker.carryCents)
            }
        }
    }

    private suspend fun runImperialStickyWildFreeSpins(
        option: FreeSpinsVolatilityOption,
        carryCents: Long,
    ) {
        val state = _uiState.value
        val stickyWilds = mutableMapOf<Int, Int>()
        var accumCents = carryCents
        var spinsLeft = option.spinsCount

        _uiState.update {
            it.copy(
                ledMode = CabinetLedMode.BONUS,
                imperialFreeSpinsLeft = spinsLeft,
                imperialStickyWilds = emptyMap(),
                statusBanner = "${option.title} • ${option.spinsCount} FREE SPINS!",
            )
        }
        speedUpDelay(650L)

        while (spinsLeft > 0) {
            spinsLeft--
            audioEngine.playSpinStart()
            val eval = mathEngine.evaluateBaseSpin(
                machine = SlotMachineType.IMPERIAL_WHEEL,
                betCents = state.betCents,
                denom = state.denom,
                stickyWildIndices = if (option.expandingWilds) emptyMap() else stickyWilds.toMap(),
                imperialExpandingWilds = option.expandingWilds,
                imperialHighWildBoost = option.highWildBoost,
            )
            val newlyLockedWilds = mutableMapOf<Int, Int>()
            if (!option.expandingWilds) {
                eval.finalGrid.forEachIndexed { idx, cell ->
                    if (cell.symbol == SlotSymbol.MULTI_WILD && idx !in stickyWilds && (stickyWilds.size + newlyLockedWilds.size) < 4) {
                        newlyLockedWilds[idx] = cell.multiplierValue
                    }
                }
            }
            _uiState.update {
                it.copy(
                    isSpinning = true,
                    stoppedReelsCount = 0,
                    lineHits = emptyList(),
                    highlightedHitIndex = -1,
                    showAllLineWinsFlash = false,
                    imperialFreeSpinsLeft = spinsLeft,
                    imperialStickyWilds = stickyWilds.toMap(),
                    activeImperialExpandingCols = emptySet(),
                    grid = eval.finalGrid,
                    statusBanner = "${option.title} • $spinsLeft LEFT • TAP REELS TO SPEED UP",
                )
            }
            for (c in 0 until 5) {
                speedUpDelay(bonusReelStepMs(if (c == 0) 310L else 255L))
                _uiState.update { it.copy(stoppedReelsCount = c + 1) }
                audioEngine.playReelStop(c)
            }

            // On-Reel Expanding Full-Reel Wild Beam Rise (Noir Velvet VIP Free Spins)!
            if (eval.imperialExpandingCols.isNotEmpty()) {
                audioEngine.playWildExpand()
                _uiState.update {
                    it.copy(
                        isSpinning = false,
                        activeImperialExpandingCols = eval.imperialExpandingCols,
                        cabinetShakeTick = it.cabinetShakeTick + 1,
                        cabinetShakeIntensity = 6f,
                        hapticTriggerTick = it.hapticTriggerTick + 1,
                        statusBanner = "✨ EXPANDING FULL-REEL WILD COLUMN${if (eval.imperialExpandingCols.size > 1) "S" else ""}!",
                    )
                }
                speedUpDelay(720L)
                _uiState.update { it.copy(activeImperialExpandingCols = emptySet()) }
            }

            // Snap Golden Corner Clamps shut around newly landed Sticky Multi-Wilds!
            if (newlyLockedWilds.isNotEmpty()) {
                stickyWilds.putAll(newlyLockedWilds)
                audioEngine.playStickyClamp()
                _uiState.update {
                    it.copy(
                        isSpinning = false,
                        imperialStickyWilds = stickyWilds.toMap(),
                        hapticTriggerTick = it.hapticTriggerTick + 1,
                        statusBanner = "🔒 ${newlyLockedWilds.size} STICKY MULTI-WILD LOCKED! (${stickyWilds.size} ACTIVE)",
                    )
                }
                speedUpDelay(520L)
            }

            accumCents += eval.totalWinCents
            if (eval.totalWinCents > 0L) {
                audioEngine.playRegularWin(eval.totalWinCents.toDouble() / state.betCents.coerceAtLeast(1L))
            }
            val hasHighlight = eval.totalWinCents > 0L || newlyLockedWilds.isNotEmpty() || eval.imperialExpandingCols.isNotEmpty()
            val hasMultiLines = eval.lineHits.size > 1
            _uiState.update {
                it.copy(
                    isSpinning = false,
                    lineHits = eval.lineHits,
                    highlightedHitIndex = if (eval.lineHits.isNotEmpty()) 0 else -1,
                    showAllLineWinsFlash = hasMultiLines,
                    displayedWinCents = accumCents,
                    imperialBonusAccumulatedCents = accumCents,
                    statusBanner = if (eval.totalWinCents > 0L) {
                        if (hasMultiLines) {
                            "${eval.lineHits.size} WINNING LINES • +${CurrencyFormatter.formatDollars(eval.totalWinCents)}"
                        } else {
                            "GALA WIN +${CurrencyFormatter.formatDollars(eval.totalWinCents)}!"
                        }
                    } else {
                        "${option.title} • $spinsLeft SPINS LEFT"
                    },
                )
            }
            if (hasMultiLines) {
                speedUpDelay(520L)
                for (hitIdx in eval.lineHits.indices.take(3)) {
                    val h = eval.lineHits[hitIdx]
                    _uiState.update {
                        it.copy(
                            showAllLineWinsFlash = false,
                            highlightedHitIndex = hitIdx,
                            statusBanner = "${h.label} • ${CurrencyFormatter.formatDollars(h.payoutCents)} (${hitIdx + 1}/${eval.lineHits.size})",
                        )
                    }
                    speedUpDelay(520L)
                }
            } else {
                speedUpDelay(if (hasHighlight) 940L else 450L)
            }
        }

        repository.recordSpinOutcome(
            machineId = state.machine.id,
            machineTitle = state.machine.title,
            betCents = state.betCents,
            winCents = accumCents,
            bonusTriggered = true,
            bonusLabel = option.title,
        )
        _uiState.update {
            it.copy(
                imperialFreeSpinsLeft = 0,
                imperialStickyWilds = emptyMap(),
                lastWinCents = accumCents,
                ledMode = CabinetLedMode.WIN,
                statusBanner = "${option.title} WON ${CurrencyFormatter.formatDollars(accumCents)}!",
            )
        }
        val spinsOnlyCents = (accumCents - carryCents).coerceAtLeast(0L)
        val breakdown = buildList {
            if (carryCents > 0L) add("Clocktower Wheel Carry" to CurrencyFormatter.formatDollars(carryCents))
            add("${option.title} (${option.spinsCount} Spins)" to CurrencyFormatter.formatDollars(spinsOnlyCents))
            if (stickyWilds.isNotEmpty()) add("Sticky Multi-Wilds Locked" to "${stickyWilds.size} WILDS")
        }
        animateWinCountUp(accumCents, state.betCents, hitJackpot = false)
        showBonusSummaryReceipt(
            title = "GALA SPINS COMPLETE",
            subtitle = option.title,
            heroPropResId = R.drawable.prop_masq_mask,
            accentColorHex = 0xFFF4D078,
            totalWinCents = accumCents,
            breakdownLines = breakdown,
        )
    }

    // endregion

    // region --- Zeus Olympus Free Spins with Persistent Accumulating Global Multiplier ---

    private suspend fun runZeusOlympusFreeSpins(
        option: FreeSpinsVolatilityOption,
        carryCents: Long,
    ) {
        val state = _uiState.value
        var spinsLeft = option.spinsCount
        var totalSpinsPlayed = 0
        var persistentMult = option.startingMultiplier.coerceAtLeast(1)
        var accumCents = carryCents

        _uiState.update {
            it.copy(
                ledMode = CabinetLedMode.BONUS,
                zeusFreeSpinsLeft = spinsLeft,
                zeusPersistentMultiplier = persistentMult,
                zeusBonusAccumulatedCents = accumCents,
                statusBanner = "${option.title} • START ${persistentMult}× CHALICE MULT!",
            )
        }
        speedUpDelay(700L)

        while (spinsLeft > 0) {
            spinsLeft--
            totalSpinsPlayed++
            audioEngine.playSpinStart()
            val eval = mathEngine.evaluateBaseSpin(
                machine = SlotMachineType.ZEUS_CASCADES,
                betCents = state.betCents,
                denom = state.denom,
                isZeusFreeSpin = true,
                zeusPersistentMultiplier = persistentMult,
            )

            _uiState.update {
                it.copy(
                    isSpinning = true,
                    stoppedReelsCount = 0,
                    zeusFreeSpinsLeft = spinsLeft,
                    zeusShatteringIndices = emptySet(),
                    zeusClusterCallout = null,
                    grid = eval.finalGrid,
                    statusBanner = "${option.title} • $spinsLeft LEFT • ${persistentMult}× CHALICE",
                )
            }
            for (c in 0 until 6) {
                speedUpDelay(bonusReelStepMs(if (c == 0) 275L else 220L))
                _uiState.update { it.copy(stoppedReelsCount = c + 1) }
                audioEngine.playReelStop(c)
            }
            _uiState.update { it.copy(isSpinning = false) }

            if (eval.zeusCascadeSteps.isNotEmpty()) {
                playZeusCascadeSequence(
                    eval = eval,
                    isFreeSpin = true,
                    startingPersistentMult = persistentMult,
                )
            }

            if (eval.zeusNewPersistentMultiplier > persistentMult) {
                persistentMult = eval.zeusNewPersistentMultiplier
            }
            if (eval.zeusRetriggerSpins > 0) {
                spinsLeft += eval.zeusRetriggerSpins
                audioEngine.playBigWinFanfare(isGrand = false)
            }
            accumCents += eval.totalWinCents
            val hasHighlight = eval.totalWinCents > 0L || eval.zeusRetriggerSpins > 0 || eval.zeusAddedOrbMultiplier > 0

            _uiState.update {
                it.copy(
                    zeusFreeSpinsLeft = spinsLeft,
                    zeusPersistentMultiplier = persistentMult,
                    zeusBonusAccumulatedCents = accumCents,
                    displayedWinCents = accumCents,
                    statusBanner = when {
                        eval.zeusRetriggerSpins > 0 -> "✦ +${eval.zeusRetriggerSpins} RETRIGGER SPINS! ($spinsLeft LEFT)"
                        eval.zeusAddedOrbMultiplier > 0 -> "✦ +${eval.zeusAddedOrbMultiplier}× ADDED! CHALICE MULT NOW ${persistentMult}×!"
                        eval.totalWinCents > 0L -> "MOONLIT WIN +${CurrencyFormatter.formatDollars(eval.totalWinCents)}!"
                        else -> "CHALICE MULTIPLIER LOCKED AT ${persistentMult}×"
                    },
                )
            }
            speedUpDelay(if (hasHighlight) 950L else 450L)
        }

        repository.recordSpinOutcome(
            machineId = state.machine.id,
            machineTitle = state.machine.title,
            betCents = state.betCents,
            winCents = accumCents,
            bonusTriggered = true,
            bonusLabel = "MOONLIT SPINS (${persistentMult}×)",
        )
        _uiState.update {
            it.copy(
                zeusFreeSpinsLeft = 0,
                zeusPersistentMultiplier = 1,
                zeusBonusAccumulatedCents = 0L,
                zeusClusterCallout = null,
                lastWinCents = accumCents,
                ledMode = CabinetLedMode.WIN,
                statusBanner = "MOONLIT FREE SPINS WON ${CurrencyFormatter.formatDollars(accumCents)}!",
            )
        }
        val spinsOnlyCents = (accumCents - carryCents).coerceAtLeast(0L)
        val breakdown = buildList {
            add("Spins Played" to "$totalSpinsPlayed SPINS")
            add("Final Chalice Multiplier" to "${persistentMult}×")
            if (carryCents > 0L) add("Trigger Spin Win" to CurrencyFormatter.formatDollars(carryCents))
            add("Free Spins Tumble Wins" to CurrencyFormatter.formatDollars(spinsOnlyCents))
        }
        animateWinCountUp(accumCents, state.betCents, hitJackpot = false)
        showBonusSummaryReceipt(
            title = "MOONLIT ALCHEMY COMPLETE",
            subtitle = "FINAL CHALICE MULTIPLIER: ${persistentMult}×",
            heroPropResId = R.drawable.prop_alchemy_chalice,
            accentColorHex = 0xFFC084FC,
            totalWinCents = accumCents,
            breakdownLines = breakdown,
        )
    }

    // endregion

    // region --- Match-3 Gold Coin Jackpot Pick Mini-Game ---

    private fun launchMatchThreeJackpotPick(
        carryBonusCents: Long,
        sourceLabel: String,
    ) {
        viewModelScope.launch {
            showBonusIntroSplash(
                title = "MOLTEN GOLD JACKPOT VAULT!",
                subtitle = "MATCH 3 MEDALLIONS TO WIN MINI, MINOR, MAJOR, OR GRAND!",
                heroPropResId = R.drawable.prop_masq_coin,
                accentColorHex = 0xFFF4D078,
                goalBadge = "GUARANTEED JACKPOT",
                rules = if (carryBonusCents == 0L) listOf(
                    "Tap gilded coins to flip them over and reveal a Jackpot Tier.",
                    "Wild Crowns count toward EVERY Jackpot Tier simultaneously!",
                    "First tier to reach 3 matching coins awards that full Progressive Jackpot.",
                ) else emptyList(),
                awaitUserStart = carryBonusCents == 0L,
            )
            val curState = _uiState.value
            val wallet = repository.walletFlow.first()
            val coins = mathEngine.generateJackpotPickBoard(
                betCents = curState.betCents,
                majorPoolCents = wallet.majorPoolCents,
                grandPoolCents = wallet.grandPoolCents,
            )
            _uiState.update {
                it.copy(
                    ledMode = CabinetLedMode.BONUS,
                    jackpotPick = JackpotPickState(
                        coins = coins,
                        tierCounts = emptyMap(),
                        tensionTiers = emptySet(),
                        wonTier = null,
                        carryBonusCents = carryBonusCents,
                        sourceLabel = sourceLabel,
                    ),
                    statusBanner = "TAP GOLD COINS • MATCH 3 FOR A PROGRESSIVE JACKPOT!",
                )
            }
        }
    }

    fun onFlipJackpotCoin(index: Int) {
        val jp = _uiState.value.jackpotPick ?: return
        if (jp.wonTier != null) return
        val coin = jp.coins.getOrNull(index) ?: return
        if (coin.isFlipped) return

        val flippedCoins = jp.coins.map { if (it.index == index) it.copy(isFlipped = true) else it }
        val counts = JackpotTier.entries.associateWith { tier ->
            flippedCoins.count { it.isFlipped && (it.tier == tier || it.isWildCrown) }
        }
        val winningTier = listOf(JackpotTier.GRAND, JackpotTier.MAJOR, JackpotTier.MINOR, JackpotTier.MINI)
            .firstOrNull { (counts[it] ?: 0) >= 3 }
        val tension = counts.filterValues { it == 2 }.keys

        if (winningTier != null) {
            audioEngine.playBigWinFanfare(isGrand = winningTier == JackpotTier.GRAND || winningTier == JackpotTier.MAJOR)
        } else if (tension.isNotEmpty()) {
            audioEngine.playAnticipationPulse(4)
        } else {
            audioEngine.playCoinTick(flippedCoins.count { it.isFlipped })
        }

        _uiState.update {
            it.copy(
                jackpotPick = jp.copy(
                    coins = flippedCoins,
                    tierCounts = counts,
                    tensionTiers = tension,
                    wonTier = winningTier,
                ),
                hapticTriggerTick = it.hapticTriggerTick + 1,
            )
        }

        if (winningTier != null) {
            viewModelScope.launch {
                speedUpDelay(1_150L)
                val state = _uiState.value
                val wallet = repository.walletFlow.first()
                val jpPrizeCents = when (winningTier) {
                    JackpotTier.MINI -> state.denom.miniCents
                    JackpotTier.MINOR -> state.denom.minorCents
                    JackpotTier.MAJOR -> wallet.majorPoolCents
                    JackpotTier.GRAND -> wallet.grandPoolCents
                }
                val grandTotal = jpPrizeCents + jp.carryBonusCents
                _uiState.update { it.copy(jackpotPick = null) }
                creditDirectWheelPrize(
                    state = state,
                    prizeCents = grandTotal,
                    label = "${winningTier.label} JACKPOT!",
                    hitJackpot = true,
                    resetMajor = winningTier == JackpotTier.MAJOR,
                    resetGrand = winningTier == JackpotTier.GRAND,
                )
            }
        }
    }

    // endregion

    private suspend fun creditDirectWheelPrize(
        state: SlotCabinetUiState,
        prizeCents: Long,
        label: String,
        hitJackpot: Boolean,
        resetMajor: Boolean = false,
        resetGrand: Boolean = false,
    ) {
        repository.recordSpinOutcome(
            machineId = state.machine.id,
            machineTitle = state.machine.title,
            betCents = state.betCents,
            winCents = prizeCents,
            bonusTriggered = true,
            bonusLabel = label,
            resetMajorPool = resetMajor,
            resetGrandPool = resetGrand,
        )
        _uiState.update {
            it.copy(
                lastWinCents = prizeCents,
                ledMode = CabinetLedMode.WIN,
                statusBanner = "$label • ${CurrencyFormatter.formatDollars(prizeCents)}!",
            )
        }
        animateWinCountUp(prizeCents, state.betCents, hitJackpot = hitJackpot)
    }

    private suspend fun animateWinCountUp(
        winCents: Long,
        betCents: Long,
        hitJackpot: Boolean,
        quickOnly: Boolean = false,
    ) {
        val tier = mathEngine.classifyWinTier(winCents, betCents, hitJackpot)
        when (tier) {
            WinCelebrationTier.NONE -> return
            WinCelebrationTier.SUB_BET -> {
                audioEngine.playSubBetTeaser()
                _uiState.update { it.copy(displayedWinCents = winCents) }
                return
            }
            WinCelebrationTier.REGULAR -> {
                audioEngine.playRegularWin(winCents.toDouble() / betCents.coerceAtLeast(1L))
                runOdometerCountUp(winCents, betCents, steps = 14, stepDelayMs = 35L, showBannerTier = null)
            }
            WinCelebrationTier.BIG,
            WinCelebrationTier.MEGA,
            WinCelebrationTier.SUPER_MEGA,
            WinCelebrationTier.JACKPOT,
            -> {
                audioEngine.playBigWinFanfare(isGrand = tier == WinCelebrationTier.JACKPOT || tier == WinCelebrationTier.SUPER_MEGA)
                if (quickOnly) {
                    _uiState.update { it.copy(displayedWinCents = winCents) }
                } else {
                    val countSteps = when (tier) {
                        WinCelebrationTier.BIG -> 26
                        WinCelebrationTier.MEGA -> 34
                        WinCelebrationTier.SUPER_MEGA, WinCelebrationTier.JACKPOT -> 42
                        else -> 24
                    }
                    runOdometerCountUp(
                        winCents = winCents,
                        betCents = betCents,
                        steps = countSteps,
                        stepDelayMs = 52L,
                        showBannerTier = tier,
                    )
                }
            }
        }
    }

    private suspend fun runOdometerCountUp(
        winCents: Long,
        betCents: Long,
        steps: Int,
        stepDelayMs: Long,
        showBannerTier: WinCelebrationTier?,
    ) {
        skipCountUpRequested = false
        var lastShownTier: WinCelebrationTier? = null
        val safeBet = betCents.coerceAtLeast(1L)
        for (i in 1..steps) {
            if (skipCountUpRequested) break
            val frac = i.toDouble() / steps
            val current = (winCents * frac).toLong()
            if (i % 3 == 0) audioEngine.playCoinTick(i)

            val liveTier: WinCelebrationTier? = showBannerTier?.let { finalTier ->
                if (finalTier == WinCelebrationTier.JACKPOT) {
                    WinCelebrationTier.JACKPOT
                } else {
                    val mult = current.toDouble() / safeBet
                    when {
                        mult >= 60.0 && finalTier == WinCelebrationTier.SUPER_MEGA -> WinCelebrationTier.SUPER_MEGA
                        mult >= 30.0 && (finalTier == WinCelebrationTier.MEGA || finalTier == WinCelebrationTier.SUPER_MEGA) -> WinCelebrationTier.MEGA
                        else -> WinCelebrationTier.BIG
                    }
                }
            }

            val tierEscalated = liveTier != null && lastShownTier != null && liveTier != lastShownTier
            if (tierEscalated) {
                audioEngine.playBigWinFanfare(isGrand = liveTier == WinCelebrationTier.SUPER_MEGA)
            }
            lastShownTier = liveTier

            _uiState.update { state ->
                state.copy(
                    displayedWinCents = current,
                    hapticTriggerTick = if (tierEscalated) state.hapticTriggerTick + 1 else state.hapticTriggerTick,
                    celebration = liveTier?.let { t ->
                        WinCelebrationState(
                            tier = t,
                            targetWinCents = winCents,
                            displayedWinCents = current,
                            label = t.headline,
                        )
                    },
                )
            }
            delay(stepDelayMs)
        }
        _uiState.update { state ->
            state.copy(
                displayedWinCents = winCents,
                celebration = showBannerTier?.let { t ->
                    WinCelebrationState(
                        tier = t,
                        targetWinCents = winCents,
                        displayedWinCents = winCents,
                        label = t.headline,
                    )
                },
            )
        }
        if (showBannerTier != null) {
            var waited = 0L
            while (waited < 1_850L && !skipCountUpRequested) {
                delay(80L)
                waited += 80L
            }
            _uiState.update { it.copy(celebration = null) }
        }
    }

    private fun startLineHitCycling() {
        lineCycleJob?.cancel()
        val hits = _uiState.value.lineHits
        if (hits.size <= 1) return
        lineCycleJob = viewModelScope.launch {
            // Brief all-lines flash first so the player sees every winning line simultaneously!
            delay(850L)
            var idx = 0
            while (true) {
                val hit = hits[idx]
                _uiState.update {
                    it.copy(
                        showAllLineWinsFlash = false,
                        highlightedHitIndex = idx,
                        statusBanner = "${hit.label} • ${CurrencyFormatter.formatDollars(hit.payoutCents)} (${idx + 1}/${hits.size})",
                    )
                }
                delay(1_250L)
                idx = (idx + 1) % hits.size
            }
        }
    }

    private fun pauseAutoSpinOnBonus() {
        if (_uiState.value.autoSpinMode != AutoSpinMode.OFF) {
            _uiState.update { it.copy(autoSpinMode = AutoSpinMode.OFF, autoSpinsLeft = 0) }
        }
    }

    private fun scheduleNextAutoSpinIfActive() {
        val state = _uiState.value
        if (state.autoSpinMode == AutoSpinMode.OFF) return
        val nextRemaining = if (state.autoSpinMode.untilBonus) 999 else state.autoSpinsLeft - 1
        if (nextRemaining <= 0) {
            _uiState.update { it.copy(autoSpinMode = AutoSpinMode.OFF, autoSpinsLeft = 0) }
            return
        }
        _uiState.update { it.copy(autoSpinsLeft = nextRemaining) }
        spinJob = viewModelScope.launch {
            delay(650L)
            if (_uiState.value.autoSpinMode != AutoSpinMode.OFF && !_uiState.value.isBusy) {
                executeBaseSpinCycle()
            }
        }
    }

    private fun showVipNotice(message: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(showVipLockNotice = message) }
            delay(2_600L)
            _uiState.update {
                if (it.showVipLockNotice == message) it.copy(showVipLockNotice = null) else it
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        bonusStartGate?.cancel()
        bonusSummaryGate?.cancel()
        spinJob?.cancel()
        lineCycleJob?.cancel()
        countUpJob?.cancel()
        blowDownJob?.cancel()
        holdRespinJob?.cancel()
    }

    class Factory(
        private val machine: SlotMachineType,
        private val repository: CasinoRepository,
        private val audioEngine: CasinoAudioEngine,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SlotCabinetViewModel(machine, repository, audioEngine) as T
        }
    }
}
