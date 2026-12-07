package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlin.math.floor
import kotlin.math.roundToInt
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurrencyFormatter
import com.example.data.local.MachineStatsEntity
import com.example.data.local.SpinRecordEntity
import com.example.domain.DragonPotType
import com.example.domain.DragonPowerOrbType
import com.example.domain.SlotMachineType
import com.example.domain.WolfBlowDownWave
import com.example.domain.WolfFrameLevel
import com.example.domain.WolfHouseReveal
import com.example.ui.HoldAndSpinState
import com.example.ui.LobbyUiState
import com.example.ui.WolfBlowDownState
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.BrickFrameCrimson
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
import com.example.ui.theme.StickFrameWood
import com.example.ui.theme.StrawFrameGold
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.VelvetAbyss
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetBurgundyElevated
import com.example.ui.theme.VelvetCrimsonDeep
import com.example.ui.theme.WarmSilverText
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin

/**
 * Interactive Big Bad Wolf "3-WAVE HUFF & BLOW!" Finale Overlay:
 * - Supports both 5x3 Standard and 5x6 Expanded Super Village grids
 * - Wave 1 (Straw Breeze) -> Wave 2 (Stick Gust + Surprise Brick Upgrade) ->
 *   Wave 3 (Tap each Brick Mansion 1-by-1 for an interior spinning prize drum / 2x / Jackpot Pick!)
 * - Tap anywhere during slow-roll spins to speed up!
 */
