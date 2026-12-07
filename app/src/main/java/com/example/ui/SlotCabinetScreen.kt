package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CurrencyFormatter
import com.example.data.VipTier
import com.example.data.local.WalletSnapshot
import com.example.domain.AutoSpinMode
import com.example.domain.Denomination
import com.example.domain.SlotMachineType
import com.example.domain.WheelThemeStyle
import com.example.domain.WolfFrameLevel
import com.example.ui.components.ActiveBonusGoalHudBar
import com.example.ui.components.BigWinCelebrationOverlay
import com.example.ui.components.BonusIntroSplashOverlay
import com.example.ui.components.BonusSummaryReceiptOverlay
import com.example.ui.components.CabinetBonusGuideSheet
import com.example.ui.components.CabinetEdgeLedFrame
import com.example.ui.components.CoralTidalTrailHeaderBar
import com.example.ui.components.CurvedGlassReelOverlay
import com.example.ui.components.DragonHoldAndSpinOverlay
import com.example.ui.components.DragonTriplePotsBar
import com.example.ui.components.FreeSpinsVolatilityPickerOverlay
import com.example.ui.components.ImperialEnvelopePickOverlay
import com.example.ui.components.InteractiveWheelOverlay
import com.example.ui.components.MatchThreeJackpotPickOverlay
import com.example.ui.components.MetamorphicTensionBadge
import com.example.ui.components.OnReelCoralCollectBeamOverlay
import com.example.ui.components.OnReelCoralTidalSurgeOverlay
import com.example.ui.components.OnReelDragonEmberFlightOverlay
import com.example.ui.components.OnReelImperialExpandingWildOverlay
import com.example.ui.components.OnReelZeusOrbFlightOverlay
import com.example.ui.components.PaylineOverlayCanvas
import com.example.ui.components.PaytableModalSheet
import com.example.ui.components.ProgressiveMarqueeBar
import com.example.ui.components.ReelColumnStrip
import com.example.ui.components.VirtualBonusBuySheet
import com.example.ui.components.ZeusGlobalMultiplierPedestal
import com.example.ui.components.ZeusLightningSurgeOverlay
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldDeep
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MoltenAmber
import com.example.ui.theme.ObsidianFelt
import com.example.ui.theme.RubyEmber
import com.example.ui.theme.RubyGlow
import com.example.ui.theme.SapphireLightning
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.VelvetAbyss
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetBurgundyElevated
import com.example.ui.theme.VelvetCrimsonDeep
import com.example.ui.theme.WarmSilverText
import com.example.ui.theme.realmPalette

