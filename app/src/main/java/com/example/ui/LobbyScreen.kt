package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurrencyFormatter
import com.example.domain.SlotMachineType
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
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.VelvetAbyss
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetBurgundyElevated
import com.example.ui.theme.VelvetCrimsonDeep
import com.example.ui.theme.WarmSilverText
import com.example.ui.theme.realmPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LobbyScreen(
    state: LobbyUiState,
    onSelectMachine: (SlotMachineType) -> Unit,
    onToggleCreditsMode: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenDailyWheel: () -> Unit,
    onOpenCashierVault: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A1120), VelvetCrimsonDeep, VelvetAbyss)
                )
            )
            .drawBehind {
                // Subtle nocturnal boutique gallery radial washes
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x282DD4BF), Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.12f),
                        radius = size.width * 0.65f,
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.14f, size.height * 0.12f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x26C084FC), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.34f),
                        radius = size.width * 0.6f,
                    ),
                    radius = size.width * 0.6f,
                    center = Offset(size.width * 0.88f, size.height * 0.34f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1FF4C84E), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.86f),
                        radius = size.width * 0.7f,
                    ),
                    radius = size.width * 0.7f,
                    center = Offset(size.width * 0.5f, size.height * 0.86f),
                )
            },
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            val columns = if (maxWidth >= 640.dp) 2 else 1

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .widthIn(max = 980.dp)
                    .align(Alignment.TopCenter)
                    .fillMaxSize(),
            ) {
                // Marquee Top Header & Balance Bar
                item(span = { GridItemSpan(columns) }) {
                    LobbyHeaderBar(
                        state = state,
                        onToggleCreditsMode = onToggleCreditsMode,
                        onToggleSound = onToggleSound,
                        onOpenCashierVault = onOpenCashierVault,
                    )
                }

                // Live Progressive GRAND & MAJOR Banner
                item(span = { GridItemSpan(columns) }) {
                    LobbyJackpotBanner(
                        grandCents = state.wallet.grandPoolCents,
                        majorCents = state.wallet.majorPoolCents,
                    )
                }

                // Daily Bonus Wheel & VIP Players' Club Row
                item(span = { GridItemSpan(columns) }) {
                    DailyAndVipRow(
                        state = state,
                        onOpenDailyWheel = onOpenDailyWheel,
                        onOpenCashierVault = onOpenCashierVault,
                    )
                }

                // Section Title
                item(span = { GridItemSpan(columns) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "BOUTIQUE REALMS",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ChampagneGoldLight,
                        )
                        Text(
                            text = "4 ORIGINAL WORLDS",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmSilverText,
                        )
                    }
                }

                // 4 Illustrated Slot Machine Cabinet Cards
                items(SlotMachineType.entries, key = { it.id }) { machine ->
                    val stats = state.machineStats[machine.id]
                    val savedBadge = if (machine == SlotMachineType.WOLF_FRAMES && state.wolfSavedFramesCount > 0) {
                        "${state.wolfSavedFramesCount} Reef • ${state.wolfSavedBricksCount} Gold"
                    } else if (stats != null && stats.biggestWinCents > 0L) {
                        "Best ${CurrencyFormatter.formatCompactDollars(stats.biggestWinCents)}"
                    } else {
                        null
                    }
                    CabinetLobbyCard(
                        machine = machine,
                        savedBadge = savedBadge,
                        onClick = { onSelectMachine(machine) },
                    )
                }

                // Entertainment-Only Footer
                item(span = { GridItemSpan(columns) }) {
                    Text(
                        text = stringResource(R.string.entertainment_disclaimer),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmSilverText.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 12.dp),
                    )
                }
            }
        }

        // Transient Toast Notice Pill
        state.bannerNotice?.let { notice ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(VelvetBurgundyElevated)
                    .border(1.5.dp, ChampagneGold, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = notice,
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampagneGoldLight,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun LobbyHeaderBar(
    state: LobbyUiState,
    onToggleCreditsMode: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenCashierVault: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "VELVET & GOLD",
                style = MaterialTheme.typography.headlineLarge,
                color = ChampagneGoldLight,
                maxLines = 1,
            )
            Text(
                text = stringResource(R.string.lobby_subtitle),
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                color = WarmSilverText,
                maxLines = 1,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Tap-to-toggle Dollars vs. Credits Balance Pill
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianFelt)
                    .border(1.5.dp, ChampagneGold, RoundedCornerShape(12.dp))
                    .clickable { onToggleCreditsMode() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("lobby_balance_toggle"),
                horizontalAlignment = Alignment.End,
            ) {
                Text(
                    text = if (state.wallet.showCreditsMode) "CREDITS (1¢)" else "BANKROLL",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.sp, letterSpacing = 0.8.sp),
                    color = ChampagneGold,
                )
                Text(
                    text = CurrencyFormatter.formatDisplayAmount(
                        cents = state.wallet.balanceCents,
                        showCredits = state.wallet.showCreditsMode,
                        denomCents = 1L,
                    ),
                    style = TabularMoneyStyle.copy(fontSize = 14.sp),
                    color = EmeraldWin,
                    maxLines = 1,
                )
            }

            IconButton(
                onClick = onOpenCashierVault,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(VelvetBurgundyElevated)
                    .border(1.dp, ChampagneGoldDeep, CircleShape)
                    .testTag("open_vault_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountBalanceWallet,
                    contentDescription = "Open Cashier and VIP Vault",
                    tint = ChampagneGoldLight,
                )
            }

            IconButton(
                onClick = onToggleSound,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(VelvetBurgundyElevated)
                    .border(1.dp, ChampagneGoldDeep, CircleShape)
                    .testTag("lobby_sound_toggle"),
            ) {
                Icon(
                    imageVector = if (state.wallet.soundEnabled) {
                        Icons.AutoMirrored.Filled.VolumeUp
                    } else {
                        Icons.AutoMirrored.Filled.VolumeOff
                    },
                    contentDescription = "Toggle Casino Audio",
                    tint = if (state.wallet.soundEnabled) ChampagneGoldLight else WarmSilverText,
                )
            }
        }
    }
}