@Composable
fun WolfBlowDownOverlay(
    state: WolfBlowDownState,
    onTapToBlow: () -> Unit,
    onTapHouseCell: (Int) -> Unit,
    onAutoBlowAll: () -> Unit,
    onTapSpeedUp: () -> Unit,
) {
    val revealByCell = state.reveals.associateBy { it.cellIndex }
    val rows = state.gridRows.coerceIn(3, 6)
    val isCompactGrid = rows >= 5
    val isBrickWave = state.currentWave == WolfBlowDownWave.BRICK

    val infinite = rememberInfiniteTransition(label = "wolf_blow_fx")
    val windPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Restart),
        label = "wind_phase",
    )
    val idleBreath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wolf_breath",
    )
    val shakeOsc by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(65, easing = LinearEasing), RepeatMode.Reverse),
        label = "wolf_shake",
    )
    val drumSpinTick by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(240, easing = LinearEasing), RepeatMode.Restart),
        label = "mansion_drum_tick",
    )

    val wolfScale by animateFloatAsState(
        targetValue = if (state.isWindGustActive) 1.24f else 1.0f + idleBreath * 0.05f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "wolf_hero_scale",
    )
    val wolfLungeX by animateFloatAsState(
        targetValue = if (state.isWindGustActive) 14f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
        label = "wolf_hero_lunge",
    )

    val waveBadgeColor = when (state.currentWave) {
        WolfBlowDownWave.STRAW -> StrawFrameGold
        WolfBlowDownWave.STICK -> StickFrameWood
        WolfBlowDownWave.BRICK -> RubyGlow
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = 0.94f))
            .then(
                if (state.isWindGustActive || state.activeMansionSpinIndex != null) {
                    Modifier.clickable { onTapSpeedUp() }
                } else {
                    Modifier
                }
            )
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        VegasGodRaysCanvas(
            primaryColor = if (isBrickWave) RubyGlow else ChampagneGold,
            secondaryColor = MoltenAmber,
            alpha = if (state.isWindGustActive) 0.28f else 0.14f,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .widthIn(max = 530.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF4B0F1E), VelvetBurgundy, VelvetCrimsonDeep)))
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(listOf(ChampagneGoldLight, waveBadgeColor, MoltenAmber)),
                    shape = RoundedCornerShape(24.dp),
                )
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Animated 3D Big Bad Wolf Hero Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier.size(74.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    (if (state.isWindGustActive) ChampagneGoldLight else MoltenAmber).copy(alpha = 0.45f),
                                    Color.Transparent,
                                )
                            ),
                            radius = size.minDimension * 0.56f,
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.prop_coral_tidal_manta),
                        contentDescription = "Tidal Manta Surge",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(70.dp)
                            .graphicsLayer {
                                scaleX = wolfScale
                                scaleY = wolfScale
                                translationX = wolfLungeX
                                rotationZ = if (state.isWindGustActive) 5f else (idleBreath - 0.5f) * 3f
                            },
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = state.featureTitle,
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 16.sp),
                            color = ChampagneGoldLight,
                            maxLines = 1,
                        )
                        if (isCompactGrid) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(SapphireLightning)
                                    .padding(horizontal = 6.dp, vertical = 1.dp),
                            ) {
                                Text(
                                    text = "5×6",
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                    color = Color.White,
                                )
                            }
                        }
                    }
                    Text(
                        text = CurrencyFormatter.formatDollars(state.accumulatedBonusCents),
                        style = TabularMoneyStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.Black),
                        color = EmeraldWin,
                        maxLines = 1,
                    )
                    Text(
                        text = "${state.revealedCount} / ${state.reveals.size} REEF VAULTS OPENED",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = WarmSilverText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3-Wave Escalation Progress Bar + Surprise Upgrade Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianFelt)
                    .border(1.dp, waveBadgeColor.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = state.upgradeFlashBanner ?: state.currentWave.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp,
                    ),
                    color = if (state.upgradeFlashBanner != null) EmeraldWin else waveBadgeColor,
                    maxLines = 1,
                )
                Text(
                    text = if (state.activeMansionSpinIndex != null) {
                        "TAP TO SPEED UP"
                    } else if (isBrickWave && !state.isFinished) {
                        "TAP ANY MANSION!"
                    } else {
                        "3-WAVE FINALE"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    color = ChampagneGoldLight,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 5x3 or 5x6 Built Houses Village Grid
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompactGrid) 304.dp else 234.dp)
                    .graphicsLayer {
                        if (state.isWindGustActive) {
                            translationX = shakeOsc * 4.5f
                            translationY = -shakeOsc * 2.5f
                        }
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF1A0710), ObsidianFelt)))
                    .border(
                        width = 1.5.dp,
                        color = if (state.isWindGustActive) ChampagneGoldLight else ChampagneGoldDeep,
                        shape = RoundedCornerShape(16.dp),
                    )
                    .padding(5.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(if (isCompactGrid) 3.dp else 5.dp),
                ) {
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(if (isCompactGrid) 3.dp else 5.dp),
                        ) {
                            for (c in 0 until 5) {
                                val idx = r * 5 + c
                                val house = revealByCell[idx]
                                val canTapMansion = isBrickWave &&
                                    house != null &&
                                    house.frameLevel == WolfFrameLevel.BRICK &&
                                    !house.isRevealed &&
                                    !state.isWindGustActive &&
                                    state.activeMansionSpinIndex == null
                                WolfHouseStageCell(
                                    house = house,
                                    compact = isCompactGrid,
                                    isWindGustActive = state.isWindGustActive,
                                    isSpinningMansionDrum = state.activeMansionSpinIndex == idx,
                                    isTappableMansion = canTapMansion,
                                    drumSpinTick = drumSpinTick,
                                    shakeOsc = shakeOsc,
                                    onTapCell = {
                                        if (canTapMansion) onTapHouseCell(idx)
                                    },
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                )
                            }
                        }
                    }
                }

                // Multi-layered Golden Swirling Vortex Wind Gust Canvas
                if (state.isWindGustActive) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        for (lane in 0 until 6) {
                            val baseY = size.height * (0.10f + lane * 0.16f)
                            val offset = (windPhase + lane * 0.14f) % 1f
                            val startX = -size.width * 0.25f + offset * size.width * 1.35f
                            val ribbonLen = size.width * 0.42f
                            val wavePath = Path().apply {
                                moveTo(startX, baseY)
                                quadraticTo(
                                    startX + ribbonLen * 0.45f,
                                    baseY - 16f + (lane % 2) * 32f,
                                    startX + ribbonLen,
                                    baseY - 6f,
                                )
                            }
                            drawPath(
                                path = wavePath,
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        ChampagneGoldLight.copy(alpha = 0.88f),
                                        Color.White.copy(alpha = 0.75f),
                                        Color.Transparent,
                                    ),
                                    startX = startX,
                                    endX = startX + ribbonLen,
                                ),
                                style = Stroke(width = (3.5f + (lane % 3) * 1.6f).dp.toPx(), cap = StrokeCap.Round),
                            )
                            drawCircle(
                                color = ChampagneGoldLight.copy(alpha = 0.85f),
                                radius = 3.dp.toPx(),
                                center = Offset(startX + ribbonLen * 0.65f, baseY - 8f),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val primaryButtonLabel = when {
                state.isFinished -> if (state.pendingJackpotPick) "ENTERING JACKPOT PICK..." else "COLLECTING..."
                state.activeMansionSpinIndex != null -> "TAP TO SPEED UP"
                state.currentWave == WolfBlowDownWave.STRAW -> "WAVE 1: SURGE KELP!"
                state.currentWave == WolfBlowDownWave.STICK -> "WAVE 2: SURGE CORAL!"
                else -> "OPEN NEXT VAULT!"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        if (state.activeMansionSpinIndex != null) onTapSpeedUp() else onTapToBlow()
                    },
                    enabled = !state.isFinished && (!state.isWindGustActive || state.activeMansionSpinIndex != null),
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = VelvetAbyss),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.45f)
                        .height(52.dp)
                        .testTag("wolf_huff_blow_button"),
                ) {
                    Text(
                        text = primaryButtonLabel,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp,
                        ),
                        maxLines = 1,
                    )
                }
                OutlinedButton(
                    onClick = onAutoBlowAll,
                    enabled = !state.isFinished && !state.isWindGustActive && state.activeMansionSpinIndex == null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .height(52.dp)
                        .testTag("wolf_auto_blow_button"),
                ) {
                    Text("BLOW ALL", color = ChampagneGoldLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun WolfHouseStageCell(
    house: WolfHouseReveal?,
    compact: Boolean,
    isWindGustActive: Boolean,
    isSpinningMansionDrum: Boolean,
    isTappableMansion: Boolean,
    drumSpinTick: Float,
    shakeOsc: Float,
    onTapCell: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val burstProgress = remember(house?.cellIndex) { Animatable(0f) }
    LaunchedEffect(house?.isRevealed) {
        if (house?.isRevealed == true) {
            burstProgress.snapTo(0.01f)
            burstProgress.animateTo(1f, animationSpec = tween(560, easing = FastOutSlowInEasing))
        }
    }

    val revealScale by animateFloatAsState(
        targetValue = if (house?.isRevealed == true) 1f else 0.96f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
        label = "house_reveal_scale",
    )

    val housePropResId = when (house?.frameLevel) {
        WolfFrameLevel.BRICK -> R.drawable.prop_coral_pearl_vault
        WolfFrameLevel.STICK -> R.drawable.prop_coral_reef_arch
        else -> R.drawable.prop_coral_kelp_pod
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 7.dp else 10.dp))
            .background(
                when {
                    house == null -> VelvetAbyss.copy(alpha = 0.42f)
                    isSpinningMansionDrum -> Color(0xFF0E4A5C)
                    house.isRevealed && house.triggersJackpotPick -> Color(0xFF5A1024)
                    house.isRevealed && house.jackpotTier != null -> Color(0xFF5A1024)
                    house.isRevealed -> Color(0xFF0B3F3B)
                    house.frameLevel == WolfFrameLevel.BRICK -> Color(0xFF3E2D08)
                    house.frameLevel == WolfFrameLevel.STICK -> Color(0xFF42171B)
                    else -> Color(0xFF0A3229)
                }
            )
            .border(
                width = when {
                    house == null -> 0.5.dp
                    isSpinningMansionDrum || isTappableMansion -> 2.dp
                    house.isRevealed -> 1.8.dp
                    else -> 1.3.dp
                },
                color = when {
                    house == null -> AntiqueBronze.copy(alpha = 0.28f)
                    isSpinningMansionDrum -> ChampagneGoldLight
                    isTappableMansion -> RubyGlow
                    house.isRevealed && (house.jackpotTier != null || house.triggersJackpotPick) -> RubyGlow
                    house.isRevealed -> ChampagneGoldLight
                    house.frameLevel == WolfFrameLevel.BRICK -> BrickFrameCrimson
                    house.frameLevel == WolfFrameLevel.STICK -> StickFrameWood
                    else -> StrawFrameGold
                },
                shape = RoundedCornerShape(if (compact) 7.dp else 10.dp),
            )
            .then(
                if (isTappableMansion) Modifier.clickable { onTapCell() } else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (house != null) {
            if (isSpinningMansionDrum) {
                // Smooth vertically rolling miniature Pearl Vault Prize Medallion Drum!
                RollingVaultPrizeDrum(
                    compact = compact,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (house.isRevealed) {
                Column(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = revealScale
                            scaleY = revealScale
                        }
                        .padding(1.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (house.triggersJackpotPick) {
                        Text(
                            text = "JACKPOT PICK!",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = if (compact) 6.5.sp else 7.5.sp,
                                fontWeight = FontWeight.Black,
                            ),
                            color = RubyGlow,
                            maxLines = 1,
                        )
                    } else if (house.jackpotTier != null) {
                        Text(
                            text = house.jackpotTier.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = if (compact) 7.sp else 8.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.4.sp,
                            ),
                            color = ChampagneGoldLight,
                            maxLines = 1,
                        )
                    } else if (house.multiplierApplied > 1) {
                        Text(
                            text = "${house.multiplierApplied}× VAULT",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = if (compact) 6.5.sp else 7.5.sp,
                                fontWeight = FontWeight.Black,
                            ),
                            color = EmeraldWin,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = CurrencyFormatter.formatCompactDollars(house.prizeCents),
                        style = TabularMoneyStyle.copy(
                            fontSize = if (compact) 9.5.sp else 11.sp,
                            fontWeight = FontWeight.Black,
                        ),
                        color = if (house.jackpotTier != null || house.triggersJackpotPick) ChampagneGoldLight else IvoryText,
                        maxLines = 1,
                    )
                }

                val p = burstProgress.value
                if (p > 0f && p < 1f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxR = size.minDimension * 0.72f
                        val alpha = (1f - p).coerceIn(0f, 1f)
                        drawCircle(
                            color = ChampagneGoldLight.copy(alpha = alpha * 0.85f),
                            radius = maxR * (0.24f + p * 0.88f),
                            center = center,
                            style = Stroke(width = (3.5f * alpha).dp.toPx()),
                        )
                        // Themed blow-down debris: flying Straw stalks, Cedar Wood beams, or Crimson Brick chunks!
                        for (i in 0 until 10) {
                            val angle = (i * 36.0 + 14.0) * PI / 180.0
                            val dist = maxR * (0.18f + p * 1.05f)
                            val sx = center.x + cos(angle).toFloat() * dist
                            val sy = center.y + sin(angle).toFloat() * dist + (p * p * 12.dp.toPx())
                            rotate(degrees = (i * 42f + p * 210f * (if (i % 2 == 0) 1f else -1f)), pivot = Offset(sx, sy)) {
                                when (house.frameLevel) {
                                    WolfFrameLevel.STRAW -> {
                                        // Flying golden straw stalks
                                        drawLine(
                                            color = (if (i % 2 == 0) StrawFrameGold else ChampagneGoldLight).copy(alpha = alpha),
                                            start = Offset(sx - 5.dp.toPx(), sy),
                                            end = Offset(sx + 5.dp.toPx(), sy),
                                            strokeWidth = 2.dp.toPx(),
                                            cap = StrokeCap.Round,
                                        )
                                    }
                                    WolfFrameLevel.STICK -> {
                                        // Splintered tumbling timber wood beams
                                        drawRect(
                                            color = (if (i % 2 == 0) StickFrameWood else Color(0xFFE59A4B)).copy(alpha = alpha),
                                            topLeft = Offset(sx - 4.5.dp.toPx(), sy - 1.8.dp.toPx()),
                                            size = Size(9.dp.toPx(), 3.6.dp.toPx()),
                                        )
                                    }
                                    else -> {
                                        // Heavy crimson brick masonry chunks & golden spark chips
                                        drawRect(
                                            color = (if (i % 3 == 0) ChampagneGoldLight else BrickFrameCrimson).copy(alpha = alpha),
                                            topLeft = Offset(sx - 3.6.dp.toPx(), sy - 2.4.dp.toPx()),
                                            size = Size(7.2.dp.toPx(), 4.8.dp.toPx()),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Real 3D Illustrated Straw / Stick / Brick House Prop!
                Box(
                    modifier = Modifier.fillMaxSize().padding(if (compact) 1.dp else 3.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = housePropResId),
                        contentDescription = "${house.frameLevel.label} House",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = if (compact) 6.dp else 10.dp)
                            .graphicsLayer {
                                if (isWindGustActive) {
                                    rotationZ = shakeOsc * 7.5f
                                    translationX = shakeOsc * 3f
                                } else if (isTappableMansion) {
                                    scaleX = 1.04f + shakeOsc * 0.02f
                                    scaleY = 1.04f + shakeOsc * 0.02f
                                }
                            },
                    )
                    Text(
                        text = if (isTappableMansion) "TAP!" else house.frameLevel.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = if (compact) 6.5.sp else 7.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.3.sp,
                        ),
                        color = if (isTappableMansion) EmeraldWin else ChampagneGoldLight,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .clip(RoundedCornerShape(4.dp))
                            .background(VelvetAbyss.copy(alpha = 0.85f))
                            .padding(horizontal = 3.dp, vertical = 1.dp),
                    )
                }
            }
        }
    }
}

/**
 * Dragon Fire Hold & Spin Triple-Pot Ember Vault Overlay:
 * - Active Triple Pot Crests (Crimson 5×6 Expand, Jade Power Orbs, Gold Jackpot Pick)
 * - Expanding 5×3 -> 5×4 -> 5×5 -> 5×6 rows with 3D Brass Padlock unlock bars (8 / 12 / 16 orbs!)
 * - Power Orb visual beams & shockwaves (2× Double Booster, +ALL Payer, Golden Collector, +1 Max Heart)
 * - Manual tactile RESPIN button + AUTO toggle + Tap-to-speed-up!
 */
@Composable
fun DragonHoldAndSpinOverlay(
    state: HoldAndSpinState,
    grandPoolCents: Long,
    onManualRespin: () -> Unit,
    onToggleAutoRespin: () -> Unit,
    onTapSpeedUp: () -> Unit,
) {
    val isCrimsonActive = DragonPotType.CRIMSON_EXPAND in state.activePots
    val totalGridRows = if (isCrimsonActive) 6 else 3
    val unlockedRows = state.unlockedRows.coerceIn(3, totalGridRows)
    val totalActiveSpots = unlockedRows * 5
    val isCompactGrid = totalGridRows > 3

    val infinite = rememberInfiniteTransition(label = "dragon_hold_fx")
    val chasePulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "chase_pulse",
    )
    val emberPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "ember_phase",
    )
    val miniReelBlurPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(185, easing = LinearEasing), RepeatMode.Restart),
        label = "mini_reel_blur",
    )
    val dragonHover by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dragon_hover",
    )

    val powerFxAnim = remember(state.activePowerFxSourceIndex, state.collectorFlashIndex) { Animatable(0f) }
    LaunchedEffect(state.activePowerFxSourceIndex, state.collectorFlashIndex) {
        if (state.activePowerFxSourceIndex != null || state.collectorFlashIndex != null) {
            powerFxAnim.snapTo(0f)
            powerFxAnim.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
        }
    }

    val dragonScale by animateFloatAsState(
        targetValue = when {
            state.collectorFlashIndex != null || state.activePowerFxSourceIndex != null -> 1.18f
            state.isLastSpotGrandChase -> 1.08f + chasePulse * 0.08f
            else -> 1.0f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dragon_scale",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = 0.94f))
            .then(
                if (state.isRespinning) Modifier.clickable { onTapSpeedUp() } else Modifier
            )
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Rising Molten Ember Particles Backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val count = if (state.isLastSpotGrandChase) 42 else 26
            for (i in 0 until count) {
                val life = (emberPhase + (i * 0.073f)) % 1f
                val baseX = ((i * 53) % 100) / 100f * size.width
                val sway = sin((life * 2.0 * PI + i).toDouble()).toFloat() * 18.dp.toPx()
                val y = size.height * (1.05f - life * 1.15f)
                val alpha = (sin(life * PI).toFloat() * 0.78f).coerceIn(0f, 1f)
                val radius = (1.8f + (i % 4) * 1.1f).dp.toPx()
                drawCircle(
                    color = (if (i % 3 == 0) ChampagneGoldLight else if (i % 2 == 0) MoltenAmber else RubyGlow).copy(alpha = alpha),
                    radius = radius,
                    center = Offset(baseX + sway, y),
                )
            }
            if (state.isLastSpotGrandChase) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, RubyGlow.copy(alpha = 0.12f + chasePulse * 0.22f)),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.maxDimension * 0.65f,
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 530.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF4F0B10), Color(0xFF280509), VelvetCrimsonDeep)))
                .border(
                    width = if (state.isLastSpotGrandChase) 2.5.dp else 2.dp,
                    color = if (state.isLastSpotGrandChase) RubyGlow.copy(alpha = 0.6f + chasePulse * 0.4f) else ChampagneGold,
                    shape = RoundedCornerShape(24.dp),
                )
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Hovering 3D Golden Dragon Crest + Respin Gems Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(modifier = Modifier.size(66.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    (if (state.isLastSpotGrandChase) RubyGlow else MoltenAmber).copy(alpha = 0.48f),
                                    Color.Transparent,
                                )
                            ),
                            radius = size.minDimension * 0.56f,
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.prop_magma_serpent),
                        contentDescription = "Molten Lava Serpent",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(64.dp)
                            .offset(y = (dragonHover * 3.5f).dp)
                            .graphicsLayer {
                                scaleX = dragonScale
                                scaleY = dragonScale
                            },
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            Icons.Filled.LocalFireDepartment,
                            contentDescription = "Obsidian Magma Core",
                            tint = if (state.isLastSpotGrandChase) RubyGlow else MoltenAmber,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (state.isLastSpotGrandChase) "GRAND CHASE!" else "MAGMA CAVERN VAULT",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 16.sp),
                            color = if (state.isLastSpotGrandChase) RubyGlow else ChampagneGoldLight,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = CurrencyFormatter.formatDollars(state.totalLockedCents),
                        style = TabularMoneyStyle.copy(fontSize = 23.sp, fontWeight = FontWeight.Black),
                        color = EmeraldWin,
                        maxLines = 1,
                    )
                    val nextUnlockTarget = if (isCrimsonActive) {
                        when {
                            unlockedRows < 4 -> 8 to 4
                            unlockedRows < 5 -> 12 to 5
                            unlockedRows < 6 -> 16 to 6
                            else -> null
                        }
                    } else null
                    Text(
                        text = when {
                            state.isLastSpotGrandChase ->
                                "1 SPOT LEFT FOR ${CurrencyFormatter.formatCompactDollars(grandPoolCents)} GRAND!"
                            state.anticipatingLastLife ->
                                "FINAL RESPIN! LAND ANY ORB TO RESET TO ${state.maxRespins}!"
                            nextUnlockTarget != null ->
                                "${state.lockedOrbs.size}/${nextUnlockTarget.first} ORBS → SHATTER ROW ${nextUnlockTarget.second}"
                            else ->
                                "${state.lockedOrbs.size}/$totalActiveSpots ORBS LOCKED"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = if (state.isLastSpotGrandChase || state.anticipatingLastLife) ChampagneGoldLight else WarmSilverText,
                        maxLines = 1,
                    )
                }

                // 3 or 4 Glowing Fireball Respin Gems (4 when Dragon Heart Power Orb lands!)
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianFelt)
                        .border(
                            width = 1.2.dp,
                            color = if (state.maxRespins > 3) RubyGlow else ChampagneGold,
                            shape = RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "RESPINS",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.sp, fontWeight = FontWeight.Black),
                        color = WarmSilverText,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (pip in 1..state.maxRespins.coerceIn(3, 4)) {
                            val active = pip <= state.respinsLeft
                            Box(
                                modifier = Modifier
                                    .size(13.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) {
                                            Brush.radialGradient(listOf(ChampagneGoldLight, MoltenAmber, RubyEmber))
                                        } else {
                                            Brush.radialGradient(listOf(VelvetBurgundyElevated, VelvetAbyss))
                                        }
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (active) ChampagneGoldLight else AntiqueBronze.copy(alpha = 0.45f),
                                        shape = CircleShape,
                                    ),
                            )
                        }
                    }
                }
            }

            // Active Triple Pots Pills + Row Unlock / Power Flash Banner
            if (state.activePots.isNotEmpty() || state.rowUnlockFlashBanner != null) {
                Spacer(modifier = Modifier.height(6.dp))
                if (state.rowUnlockFlashBanner != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF0A3A22), EmeraldWin.copy(alpha = 0.35f), Color(0xFF0A3A22))))
                            .border(1.dp, EmeraldWin, RoundedCornerShape(8.dp))
                            .padding(vertical = 3.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = state.rowUnlockFlashBanner,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
                            color = ChampagneGoldLight,
                            maxLines = 1,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DragonPotType.entries.forEach { pot ->
                            val isActive = pot in state.activePots
                            val potColor = Color(pot.accentHex)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isActive) potColor.copy(alpha = 0.28f) else ObsidianFelt.copy(alpha = 0.6f))
                                    .border(
                                        width = if (isActive) 1.2.dp else 0.7.dp,
                                        color = if (isActive) potColor else AntiqueBronze.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(8.dp),
                                    )
                                    .padding(vertical = 3.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (isActive) "★ ${pot.label}" else pot.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 8.5.sp,
                                        fontWeight = if (isActive) FontWeight.Black else FontWeight.Medium,
                                    ),
                                    color = if (isActive) ChampagneGoldLight else WarmSilverText.copy(alpha = 0.5f),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 5×3 or 5×6 Expanding Ember Vault Grid + Padlock Bars + Power Orb Beams!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompactGrid) 308.dp else 234.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF1F0508), ObsidianFelt)))
                    .border(
                        width = 1.5.dp,
                        color = if (state.isLastSpotGrandChase) RubyGlow else RubyEmber.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(16.dp),
                    )
                    .padding(5.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(if (isCompactGrid) 3.dp else 5.dp),
                ) {
                    // Display top-most rows down to row 0 so expanding rows rise upward like Ultimate Fire Link!
                    for (displayRow in (totalGridRows - 1) downTo 0) {
                        val isRowShattering = state.unlockingRowIndex == displayRow
                        val isRowLocked = displayRow >= unlockedRows || isRowShattering
                        if (isRowLocked) {
                            val needOrbs = when (displayRow) {
                                3 -> 8
                                4 -> 12
                                else -> 16
                            }
                            val remaining = (needOrbs - state.lockedOrbs.size).coerceAtLeast(1)
                            val shatterProgress = remember(displayRow, isRowShattering) { Animatable(0f) }
                            LaunchedEffect(isRowShattering) {
                                if (isRowShattering) {
                                    shatterProgress.snapTo(0f)
                                    shatterProgress.animateTo(1f, animationSpec = tween(620, easing = FastOutSlowInEasing))
                                }
                            }
                            val sp = shatterProgress.value
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        if (isRowShattering) {
                                            val vib = sin(sp * 36f) * (1f - sp) * 7f
                                            translationX = vib
                                        }
                                    }
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            if (isRowShattering) {
                                                listOf(Color(0xFF7F1D1D), MoltenAmber.copy(alpha = 0.7f), Color(0xFF7F1D1D))
                                            } else {
                                                listOf(Color(0xFF280B10), Color(0xFF3E1810), Color(0xFF280B10))
                                            }
                                        )
                                    )
                                    .border(
                                        width = if (isRowShattering) 2.dp else 1.dp,
                                        color = if (isRowShattering) ChampagneGoldLight else AntiqueBronze.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(8.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp)
                                        .graphicsLayer {
                                            alpha = if (isRowShattering) (1f - sp * 1.15f).coerceIn(0f, 1f) else 1f
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.prop_magma_padlock),
                                        contentDescription = "Obsidian Chain Padlock",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .graphicsLayer {
                                                if (isRowShattering) {
                                                    rotationZ = sin(sp * 42f) * 22f
                                                    scaleX = 1f + sp * 0.45f
                                                    scaleY = 1f + sp * 0.45f
                                                }
                                            },
                                    )
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text(
                                        text = if (isRowShattering) {
                                            "★ SHATTERING ROW ${displayRow + 1} CHAINS! ★"
                                        } else {
                                            "ROW ${displayRow + 1} LOCKED • NEED $remaining MORE ORB${if (remaining == 1) "" else "S"} ($needOrbs TOTAL)"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 0.5.sp,
                                        ),
                                        color = ChampagneGoldLight,
                                        maxLines = 1,
                                    )
                                }

                                // Padlock Chain Shatter Shards + Molten Fire Curtain Sweep!
                                if (isRowShattering) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val cx = size.width * 0.5f
                                        val cy = size.height * 0.5f
                                        val sweepW = size.width * sp
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                listOf(Color.Transparent, MoltenAmber.copy(alpha = 0.8f * (1f - sp)), ChampagneGoldLight.copy(alpha = 0.9f * (1f - sp)), MoltenAmber.copy(alpha = 0.8f * (1f - sp)), Color.Transparent),
                                                startX = cx - sweepW * 0.5f,
                                                endX = cx + sweepW * 0.5f,
                                            ),
                                            topLeft = Offset(cx - sweepW * 0.5f, 0f),
                                            size = Size(sweepW, size.height),
                                        )
                                        for (s in 0 until 12) {
                                            val ang = (s * 30.0 + 12.0) * PI / 180.0
                                            val dist = size.width * 0.35f * sp
                                            val sx = cx + cos(ang).toFloat() * dist
                                            val sy = cy + sin(ang).toFloat() * (size.height * 0.85f * sp)
                                            val shardAlpha = (1f - sp).coerceIn(0f, 1f)
                                            rotate(degrees = s * 35f + sp * 240f, pivot = Offset(sx, sy)) {
                                                drawRect(
                                                    color = (if (s % 2 == 0) ChampagneGoldLight else MoltenAmber).copy(alpha = shardAlpha),
                                                    topLeft = Offset(sx - 4.dp.toPx(), sy - 2.dp.toPx()),
                                                    size = Size(8.dp.toPx(), 4.dp.toPx()),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(if (isCompactGrid) 3.dp else 5.dp),
                            ) {
                                for (c in 0 until 5) {
                                    val idx = displayRow * 5 + c
                                    val orb = state.lockedOrbs[idx]
                                    val isFinalChaseSpot = state.isLastSpotGrandChase && orb == null
                                    val isCollectorFlash = state.collectorFlashIndex == idx
                                    val isPowerSource = state.activePowerFxSourceIndex == idx
                                    val isPowerTarget = idx in state.activePowerFxTargetIndices
                                    val orbPopScale by animateFloatAsState(
                                        targetValue = if (isPowerTarget || isCollectorFlash || isPowerSource) 1.11f else 1f,
                                        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
                                        label = "orb_pop_$idx",
                                    )

                                    val isCellSpinning = state.isRespinning && c >= state.stoppedColumnsCount && orb == null
                                    val isLastLifeColGlow = state.anticipatingLastLife && isCellSpinning && c >= 3
                                    val boostDeltaLabel = state.recentBoostDeltas[idx]

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .graphicsLayer {
                                                scaleX = orbPopScale
                                                scaleY = orbPopScale
                                            }
                                            .clip(RoundedCornerShape(if (isCompactGrid) 7.dp else 10.dp))
                                            .background(
                                                when {
                                                    isFinalChaseSpot -> RubyGlow.copy(alpha = 0.16f + chasePulse * 0.28f)
                                                    isLastLifeColGlow -> Color(0xFF4F120A).copy(alpha = 0.55f + chasePulse * 0.35f)
                                                    orb == null -> VelvetAbyss.copy(alpha = 0.78f)
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .border(
                                                width = if (isFinalChaseSpot || isLastLifeColGlow || isCollectorFlash || isPowerSource || isPowerTarget) 2.2.dp else 1.dp,
                                                color = when {
                                                    isFinalChaseSpot -> RubyGlow.copy(alpha = 0.55f + chasePulse * 0.45f)
                                                    isLastLifeColGlow -> MoltenAmber.copy(alpha = 0.65f + chasePulse * 0.35f)
                                                    isPowerSource -> EmeraldWin
                                                    isPowerTarget -> SapphireLightning
                                                    isCollectorFlash -> ChampagneGoldLight
                                                    orb == null -> AntiqueBronze.copy(alpha = 0.45f)
                                                    else -> ChampagneGold
                                                },
                                                shape = RoundedCornerShape(if (isCompactGrid) 7.dp else 10.dp),
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (orb != null) {
                                            SlotSymbolTile(
                                                cell = orb,
                                                compact = isCompactGrid,
                                                isWinning = isCollectorFlash || isPowerSource || isPowerTarget,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            if (boostDeltaLabel != null) {
                                                Text(
                                                    text = boostDeltaLabel,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontSize = if (isCompactGrid) 8.sp else 9.5.sp,
                                                        fontWeight = FontWeight.Black,
                                                    ),
                                                    color = VelvetAbyss,
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(2.dp)
                                                        .clip(RoundedCornerShape(5.dp))
                                                        .background(EmeraldWin)
                                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                                )
                                            }
                                        } else if (isCellSpinning) {
                                            HoldAndSpinCellReel(
                                                cellIndex = idx,
                                                compact = isCompactGrid,
                                                isAnticipating = isLastLifeColGlow || isFinalChaseSpot,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        } else if (isFinalChaseSpot) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                val center = Offset(size.width / 2f, size.height / 2f)
                                                drawCircle(
                                                    color = ChampagneGoldLight.copy(alpha = (1f - chasePulse) * 0.85f),
                                                    radius = size.minDimension * (0.28f + chasePulse * 0.34f),
                                                    center = center,
                                                    style = Stroke(width = 2.dp.toPx()),
                                                )
                                            }
                                            Text(
                                                text = "GRAND?",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontSize = if (isCompactGrid) 8.sp else 9.5.sp,
                                                    fontWeight = FontWeight.Black,
                                                ),
                                                color = ChampagneGoldLight,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Energy Siphon / Power Orb Beams Canvas (supports Collector, Double Booster, & Payer!)
                val fxSourceIdx = state.activePowerFxSourceIndex ?: state.collectorFlashIndex
                if (fxSourceIdx != null) {
                    val beamProgress = powerFxAnim.value
                    val beamColor = when (state.activePowerFxType) {
                        DragonPowerOrbType.DOUBLE_BOOSTER -> EmeraldWin
                        DragonPowerOrbType.PAYER -> SapphireLightning
                        DragonPowerOrbType.EXTRA_SPIN_HEART -> RubyGlow
                        else -> ChampagneGoldLight
                    }
                    val outwardFromSource = state.activePowerFxType == DragonPowerOrbType.DOUBLE_BOOSTER ||
                        state.activePowerFxType == DragonPowerOrbType.PAYER
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val colW = size.width / 5f
                        val rowH = size.height / totalGridRows.toFloat()
                        fun cellCenter(idx: Int): Offset {
                            val c = idx % 5
                            val r = idx / 5
                            val visualRow = (totalGridRows - 1) - r
                            return Offset(colW * (c + 0.5f), rowH * (visualRow + 0.5f))
                        }

                        val sourceCenter = cellCenter(fxSourceIdx)
                        val targetKeys = if (state.activePowerFxTargetIndices.isNotEmpty()) {
                            state.activePowerFxTargetIndices
                        } else {
                            state.lockedOrbs.keys
                        }

                        targetKeys.forEach { otherIdx ->
                            if (otherIdx != fxSourceIdx) {
                                val otherCenter = cellCenter(otherIdx)
                                val start = if (outwardFromSource) sourceCenter else otherCenter
                                val end = if (outwardFromSource) otherCenter else sourceCenter
                                val headX = start.x + (end.x - start.x) * beamProgress
                                val headY = start.y + (end.y - start.y) * beamProgress
                                val beamAlpha = (1f - beamProgress * 0.6f).coerceIn(0f, 1f)

                                drawLine(
                                    brush = Brush.linearGradient(
                                        listOf(beamColor.copy(alpha = 0.25f), Color.White.copy(alpha = beamAlpha)),
                                        start = start,
                                        end = Offset(headX, headY),
                                    ),
                                    start = start,
                                    end = Offset(headX, headY),
                                    strokeWidth = 3.2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                                drawCircle(
                                    color = beamColor.copy(alpha = beamAlpha),
                                    radius = 4.dp.toPx(),
                                    center = Offset(headX, headY),
                                )
                            }
                        }

                        val waveAlpha = (1f - beamProgress).coerceIn(0f, 1f)
                        drawCircle(
                            color = beamColor.copy(alpha = waveAlpha),
                            radius = (colW * 0.32f) + beamProgress * colW * 1.15f,
                            center = sourceCenter,
                            style = Stroke(width = 3.8.dp.toPx()),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive Manual RESPIN + AUTO Toggle Deck
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        if (state.isRespinning) onTapSpeedUp() else onManualRespin()
                    },
                    enabled = state.manualWaitForRespin || state.isRespinning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isLastSpotGrandChase) RubyGlow else ChampagneGold,
                        contentColor = if (state.isLastSpotGrandChase) Color.White else VelvetAbyss,
                        disabledContainerColor = ChampagneGoldDeep.copy(alpha = 0.45f),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.55f)
                        .height(50.dp)
                        .testTag("dragon_manual_respin_button"),
                ) {
                    Text(
                        text = when {
                            state.isRespinning -> "SPINNING... (TAP SPEED UP)"
                            state.respinsLeft > 0 -> "RESPIN (${state.respinsLeft} LEFT)"
                            else -> "FINISHING VAULT..."
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp,
                        ),
                        maxLines = 1,
                    )
                }

                OutlinedButton(
                    onClick = onToggleAutoRespin,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.85f)
                        .height(50.dp)
                        .testTag("dragon_auto_respin_toggle"),
                ) {
                    Text(
                        text = if (state.autoRespinEnabled) "AUTO ON" else "AUTO",
                        color = if (state.autoRespinEnabled) EmeraldWin else ChampagneGoldLight,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                    )
                }
            }
        }
    }
}



@Composable
fun PaytableModalSheet(
    machine: SlotMachineType,
    betCents: Long,
    onDismiss: () -> Unit,
) {
    val symbols = machine.allSymbols().reversed()
    val isZeus = machine == SlotMachineType.ZEUS_CASCADES

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = 0.88f))
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .clip(RoundedCornerShape(20.dp))
                .background(VelvetBurgundy)
                .border(1.5.dp, ChampagneGold, RoundedCornerShape(20.dp))
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(machine.title, style = MaterialTheme.typography.headlineMedium, color = ChampagneGoldLight)
                    Text(
                        text = "${machine.payStyleLabel} • Volatility ${machine.volatilityRating}/5 • Bet ${CurrencyFormatter.formatDollars(betCents)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmSilverText,
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_paytable_button")) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Paytable", tint = IvoryText)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ChampagneGoldDeep.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    Text("Themed Cabinet Icons", style = MaterialTheme.typography.titleSmall, color = ChampagneGoldLight)
                }
                items(symbols.chunked(2)) { rowPair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowPair.forEach { sym ->
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ObsidianFelt)
                                    .border(1.dp, AntiqueBronze.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = sym.iconResId),
                                    contentDescription = sym.shortLabel,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(40.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sym.shortLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ChampagneGoldLight,
                                        maxLines = 1,
                                    )
                                    if (sym.pay3 > 0.0) {
                                        val topPay = (betCents * sym.pay5).roundToLong()
                                        val minPay = (betCents * sym.pay3).roundToLong()
                                        Text(
                                            text = if (isZeus) {
                                                "8+ ${CurrencyFormatter.formatCompactDollars(minPay)} • 12+ ${CurrencyFormatter.formatCompactDollars(topPay)}"
                                            } else {
                                                "3× ${CurrencyFormatter.formatCompactDollars(minPay)} • 5× ${CurrencyFormatter.formatCompactDollars(topPay)}"
                                            },
                                            style = TabularMoneyStyle.copy(fontSize = 10.sp),
                                            color = EmeraldWin,
                                        )
                                    } else {
                                        Text(
                                            text = "BONUS TRIGGER",
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                                            color = MoltenAmber,
                                        )
                                    }
                                }
                            }
                        }
                        if (rowPair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Cabinet Mechanics", style = MaterialTheme.typography.titleSmall, color = ChampagneGoldLight)
                }
                items(machine.rulesBullets) { bullet ->
                    Text(
                        text = "• $bullet",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText,
                    )
                }
                item {
                    Text(
                        text = "Virtual credits only • Authentic Vegas-style high-volatility RNG.",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmSilverText,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun CashierVaultSheet(
    state: LobbyUiState,
    onClaimRefill: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = 0.90f))
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(VelvetBurgundy, VelvetCrimsonDeep)))
                .border(1.5.dp, ChampagneGold, RoundedCornerShape(22.dp))
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Cashier & VIP Vault", style = MaterialTheme.typography.headlineLarge, color = ChampagneGoldLight)
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_vault_button")) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Cashier", tint = IvoryText)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // VIP Players' Club Tier Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianFelt)
                    .border(1.dp, ChampagneGold.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Star, contentDescription = "VIP Tier", tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Text(state.vipTier.displayName, style = MaterialTheme.typography.titleMedium, color = ChampagneGoldLight)
                    }
                    Text(
                        text = "${state.wallet.vipCompPoints} COMP PTS",
                        style = TabularMoneyStyle.copy(fontSize = 12.sp),
                        color = WarmSilverText,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { state.vipProgressFraction },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                    color = ChampagneGold,
                    trackColor = VelvetBurgundyElevated,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = state.nextVipTier?.let {
                        "Next: ${it.displayName} (${it.minPoints} pts) — ${it.perkSummary}"
                    } ?: "Maximum Noir Velvet VIP Tier Unlocked!",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSilverText,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Courtesy House Refill Button (Active when balance < $0.50)
            Button(
                onClick = onClaimRefill,
                enabled = state.canClaimCourtesyRefill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldWin,
                    contentColor = VelvetAbyss,
                    disabledContainerColor = VelvetBurgundyElevated,
                    disabledContentColor = WarmSilverText,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("courtesy_refill_button"),
            ) {
                Text(
                    text = if (state.canClaimCourtesyRefill) {
                        "Claim $250.00 Courtesy House Refill"
                    } else {
                        "Courtesy Refill available when balance < $0.50"
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Lifetime Cabinet Performance", style = MaterialTheme.typography.titleSmall, color = ChampagneGoldLight)
            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(SlotMachineType.entries) { machine ->
                    val stats: MachineStatsEntity? = state.machineStats[machine.id]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianFelt.copy(alpha = 0.85f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(machine.title, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                            Text(
                                text = "${stats?.totalSpins ?: 0} spins • ${stats?.bonusTriggersCount ?: 0} bonuses",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmSilverText,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Best ${CurrencyFormatter.formatDollars(stats?.biggestWinCents ?: 0L)}",
                                style = TabularMoneyStyle.copy(fontSize = 12.sp),
                                color = EmeraldWin,
                            )
                            Text(
                                text = "Wagered ${CurrencyFormatter.formatCompactDollars(stats?.totalWageredCents ?: 0L)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmSilverText,
                            )
                        }
                    }
                }

                if (state.recentNotableSpins.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Recent Notable Hits", style = MaterialTheme.typography.titleSmall, color = ChampagneGoldLight)
                    }
                    items(state.recentNotableSpins.take(10)) { rec: SpinRecordEntity ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(VelvetBurgundyElevated.copy(alpha = 0.55f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.machineTitle, style = MaterialTheme.typography.labelLarge, color = IvoryText)
                                Text("${rec.bonusLabel} • Bet ${CurrencyFormatter.formatDollars(rec.betCents)}", style = MaterialTheme.typography.labelMedium, color = WarmSilverText)
                            }
                            Text(
                                text = "+${CurrencyFormatter.formatDollars(rec.winCents)}",
                                style = TabularMoneyStyle.copy(fontSize = 13.sp),
                                color = ChampagneGoldLight,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Genuine Per-Cell Vertically Rolling Icon Reel for Obsidian Magma Core Hold & Spin!
 * Replaces abstract blur lines with crisp, recognizable Magma Orbs, Geodes, Obsidian Gems,
 * and Golden Collectors smoothly gliding downward through every open cavern slot.
 */
@Composable
private fun HoldAndSpinCellReel(
    cellIndex: Int,
    compact: Boolean,
    isAnticipating: Boolean,
    modifier: Modifier = Modifier,
) {
    val reelIcons = remember(cellIndex) {
        val pool = listOf(
            R.drawable.sym_magma_orb,
            R.drawable.sym_magma_basalt,
            R.drawable.sym_magma_geode,
            R.drawable.sym_magma_obsidian,
            R.drawable.sym_magma_collector,
            R.drawable.sym_magma_sulfur,
            R.drawable.sym_magma_orb,
            R.drawable.sym_magma_crown,
        )
        val shift = (cellIndex * 3) % pool.size
        List(pool.size) { i -> pool[(i + shift) % pool.size] }
    }

    var rowOffset by remember(cellIndex) { mutableFloatStateOf((cellIndex * 0.37f) % 1f) }
    LaunchedEffect(cellIndex, isAnticipating) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val speed = if (isAnticipating) 11.5f else 8.8f
                    rowOffset += dtSec * speed
                }
                lastNanos = frameNanos
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier.clipToBounds(),
    ) {
        val density = LocalDensity.current
        val hPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val baseIdx = floor(rowOffset).toInt()
        val frac = rowOffset - baseIdx

        for (slot in -1..1) {
            val iconIdx = ((slot - baseIdx) % reelIcons.size + reelIcons.size) % reelIcons.size
            val yPx = ((slot + frac) * hPx).roundToInt()
            val iconRes = reelIcons[iconIdx]
            val isOrbIcon = iconRes == R.drawable.sym_magma_orb || iconRes == R.drawable.sym_magma_collector
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(0, yPx) }
                    .padding(if (compact) 3.dp else 5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = if (isOrbIcon) 0.96f else 0.72f
                        },
                )
            }
        }

        // Subtle curved cylinder top/bottom shading inside each miniature reel window
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            VelvetAbyss.copy(alpha = 0.52f),
                            Color.Transparent,
                            Color.Transparent,
                            VelvetAbyss.copy(alpha = 0.52f),
                        )
                    )
                )
        )
    }
}