@Composable
fun SlotCabinetScreen(
    cabinetViewModel: SlotCabinetViewModel,
    wallet: WalletSnapshot,
    vipTier: VipTier,
    onBackToLobby: () -> Unit,
    onToggleCreditsMode: () -> Unit,
    onToggleSound: () -> Unit,
) {
    val state by cabinetViewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val shakeOffset = androidx.compose.runtime.remember { Animatable(0f) }

    BackHandler(enabled = state.showBonusGuide || state.showPaytable || state.showBonusBuySheet || !state.isBusy) {
        when {
            state.showBonusGuide -> cabinetViewModel.toggleBonusGuide(false)
            state.showPaytable -> cabinetViewModel.togglePaytable(false)
            state.showBonusBuySheet -> cabinetViewModel.toggleBonusBuySheet(false)
            else -> onBackToLobby()
        }
    }

    LaunchedEffect(state.hapticTriggerTick) {
        if (state.hapticTriggerTick > 0 && wallet.hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    // Damped cabinet impact recoil shake (Buzzsaw, Mega Hat slam, Zeus thunder, Expanding Wilds)
    LaunchedEffect(state.cabinetShakeTick) {
        if (state.cabinetShakeTick > 0 && state.cabinetShakeIntensity > 0f) {
            val amp = state.cabinetShakeIntensity.coerceIn(2f, 12f)
            shakeOffset.snapTo(amp)
            shakeOffset.animateTo(-amp * 0.72f, tween(45))
            shakeOffset.animateTo(amp * 0.45f, tween(45))
            shakeOffset.animateTo(-amp * 0.22f, tween(40))
            shakeOffset.animateTo(0f, tween(45))
        }
    }

    val activeWinningIndices: Set<Int> = when {
        state.showAllLineWinsFlash && state.lineHits.isNotEmpty() ->
            state.lineHits.flatMap { it.cellIndices }.toSet()
        state.highlightedHitIndex in state.lineHits.indices ->
            state.lineHits[state.highlightedHitIndex].cellIndices
        state.zeusShatteringIndices.isNotEmpty() -> state.zeusShatteringIndices
        else -> emptySet()
    }

    val realmPalette = state.machine.realmPalette()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(realmPalette.backdropTop, realmPalette.backdropMid, realmPalette.backdropBottom)
                )
            ),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // 1. Top Cabinet Bar (Back, Title, Bonuses Guide, Buy Bonus, Paytable, Audio)
            CabinetTopHeader(
                machine = state.machine,
                isBackEnabled = !state.isBusy,
                isBuyBonusEnabled = !state.isBusy,
                soundEnabled = wallet.soundEnabled,
                onBack = onBackToLobby,
                onOpenBonusGuide = { cabinetViewModel.toggleBonusGuide(true) },
                onOpenBonusBuy = { cabinetViewModel.toggleBonusBuySheet(true) },
                onToggleSound = onToggleSound,
                onOpenPaytable = { cabinetViewModel.togglePaytable(true) },
            )

            // 2. Live Scaled Progressive Jackpot Marquee
            ProgressiveMarqueeBar(
                denom = state.denom,
                majorPoolCents = wallet.majorPoolCents,
                grandPoolCents = wallet.grandPoolCents,
            )

            // 3. Machine-Specific Live Feature Header OR Active Bonus Goal HUD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    state.machine == SlotMachineType.WOLF_FRAMES -> {
                        CoralTidalTrailHeaderBar(
                            coralState = state.coralCashCollect,
                            isFastMode = state.bonusFastMode,
                            onToggleFastMode = { cabinetViewModel.toggleBonusFastMode() },
                            onTapGuide = { cabinetViewModel.toggleBonusGuide(true) },
                        )
                    }
                    state.imperialFreeSpinsLeft > 0 -> {
                        ActiveBonusGoalHudBar(
                            bonusTitle = "VENETIAN GALA SPINS (${state.imperialFreeSpinsLeft} LEFT)",
                            goalHint = if (state.imperialStickyWilds.isNotEmpty()) {
                                "${state.imperialStickyWilds.size} Sticky Multi-Wilds locked across remaining spins!"
                            } else {
                                "Land Multi-Wilds or Expanding Wild columns for boosted wins!"
                            },
                            phases = listOf("1. MASKS", "2. CLOCK WHEEL", "3. GALA SPINS"),
                            activePhaseIndex = 2,
                            accentColor = ChampagneGoldLight,
                            isFastMode = state.bonusFastMode,
                            onToggleFastMode = { cabinetViewModel.toggleBonusFastMode() },
                        )
                    }
                    state.machine == SlotMachineType.ZEUS_CASCADES && state.zeusFreeSpinsLeft > 0 -> {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            ZeusGlobalMultiplierPedestal(
                                freeSpinsLeft = state.zeusFreeSpinsLeft,
                                persistentMultiplier = state.zeusPersistentMultiplier,
                                accumulatedBonusCents = state.zeusBonusAccumulatedCents,
                                isPulsingStrike = state.zeusLightningStrikeActive,
                            )
                            ActiveBonusGoalHudBar(
                                bonusTitle = "ALCHEMY TUMBLES • CHALICE ${state.zeusPersistentMultiplier}×",
                                goalHint = "8+ matching icons tumble • Elixir Orbs charge the Chalice forever!",
                                phases = listOf("1. TUMBLE", "2. CHARGE ORBS", "3. MULTIPLY"),
                                activePhaseIndex = if (state.zeusLightningStrikeActive) 1 else 0,
                                accentColor = Color(0xFFC084FC),
                                isFastMode = state.bonusFastMode,
                                onToggleFastMode = { cabinetViewModel.toggleBonusFastMode() },
                            )
                        }
                    }
                    state.machine == SlotMachineType.DRAGON_HOLD_SPIN -> {
                        DragonTriplePotsBar(
                            potLevels = state.dragonPotLevels,
                            pulsingPots = state.dragonPulsingPots,
                            onTapCauldron = { cabinetViewModel.toggleBonusGuide(true) },
                        )
                    }
                    else -> {
                        val badgeInfo = when {
                            state.machine == SlotMachineType.ZEUS_CASCADES && state.zeusOrbMultiplierSum > 1 ->
                                "${state.zeusOrbMultiplierSum}× ELIXIR ORB"
                            else -> state.machine.payStyleLabel
                        }
                        MetamorphicTensionBadge(
                            machine = state.machine,
                            pulseTick = state.metamorphicPulseTick,
                            secondaryInfo = badgeInfo,
                        )
                    }
                }
            }

            // 4. Centerpiece 3D Curved-Glass Reel Cabinet with Edge LED Chasers
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                val targetHeight = maxHeight.coerceIn(220.dp, 420.dp)
                CabinetEdgeLedFrame(
                    ledMode = state.ledMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(targetHeight)
                        .graphicsLayer {
                            translationX = shakeOffset.value
                            translationY = -shakeOffset.value * 0.45f
                        }
                        .clickable {
                            if (state.isBusy && !state.isSpinning) {
                                cabinetViewModel.onTapSpeedUp()
                            } else {
                                cabinetViewModel.onSpinOrSlamStopPressed()
                            }
                        }
                        .testTag("reel_cabinet_window"),
                ) {
                    val cols = state.machine.gridCols
                    val rows = state.machine.gridRows

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp),
                    ) {
                        for (c in 0 until cols) {
                            val colCells = List(rows) { r ->
                                state.grid.getOrElse(r * cols + c) {
                                    com.example.domain.SlotCell(state.machine.defaultFallbackSymbol())
                                }
                            }
                            val colWolfFrames = List(rows) { WolfFrameLevel.NONE }
                            val colSpinning = state.isSpinning && c >= state.stoppedReelsCount
                            val colAnticipating = state.anticipationReelIndex == c && colSpinning
                            val isReadableBonusSpin = (state.coralCashCollect != null || state.imperialFreeSpinsLeft > 0 || state.zeusFreeSpinsLeft > 0) && !state.bonusFastMode

                            ReelColumnStrip(
                                colIndex = c,
                                rows = rows,
                                cells = colCells,
                                machine = state.machine,
                                isSpinning = colSpinning,
                                isAnticipating = colAnticipating,
                                isBonusReadablePace = isReadableBonusSpin,
                                anticipationTeaseLabel = state.machine.scatterTeaseLabel(),
                                wolfFrameLevels = colWolfFrames,
                                winningIndices = activeWinningIndices,
                                hasAnyWinHighlighted = activeWinningIndices.isNotEmpty(),
                                shatteringIndices = state.zeusShatteringIndices,
                                stickyWildIndices = state.imperialStickyWilds.keys,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // Animated Multi-Line & Branching 243-Ways Payline Connectors + Node Highlights
                    if (!state.isSpinning && state.lineHits.isNotEmpty() &&
                        (state.showAllLineWinsFlash || state.highlightedHitIndex in state.lineHits.indices)
                    ) {
                        PaylineOverlayCanvas(
                            cols = cols,
                            rows = rows,
                            lineHits = state.lineHits,
                            highlightedHitIndex = state.highlightedHitIndex,
                            showAllLines = state.showAllLineWinsFlash,
                        )
                    }

                    // 3D Cylindrical Drum Shading & Curved Anti-Glare Glass Reflection
                    CurvedGlassReelOverlay(cols = cols)

                    // --- Live On-Reel Vegas Bonus Choreography Layers ---
                    // 1. Sunken Coral On-Reel Tidal Surge Rescue Shimmer & Pearl-to-Manta Cash-Collect Beams
                    state.coralCashCollect?.let { coral ->
                        if (coral.tidalSurgeCells.isNotEmpty()) {
                            OnReelCoralTidalSurgeOverlay(
                                surgeCells = coral.tidalSurgeCells,
                                rows = rows,
                                cols = cols,
                            )
                        }
                        coral.activeCollectBeam?.let { beam ->
                            OnReelCoralCollectBeamOverlay(
                                activeBeam = beam,
                                sweepTotalCents = coral.activeSweepTotalCents,
                                activeMultiplier = coral.activeMultiplier,
                                rows = rows,
                                cols = cols,
                            )
                        }
                    }
                    // 5. Dragon On-Reel Blazing Ember-to-Pot Flight Arcs
                    if (state.activeDragonEmberFlights.isNotEmpty()) {
                        OnReelDragonEmberFlightOverlay(
                            flights = state.activeDragonEmberFlights,
                            rows = rows,
                            cols = cols,
                        )
                    }
                    // 6. Imperial On-Reel Expanding Full-Reel Wild Beam Rise
                    if (state.activeImperialExpandingCols.isNotEmpty()) {
                        OnReelImperialExpandingWildOverlay(
                            expandingCols = state.activeImperialExpandingCols,
                            cols = cols,
                        )
                    }
                    // 7. Zeus On-Reel Sequential Orb-to-Pedestal Lightning Flight
                    state.activeZeusOrbFlight?.let { flight ->
                        OnReelZeusOrbFlightOverlay(
                            activeFlight = flight,
                            rows = rows,
                            cols = cols,
                        )
                    }
                    // 8. Zeus Full Lightning Surge Branching Bolts
                    if (state.zeusLightningStrikeActive && state.activeZeusOrbFlight == null && state.machine == SlotMachineType.ZEUS_CASCADES) {
                        ZeusLightningSurgeOverlay(
                            grid = state.grid,
                            totalMultiplier = state.zeusOrbMultiplierSum,
                        )
                    }
                    // 9. Alchemy Cluster Match Floating Callout Pill ("10× CHALICE • +$12.50")
                    state.zeusClusterCallout?.let { callout ->
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF1F124A), Color(0xFF5B21B6), Color(0xFF1F124A))))
                                .border(1.5.dp, ChampagneGoldLight, RoundedCornerShape(999.dp))
                                .padding(horizontal = 14.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "✦ $callout",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                color = ChampagneGoldLight,
                            )
                        }
                    }
                    // 10. Floating Multi-Line / Ways Cycling Win Badge ("LINE 4 • 4× GEODE • +$3.50 (1/4)")
                    if (!state.isSpinning && state.zeusClusterCallout == null && state.lineHits.isNotEmpty()) {
                        val badgeText = if (state.showAllLineWinsFlash && state.lineHits.size > 1) {
                            val totalLinesWin = state.lineHits.sumOf { it.payoutCents }
                            "✦ ${state.lineHits.size} WINNING LINES • +${CurrencyFormatter.formatDollars(totalLinesWin)}"
                        } else if (state.highlightedHitIndex in state.lineHits.indices) {
                            val activeHit = state.lineHits[state.highlightedHitIndex]
                            val counterSuffix = if (state.lineHits.size > 1) {
                                " (${state.highlightedHitIndex + 1}/${state.lineHits.size})"
                            } else {
                                ""
                            }
                            "✦ ${activeHit.label} • +${CurrencyFormatter.formatDollars(activeHit.payoutCents)}$counterSuffix"
                        } else {
                            null
                        }
                        badgeText?.let { label ->
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp, start = 12.dp, end = 12.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Brush.horizontalGradient(listOf(VelvetAbyss.copy(alpha = 0.92f), VelvetBurgundy, VelvetAbyss.copy(alpha = 0.92f))))
                                    .border(1.5.dp, ChampagneGoldLight, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                                    .testTag("active_line_win_badge"),
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
                                    color = ChampagneGoldLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // 5. Status Marquee Ticker + Balance & Win Readout Strip
            CabinetStatusAndMeters(
                statusBanner = state.statusBanner,
                wallet = wallet,
                denom = state.denom,
                displayedWinCents = state.displayedWinCents,
                onToggleCreditsMode = onToggleCreditsMode,
                onTapWinCountUp = { cabinetViewModel.onTapCountUpOrCelebration() },
            )

            Spacer(modifier = Modifier.height(6.dp))

            // 6. Authentic Denomination & Bet Control Deck
            CabinetControlDeck(
                state = state,
                vipTier = vipTier,
                onSelectDenom = { cabinetViewModel.selectDenomination(it, vipTier) },
                onStepBet = { cabinetViewModel.stepBet(it, vipTier) },
                onMaxBet = { cabinetViewModel.selectMaxBet(vipTier) },
                onToggleAutoMenu = { cabinetViewModel.toggleAutoMenu(it) },
                onSelectAutoMode = { cabinetViewModel.startAutoSpin(it) },
                onCancelAutoSpin = { cabinetViewModel.cancelAutoSpin() },
                onSpinOrStop = { cabinetViewModel.onSpinOrSlamStopPressed() },
            )
        }

        // VIP High-Limit Lock Toast Notice
        state.showVipLockNotice?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 56.dp, start = 20.dp, end = 20.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VelvetBurgundyElevated)
                    .border(1.5.dp, ChampagneGold, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(msg, style = MaterialTheme.typography.labelLarge, color = ChampagneGoldLight, textAlign = TextAlign.Center)
            }
        }

        // Pre-Bonus Entry Rule Card & Stage Transition Splash
        state.bonusIntro?.let { intro ->
            BonusIntroSplashOverlay(
                intro = intro,
                onConfirmStart = { cabinetViewModel.onConfirmStartBonus() },
            )
        }

        // Interactive 12-Envelope Imperial Pick Bonus
        state.envelopePick?.let { env ->
            ImperialEnvelopePickOverlay(
                state = env,
                onPickEnvelope = { cabinetViewModel.onPickImperialEnvelope(it) },
            )
        }

        // Interactive Pre-Bonus Free Spins Volatility Picker (Imperial & Zeus)
        state.volatilityPicker?.let { vp ->
            FreeSpinsVolatilityPickerOverlay(
                state = vp,
                onSelectOption = { cabinetViewModel.onSelectVolatilityOption(it) },
            )
        }

        // Interactive Flickable Multi-Pointer & 2-Tier Prize Wheel Bonus (Realm-Themed!)
        state.activeWheelBonus?.let { wheel ->
            InteractiveWheelOverlay(
                title = wheel.title,
                subtitle = wheel.subtitle,
                slices = wheel.slices,
                targetSliceIndex = wheel.targetSliceIndex,
                centerIconResId = R.drawable.sym_masq_wheel,
                themeStyle = WheelThemeStyle.VENETIAN_PALAZZO,
                activePointerCount = wheel.activePointerCount,
                wheelMultiplier = wheel.wheelMultiplier,
                isSuperOrInnerTier = wheel.isSuperOrInnerTier,
                onPegCrossed = { speed -> cabinetViewModel.audioEngine.playWheelPegClick(speed) },
                onSpinCompleted = { slice -> cabinetViewModel.onCabinetWheelFinished(slice) },
                onMultiPointerCompleted = { slices -> cabinetViewModel.onCabinetWheelMultiFinished(slices) },
            )
        }

        // Dragon Fire Triple-Pot Expanding Hold & Spin Vault Overlay
        state.holdAndSpin?.let { hs ->
            DragonHoldAndSpinOverlay(
                state = hs,
                grandPoolCents = wallet.grandPoolCents,
                onManualRespin = { cabinetViewModel.onDragonManualRespin() },
                onToggleAutoRespin = { cabinetViewModel.onDragonToggleAutoRespin() },
                onTapSpeedUp = { cabinetViewModel.onTapSpeedUp() },
            )
        }

        // Interactive 12-Coin Match-3 Royal Jackpot Pick Mini-Game
        state.jackpotPick?.let { jp ->
            MatchThreeJackpotPickOverlay(
                state = jp,
                denom = state.denom,
                majorPoolCents = wallet.majorPoolCents,
                grandPoolCents = wallet.grandPoolCents,
                onFlipCoin = { cabinetViewModel.onFlipJackpotCoin(it) },
            )
        }

        // Tiered Big / Mega / Super Mega / Jackpot Celebration with Coin Fountain
        state.celebration?.let { cel ->
            BigWinCelebrationOverlay(
                celebration = cel,
                onTapSkip = { cabinetViewModel.onTapCountUpOrCelebration() },
            )
        }

        // Itemized Post-Bonus Summary Receipt Overlay
        state.bonusSummary?.let { summary ->
            BonusSummaryReceiptOverlay(
                summary = summary,
                onCollect = { cabinetViewModel.onCollectBonusSummary() },
            )
        }

        // Visual Cabinet Bonus Guide Sheet ("How This Machine's Bonuses Work")
        if (state.showBonusGuide) {
            CabinetBonusGuideSheet(
                machine = state.machine,
                onDismiss = { cabinetViewModel.toggleBonusGuide(false) },
            )
        }

        // Virtual-Credit Feature Buy Drawer
        if (state.showBonusBuySheet) {
            VirtualBonusBuySheet(
                machineTitle = state.machine.title,
                options = cabinetViewModel.getBonusBuyOptions(),
                betCents = state.betCents,
                balanceCents = wallet.balanceCents,
                onBuyOption = { cabinetViewModel.purchaseVirtualBonus(it) },
                onDismiss = { cabinetViewModel.toggleBonusBuySheet(false) },
            )
        }

        // Paytable & Cabinet Rules Modal
        if (state.showPaytable) {
            PaytableModalSheet(
                machine = state.machine,
                betCents = state.betCents,
                onDismiss = { cabinetViewModel.togglePaytable(false) },
            )
        }
    }
}