@Composable
private fun LobbyJackpotBanner(
    grandCents: Long,
    majorCents: Long,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF1D1233), Color(0xFF10172A), Color(0xFF2E2009))
                )
            )
            .border(1.5.dp, ChampagneGold, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Text(
                text = "GRAND PROGRESSIVE",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                color = RubyGlow,
            )
            Text(
                text = CurrencyFormatter.formatDollars(grandCents),
                style = TabularMoneyStyle.copy(fontSize = 19.sp),
                color = ChampagneGoldLight,
            )
        }
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(34.dp)
                .background(ChampagneGoldDeep.copy(alpha = 0.6f))
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Text(
                text = "MAJOR PROGRESSIVE",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                color = MoltenAmber,
            )
            Text(
                text = CurrencyFormatter.formatDollars(majorCents),
                style = TabularMoneyStyle.copy(fontSize = 19.sp),
                color = IvoryText,
            )
        }
    }
}

@Composable
private fun DailyAndVipRow(
    state: LobbyUiState,
    onOpenDailyWheel: () -> Unit,
    onOpenCashierVault: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Daily Bonus Wheel Card
        Column(
            modifier = Modifier
                .weight(1.1f)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        if (state.isDailyBonusReady) {
                            listOf(Color(0xFF6B3E06), Color(0xFF331C03))
                        } else {
                            listOf(VelvetBurgundy, ObsidianFelt)
                        }
                    )
                )
                .border(
                    width = if (state.isDailyBonusReady) 1.5.dp else 1.dp,
                    color = if (state.isDailyBonusReady) ChampagneGoldLight else AntiqueBronze,
                    shape = RoundedCornerShape(16.dp),
                )
                .clickable { onOpenDailyWheel() }
                .padding(12.dp)
                .testTag("daily_wheel_card"),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Casino, contentDescription = "Daily Prize Wheel", tint = ChampagneGoldLight, modifier = Modifier.size(18.dp))
                Text("Daily Wheel", style = MaterialTheme.typography.titleSmall, color = ChampagneGoldLight)
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (state.isDailyBonusReady) {
                Text(
                    text = "READY TO SPIN!",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldWin,
                )
                Text(
                    text = "Up to $${(500 * state.vipTier.dailyBonusMultiplier).toInt()} • ${state.vipTier.dailyBonusMultiplier}× VIP",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSilverText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Text(
                    text = formatCooldown(state.dailyCooldownRemainingMs),
                    style = TabularMoneyStyle.copy(fontSize = 15.sp),
                    color = IvoryText,
                )
                Text(
                    text = "Streak: ${state.wallet.dailyStreak} days",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSilverText,
                )
            }
        }

        // VIP Players' Club Card
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(VelvetBurgundyElevated, ObsidianFelt)))
                .border(1.dp, ChampagneGold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                .clickable { onOpenCashierVault() }
                .padding(12.dp)
                .testTag("vip_club_card"),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Filled.WorkspacePremium, contentDescription = "VIP Club", tint = ChampagneGold, modifier = Modifier.size(18.dp))
                Text(
                    text = state.vipTier.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = ChampagneGoldLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { state.vipProgressFraction },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                color = ChampagneGold,
                trackColor = VelvetCrimsonDeep,
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "Max Bet ${CurrencyFormatter.formatCompactDollars(state.vipTier.maxUnlockedBetCents)}",
                style = MaterialTheme.typography.labelMedium,
                color = WarmSilverText,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CabinetLobbyCard(
    machine: SlotMachineType,
    savedBadge: String?,
    onClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(20.dp)
    val palette = machine.realmPalette()

    // Staggered per-realm animation cadence so all 4 boutique cards breathe harmoniously
    val (cycleDurationMs, propFloatMs, phaseSeed) = when (machine) {
        SlotMachineType.WOLF_FRAMES -> Triple(9000, 3400, 0.0f)
        SlotMachineType.DRAGON_HOLD_SPIN -> Triple(5400, 2600, 0.25f)
        SlotMachineType.IMPERIAL_WHEEL -> Triple(7200, 3200, 0.52f)
        SlotMachineType.ZEUS_CASCADES -> Triple(8200, 3600, 0.77f)
    }

    val infinite = rememberInfiniteTransition(label = "lobby_realm_${machine.id}")
    val particlePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(cycleDurationMs, easing = LinearEasing), RepeatMode.Restart),
        label = "particle_${machine.id}",
    )
    val breathOsc by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(propFloatMs, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath_${machine.id}",
    )
    val wheelTurn by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
        label = "wheel_turn_${machine.id}",
    )

    val kenBurnsScale = 1.04f + 0.055f * sin(((particlePhase + phaseSeed) * 2.0 * PI)).toFloat() * 0.5f + 0.028f
    val kenBurnsPanX = cos(((particlePhase + phaseSeed) * 2.0 * PI)).toFloat() * 10f
    val kenBurnsPanY = sin(((particlePhase + phaseSeed) * 2.0 * PI)).toFloat() * 4.5f

    val (primaryPropRes, secondaryPropRes) = when (machine) {
        SlotMachineType.WOLF_FRAMES -> R.drawable.sym_coral_manta to R.drawable.prop_coral_pearl_vault
        SlotMachineType.DRAGON_HOLD_SPIN -> R.drawable.prop_magma_serpent to R.drawable.prop_magma_cauldron_crimson
        SlotMachineType.IMPERIAL_WHEEL -> R.drawable.prop_masq_mask to R.drawable.sym_masq_wheel
        SlotMachineType.ZEUS_CASCADES -> R.drawable.prop_alchemy_chalice to R.drawable.sym_alch_orb
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(palette.backdropMid)
            .border(
                width = 1.7.dp,
                brush = Brush.linearGradient(
                    listOf(
                        palette.cardBorderAccent.copy(alpha = 0.72f + 0.28f * breathOsc),
                        ChampagneGold,
                        palette.secondaryAccent.copy(alpha = 0.75f + 0.25f * (1f - breathOsc)),
                    )
                ),
                shape = cardShape,
            )
            .clickable { onClick() }
            .testTag("cabinet_card_${machine.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(166.dp)
                .clipToBounds(),
        ) {
            // 1. Live Breathing Ken Burns Realm Banner Artwork
            Image(
                painter = painterResource(id = machine.bannerResId),
                contentDescription = "${machine.title} realm marquee art",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = kenBurnsScale
                        scaleY = kenBurnsScale
                        translationX = kenBurnsPanX
                        translationY = kenBurnsPanY
                    },
            )

            // 2. Realm-Specific Living Environmental Particle & Lighting Canvas
            LobbyRealmAtmosphericCanvas(
                machine = machine,
                phase = (particlePhase + phaseSeed) % 1f,
                breath = breathOsc,
                primaryAccent = palette.primaryAccent,
                secondaryAccent = palette.secondaryAccent,
                modifier = Modifier.fillMaxSize(),
            )

            // 3. Bottom Gradient Scrim Tinted to Each Realm's Atmosphere
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                palette.backdropBottom.copy(alpha = 0.18f),
                                palette.backdropBottom.copy(alpha = 0.90f),
                            )
                        )
                    )
            )

            // 4. Animated Floating 3D Hero Props Integrated Over Right Side of Banner
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp, bottom = 10.dp)
                    .size(width = 104.dp, height = 96.dp),
            ) {
                // Secondary orbiting / rotating prop emblem
                Image(
                    painter = painterResource(id = secondaryPropRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.BottomStart)
                        .offset(x = 2.dp, y = (-4f + (1f - breathOsc) * 6f).dp)
                        .graphicsLayer {
                            rotationZ = if (machine == SlotMachineType.IMPERIAL_WHEEL) wheelTurn else (breathOsc - 0.5f) * 10f
                            val s = 0.94f + 0.08f * (1f - breathOsc)
                            scaleX = s
                            scaleY = s
                        },
                )
                // Primary hero floating 3D sprite with soft glow halo
                Canvas(
                    modifier = Modifier
                        .size(72.dp)
                        .align(Alignment.TopEnd)
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                palette.primaryAccent.copy(alpha = 0.34f + 0.16f * breathOsc),
                                Color.Transparent,
                            )
                        ),
                        radius = size.minDimension * 0.62f,
                    )
                }
                Image(
                    painter = painterResource(id = primaryPropRes),
                    contentDescription = "${machine.title} hero crest",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(66.dp)
                        .align(Alignment.TopEnd)
                        .offset(
                            x = (if (machine == SlotMachineType.WOLF_FRAMES) (breathOsc - 0.5f) * 8f else 0f).dp,
                            y = (-4f + breathOsc * 7f).dp,
                        )
                        .graphicsLayer {
                            rotationZ = when (machine) {
                                SlotMachineType.WOLF_FRAMES -> -6f + breathOsc * 12f
                                SlotMachineType.IMPERIAL_WHEEL -> -8f + breathOsc * 16f
                                else -> -3f + breathOsc * 6f
                            }
                            val s = 0.97f + 0.07f * breathOsc
                            scaleX = s
                            scaleY = s
                        },
                )
            }

            // 5. Top Mechanic Badge & Saved Progress Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = machine.mechanicBadge,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 0.8.sp),
                    color = VelvetAbyss,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.cardBorderAccent)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
                if (savedBadge != null) {
                    Text(
                        text = savedBadge,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ChampagneGoldLight,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(VelvetAbyss.copy(alpha = 0.86f))
                            .border(1.dp, palette.cardBorderAccent, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            // 6. Bottom Title Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 14.dp, end = 98.dp, bottom = 8.dp),
            ) {
                Text(
                    text = machine.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = machine.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChampagneGoldLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Plain-English Bonus Hook Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.backdropBottom.copy(alpha = 0.96f))
                .padding(horizontal = 14.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = palette.cardBorderAccent,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = machine.bonusHookLine,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                color = IvoryText.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Bottom Spec Strip & Play Action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(palette.backdropBottom, palette.reelSurfaceCenter)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = machine.payStyleLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = WarmSilverText,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(5) { idx ->
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (idx < machine.volatilityRating) palette.primaryAccent else AntiqueBronze.copy(alpha = 0.45f),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = VelvetAbyss,
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(36.dp),
            ) {
                Text("ENTER", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black))
            }
        }
    }
}