/**
 * Smooth Vertically Rolling Prize Medallion Drum inside Sunken Coral Kingdom Pearl Vaults!
 * Replaces rapidly flickering text with a readable mechanical prize drum window.
 */
@Composable
private fun RollingVaultPrizeDrum(
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val drumItems = remember {
        listOf(
            "2× VAULT" to EmeraldWin,
            "MAJOR?" to ChampagneGoldLight,
            "15× BET" to IvoryText,
            "PICK!" to RubyGlow,
            "GRAND?" to ChampagneGoldLight,
            "5× VAULT" to Color(0xFF2DD4BF),
        )
    }
    var drumOffset by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    drumOffset += dtSec * 6.4f
                }
                lastNanos = frameNanos
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .clipToBounds()
            .background(Color(0xFF072B38)),
    ) {
        val density = LocalDensity.current
        val hPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val baseIdx = floor(drumOffset).toInt()
        val frac = drumOffset - baseIdx

        for (slot in -1..1) {
            val itemIdx = ((slot - baseIdx) % drumItems.size + drumItems.size) % drumItems.size
            val yPx = ((slot + frac) * hPx).roundToInt()
            val (label, color) = drumItems[itemIdx]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(0, yPx) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = if (compact) 8.5.sp else 10.5.sp,
                        fontWeight = FontWeight.Black,
                    ),
                    color = color,
                    maxLines = 1,
                )
            }
        }

        // Mechanical drum window depth vignette + center indicator lines
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            VelvetAbyss.copy(alpha = 0.72f),
                            Color.Transparent,
                            VelvetAbyss.copy(alpha = 0.72f),
                        )
                    )
                )
        )
    }
}