@Composable
private fun CabinetTopHeader(
    machine: SlotMachineType,
    isBackEnabled: Boolean,
    isBuyBonusEnabled: Boolean,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onOpenBonusGuide: () -> Unit,
    onOpenBonusBuy: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenPaytable: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(
            onClick = onBack,
            enabled = isBackEnabled,
            modifier = Modifier
                .size(48.dp)
                .testTag("cabinet_back_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to Lobby",
                tint = if (isBackEnabled) ChampagneGoldLight else WarmSilverText.copy(alpha = 0.4f),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = machine.title,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 14.sp),
                color = ChampagneGoldLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Visual Bonus Guide Pill Button (48dp accessible touch target)
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clickable { onOpenBonusGuide() }
                    .padding(horizontal = 2.dp)
                    .testTag("cabinet_bonus_guide_button"),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(VelvetBurgundyElevated)
                        .border(1.dp, ChampagneGold, RoundedCornerShape(10.dp))
                        .padding(horizontal = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "Bonus Guide",
                        tint = ChampagneGoldLight,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "BONUSES",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.4.sp,
                        ),
                        color = ChampagneGoldLight,
                    )
                }
            }
            // Virtual-Credit Feature Buy Pill Button (48dp accessible touch target)
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clickable(enabled = isBuyBonusEnabled) { onOpenBonusBuy() }
                    .padding(horizontal = 2.dp)
                    .testTag("cabinet_bonus_buy_button"),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.horizontalGradient(
                                if (isBuyBonusEnabled) listOf(ChampagneGoldLight, ChampagneGold)
                                else listOf(VelvetBurgundyElevated, VelvetBurgundy)
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = if (isBuyBonusEnabled) IvoryText else AntiqueBronze,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .padding(horizontal = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingBag,
                        contentDescription = "Virtual Feature Buy",
                        tint = if (isBuyBonusEnabled) VelvetAbyss else WarmSilverText,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "BUY",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.4.sp,
                        ),
                        color = if (isBuyBonusEnabled) VelvetAbyss else WarmSilverText,
                    )
                }
            }
            IconButton(
                onClick = onOpenPaytable,
                modifier = Modifier.size(48.dp).testTag("cabinet_paytable_button"),
            ) {
                Icon(Icons.Filled.Info, contentDescription = "Paytable and Rules", tint = ChampagneGoldLight)
            }
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.size(48.dp).testTag("cabinet_sound_button"),
            ) {
                Icon(
                    imageVector = if (soundEnabled) {
                        Icons.AutoMirrored.Filled.VolumeUp
                    } else {
                        Icons.AutoMirrored.Filled.VolumeOff
                    },
                    contentDescription = "Toggle Sound",
                    tint = if (soundEnabled) ChampagneGoldLight else WarmSilverText,
                )
            }
        }
    }
}