@Composable
private fun LobbyRealmAtmosphericCanvas(
    machine: SlotMachineType,
    phase: Float,
    breath: Float,
    primaryAccent: Color,
    secondaryAccent: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        when (machine) {
            SlotMachineType.WOLF_FRAMES -> {
                // Underwater caustic light ribbons sweeping diagonally across the reef
                for (r in 0 until 3) {
                    val shift = ((phase + r * 0.34f) % 1f) * size.width * 1.3f - size.width * 0.15f
                    val path = Path().apply {
                        moveTo(shift, 0f)
                        lineTo(shift + 38.dp.toPx(), 0f)
                        lineTo(shift - 18.dp.toPx(), size.height)
                        lineTo(shift - 56.dp.toPx(), size.height)
                        close()
                    }
                    drawPath(
                        path = path,
                        brush = Brush.verticalGradient(
                            listOf(primaryAccent.copy(alpha = 0.18f), Color.Transparent)
                        ),
                    )
                }
                // Rising bioluminescent bubbles
                for (i in 0 until 14) {
                    val life = (phase * 1.4f + i * 0.137f) % 1f
                    val x = ((i * 71 + 19) % 100) / 100f * size.width + sin((life * 2.0 * PI + i).toDouble()).toFloat() * 8.dp.toPx()
                    val y = size.height * (1.06f - life * 1.15f)
                    val rPx = (2.2f + (i % 4) * 1.2f).dp.toPx()
                    val alpha = sin(life * PI).toFloat().coerceIn(0f, 1f) * 0.65f
                    drawCircle(
                        color = primaryAccent.copy(alpha = alpha * 0.35f),
                        radius = rPx,
                        center = Offset(x, y),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = alpha),
                        radius = rPx,
                        center = Offset(x, y),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }
            SlotMachineType.DRAGON_HOLD_SPIN -> {
                // Pulsing subterranean volcanic magma glow from below
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            primaryAccent.copy(alpha = 0.10f + 0.14f * breath),
                        )
                    )
                )
                // Rising incandescent volcanic embers
                for (i in 0 until 18) {
                    val life = (phase * 1.6f + i * 0.091f) % 1f
                    val x = ((i * 59 + 11) % 100) / 100f * size.width + sin((life * 3.0 * PI + i).toDouble()).toFloat() * 11.dp.toPx()
                    val y = size.height * (1.05f - life * 1.12f)
                    val alpha = sin(life * PI).toFloat().coerceIn(0f, 1f) * 0.88f
                    val color = when (i % 3) {
                        0 -> ChampagneGoldLight
                        1 -> primaryAccent
                        else -> secondaryAccent
                    }
                    drawCircle(
                        color = color.copy(alpha = alpha * 0.4f),
                        radius = (4.5f + (i % 3)).dp.toPx(),
                        center = Offset(x, y),
                    )
                    drawCircle(
                        color = color.copy(alpha = alpha),
                        radius = (1.8f + (i % 2) * 0.9f).dp.toPx(),
                        center = Offset(x, y),
                    )
                }
            }
            SlotMachineType.IMPERIAL_WHEEL -> {
                // Sweeping golden Venetian ballroom spotlight rays
                val sweepX = size.width * (0.15f + 0.70f * (0.5f + 0.5f * sin(phase * 2.0 * PI).toFloat()))
                val beam = Path().apply {
                    moveTo(sweepX - 24.dp.toPx(), 0f)
                    lineTo(sweepX + 24.dp.toPx(), 0f)
                    lineTo(sweepX + 86.dp.toPx(), size.height)
                    lineTo(sweepX - 86.dp.toPx(), size.height)
                    close()
                }
                drawPath(
                    path = beam,
                    brush = Brush.verticalGradient(
                        listOf(ChampagneGoldLight.copy(alpha = 0.20f), Color.Transparent)
                    ),
                )
                // Shimmering gilded carnival stardust
                for (i in 0 until 14) {
                    val twinkle = (0.5f + 0.5f * sin(((phase * 2.0 + i * 0.31) * PI)).toFloat())
                    val x = ((i * 67 + 13) % 100) / 100f * size.width
                    val y = ((i * 43 + 17) % 82) / 100f * size.height
                    val color = if (i % 3 == 0) secondaryAccent else ChampagneGoldLight
                    val len = (3.5f + twinkle * 4.5f).dp.toPx()
                    drawLine(
                        color = color.copy(alpha = twinkle * 0.85f),
                        start = Offset(x - len, y),
                        end = Offset(x + len, y),
                        strokeWidth = 1.3.dp.toPx(),
                    )
                    drawLine(
                        color = color.copy(alpha = twinkle * 0.85f),
                        start = Offset(x, y - len),
                        end = Offset(x, y + len),
                        strokeWidth = 1.3.dp.toPx(),
                    )
                }
            }
            SlotMachineType.ZEUS_CASCADES -> {
                // Enchanted moonlit violet-cyan conservatory aura
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(primaryAccent.copy(alpha = 0.22f * (0.6f + 0.4f * breath)), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.32f),
                        radius = size.width * 0.42f,
                    ),
                    radius = size.width * 0.42f,
                    center = Offset(size.width * 0.78f, size.height * 0.32f),
                )
                // Drifting moonlit firefly spores
                for (i in 0 until 16) {
                    val orbit = (phase + i * 0.083f) % 1f
                    val baseX = ((i * 61 + 9) % 100) / 100f * size.width
                    val baseY = ((i * 37 + 14) % 88) / 100f * size.height
                    val x = baseX + cos((orbit * 2.0 * PI + i).toDouble()).toFloat() * 10.dp.toPx()
                    val y = baseY + sin((orbit * 2.0 * PI + i * 1.3).toDouble()).toFloat() * 7.dp.toPx()
                    val pulse = 0.35f + 0.65f * (0.5f + 0.5f * sin((orbit * 4.0 * PI + i).toDouble()).toFloat())
                    val color = if (i % 2 == 0) secondaryAccent else primaryAccent
                    drawCircle(
                        color = color.copy(alpha = pulse * 0.42f),
                        radius = (5f + (i % 3)).dp.toPx(),
                        center = Offset(x, y),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = pulse * 0.9f),
                        radius = 1.9.dp.toPx(),
                        center = Offset(x, y),
                    )
                }
            }
        }
    }
}

private fun formatCooldown(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val hrs = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return String.format("%02d:%02d:%02d", hrs, mins, secs)
}