@Composable
private fun CabinetStatusAndMeters(
    statusBanner: String,
    wallet: WalletSnapshot,
    denom: Denomination,
    displayedWinCents: Long,
    onToggleCreditsMode: () -> Unit,
    onTapWinCountUp: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        // Illuminated Marquee Ticker Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(ObsidianFelt)
                .border(1.dp, ChampagneGoldDeep.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = statusBanner,
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.8.sp),
                color = ChampagneGoldLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Balance (Tap for $/CR toggle) + Live Win Odometer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianFelt)
                    .border(1.dp, AntiqueBronze, RoundedCornerShape(10.dp))
                    .clickable { onToggleCreditsMode() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("cabinet_balance_meter"),
            ) {
                Text(
                    text = if (wallet.showCreditsMode) "CREDITS (TAP FOR $)" else "BALANCE (TAP FOR CR)",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.sp),
                    color = WarmSilverText,
                )
                Text(
                    text = CurrencyFormatter.formatDisplayAmount(
                        cents = wallet.balanceCents,
                        showCredits = wallet.showCreditsMode,
                        denomCents = denom.cents,
                    ),
                    style = TabularMoneyStyle.copy(fontSize = 16.sp),
                    color = IvoryText,
                    maxLines = 1,
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianFelt)
                    .border(
                        width = if (displayedWinCents > 0L) 1.5.dp else 1.dp,
                        color = if (displayedWinCents > 0L) EmeraldWin else AntiqueBronze,
                        shape = RoundedCornerShape(10.dp),
                    )
                    .clickable { onTapWinCountUp() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("cabinet_win_meter"),
                horizontalAlignment = Alignment.End,
            ) {
                Text(
                    text = "WIN",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.sp),
                    color = if (displayedWinCents > 0L) EmeraldWin else WarmSilverText,
                )
                Text(
                    text = CurrencyFormatter.formatDisplayAmount(
                        cents = displayedWinCents,
                        showCredits = wallet.showCreditsMode,
                        denomCents = denom.cents,
                    ),
                    style = TabularMoneyStyle.copy(fontSize = 16.sp),
                    color = if (displayedWinCents > 0L) EmeraldWin else WarmSilverText,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun CabinetControlDeck(
    state: SlotCabinetUiState,
    vipTier: VipTier,
    onSelectDenom: (Denomination) -> Unit,
    onStepBet: (Int) -> Unit,
    onMaxBet: () -> Unit,
    onToggleAutoMenu: (Boolean) -> Unit,
    onSelectAutoMode: (AutoSpinMode) -> Unit,
    onCancelAutoSpin: () -> Unit,
    onSpinOrStop: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(VelvetBurgundy, ObsidianFelt)))
            .border(1.5.dp, ChampagneGoldDeep, RoundedCornerShape(18.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Multi-Denomination Selector Row (1¢ / 2¢ / 5¢ / 10¢ / $1)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Denomination.entries.forEach { d ->
                val isSelected = d == state.denom
                val isHighLimitLocked = d.betLadderCents.min() > vipTier.maxUnlockedBetCents
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when {
                                isSelected -> Brush.verticalGradient(listOf(ChampagneGoldLight, ChampagneGold))
                                else -> Brush.verticalGradient(listOf(VelvetBurgundyElevated, VelvetCrimsonDeep))
                            }
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) IvoryText else ChampagneGoldDeep.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(8.dp),
                        )
                        .clickable(enabled = !state.isBusy) { onSelectDenom(d) }
                        .testTag("denom_${d.label}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (isHighLimitLocked) {
                            Icon(Icons.Filled.Lock, contentDescription = "VIP Locked", tint = WarmSilverText, modifier = Modifier.size(11.dp))
                        }
                        Text(
                            text = d.label,
                            style = TabularMoneyStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Black),
                            color = if (isSelected) VelvetAbyss else IvoryText,
                        )
                    }
                }
            }
        }

        // Main Action Row: Bet Steppers | AUTO / MAX | Oversized 3D SPIN Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Bet - / Value / +
            Row(
                modifier = Modifier
                    .weight(1.35f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianFelt)
                    .border(1.dp, ChampagneGoldDeep, RoundedCornerShape(14.dp)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = { onStepBet(-1) },
                    enabled = !state.isBusy,
                    modifier = Modifier.size(48.dp).testTag("bet_minus_button"),
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Decrease Bet", tint = ChampagneGoldLight)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TOTAL BET", style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.sp), color = WarmSilverText)
                    Text(
                        text = CurrencyFormatter.formatDollars(state.betCents),
                        style = TabularMoneyStyle.copy(fontSize = 14.sp),
                        color = ChampagneGoldLight,
                        maxLines = 1,
                    )
                }

                IconButton(
                    onClick = { onStepBet(1) },
                    enabled = !state.isBusy,
                    modifier = Modifier.size(48.dp).testTag("bet_plus_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Increase Bet", tint = ChampagneGoldLight)
                }
            }

            // MAX & Smart AUTO Column
            Column(
                modifier = Modifier.weight(0.65f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(25.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(VelvetBurgundyElevated)
                        .border(1.dp, ChampagneGoldDeep, RoundedCornerShape(7.dp))
                        .clickable(enabled = !state.isBusy) { onMaxBet() }
                        .testTag("max_bet_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("MAX BET", style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp, fontWeight = FontWeight.Black), color = ChampagneGoldLight)
                }

                Box {
                    val autoActive = state.autoSpinMode != AutoSpinMode.OFF
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(25.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (autoActive) RubyEmber else VelvetBurgundyElevated)
                            .border(1.dp, if (autoActive) ChampagneGoldLight else ChampagneGoldDeep, RoundedCornerShape(7.dp))
                            .clickable {
                                if (autoActive) onCancelAutoSpin() else onToggleAutoMenu(true)
                            }
                            .testTag("auto_spin_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Filled.Autorenew, contentDescription = null, tint = IvoryText, modifier = Modifier.size(12.dp))
                            Text(
                                text = if (autoActive) {
                                    if (state.autoSpinMode.untilBonus) "STOP" else "AUTO ${state.autoSpinsLeft}"
                                } else {
                                    "AUTO"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
                                color = IvoryText,
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = state.showAutoMenu,
                        onDismissRequest = { onToggleAutoMenu(false) },
                        modifier = Modifier.background(VelvetBurgundy),
                    ) {
                        listOf(
                            AutoSpinMode.TEN,
                            AutoSpinMode.TWENTY_FIVE,
                            AutoSpinMode.FIFTY,
                            AutoSpinMode.UNTIL_BONUS,
                        ).forEach { mode ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${mode.label} (Stops on Bonus)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ChampagneGoldLight,
                                    )
                                },
                                onClick = { onSelectAutoMode(mode) },
                            )
                        }
                    }
                }
            }

            // Oversized 3D Champagne-Gold SPIN / STOP Button
            val spinLabel = when {
                state.isSpinning && state.anticipationReelIndex == null -> "STOP"
                state.isSpinning -> "..."
                else -> "SPIN"
            }
            Button(
                onClick = onSpinOrStop,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = VelvetAbyss,
                ),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1.05f)
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            if (state.isSpinning) {
                                listOf(RubyGlow, RubyEmber, Color(0xFF7F1D1D))
                            } else {
                                listOf(ChampagneGoldLight, ChampagneGold, ChampagneGoldDeep)
                            }
                        )
                    )
                    .border(2.dp, ChampagneGoldLight, RoundedCornerShape(16.dp))
                    .testTag("spin_button"),
            ) {
                Text(
                    text = spinLabel,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp,
                    ),
                    color = if (state.isSpinning) IvoryText else VelvetAbyss,
                )
            }
        }
    }
}
