package com.example.ui.components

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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurrencyFormatter
import com.example.domain.BonusBuyOption
import com.example.domain.Denomination
import com.example.domain.DragonPotType
import com.example.domain.EnvelopePickSlot
import com.example.domain.FreeSpinsVolatilityOption
import com.example.domain.JackpotPickCoin
import com.example.domain.JackpotTier
import com.example.ui.EnvelopePickState
import com.example.ui.JackpotPickState
import com.example.ui.VolatilityPickerState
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

/**
 * Triple Metamorphic Dragon Pots bar mounted above the Dragon Fire cabinet reels.
 * Pots visibly swell and shimmer as ember fireballs accumulate across spins!
 */
@Composable
fun DragonTriplePotsBar(
    potLevels: Map<DragonPotType, Int>,
    pulsingPots: Set<DragonPotType>,
    onTapCauldron: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "triple_pots")
    val shimmer by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pot_shimmer",
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val potMeta = listOf(
            Triple(DragonPotType.CRIMSON_EXPAND, R.drawable.prop_magma_cauldron_crimson, Color(0xFFFF6B1A)),
            Triple(DragonPotType.JADE_POWER_ORBS, R.drawable.prop_magma_cauldron_emerald, EmeraldWin),
            Triple(DragonPotType.GOLD_JACKPOT_PICK, R.drawable.prop_magma_cauldron_gold, ChampagneGoldLight),
        )
        potMeta.forEach { (pot, resId, accent) ->
            val level = (potLevels[pot] ?: 1).coerceIn(1, 5)
            val isPulsing = pot in pulsingPots
            val targetScale = 0.88f + level * 0.05f + (if (isPulsing) 0.14f else 0f)
            val animScale by animateFloatAsState(
                targetValue = targetScale,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "pot_scale_${pot.name}",
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(listOf(VelvetBurgundyElevated, ObsidianFelt)))
                    .border(
                        width = if (isPulsing || level >= 4) 1.5.dp else 1.dp,
                        color = accent.copy(alpha = if (isPulsing) 1f else 0.45f + shimmer * 0.3f),
                        shape = RoundedCornerShape(12.dp),
                    )
                    .clickable { onTapCauldron() }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("magma_cauldron_${pot.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(accent.copy(alpha = (0.25f + level * 0.09f) * (0.7f + shimmer * 0.3f)), Color.Transparent)
                            ),
                            radius = size.minDimension * 0.65f,
                        )
                    }
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = pot.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(32.dp)
                            .graphicsLayer {
                                scaleX = animScale
                                scaleY = animScale
                                rotationZ = if (isPulsing) (shimmer - 0.5f) * 10f else 0f
                            },
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pot.shortTitle,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Black),
                        color = accent,
                        maxLines = 1,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(5) { pip ->
                            Box(
                                modifier = Modifier
                                    .size(width = 7.dp, height = 3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (pip < level) accent else VelvetAbyss),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Persistent Global Multiplier Pedestal rendered above the 6x5 Zeus cabinet during Olympus Free Spins!
 */
@Composable
fun ZeusGlobalMultiplierPedestal(
    freeSpinsLeft: Int,
    persistentMultiplier: Int,
    accumulatedBonusCents: Long,
    isPulsingStrike: Boolean,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (isPulsingStrike) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "zeus_pedestal_pop",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF141138), Color(0xFF2B1B5E), Color(0xFF141138))))
            .border(
                width = if (isPulsingStrike) 2.5.dp else 1.5.dp,
                color = if (isPulsingStrike) ChampagneGoldLight else Color(0xFFC084FC),
                shape = RoundedCornerShape(14.dp),
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = "MOONLIT FREE SPINS",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Black),
                color = Color(0xFFC084FC),
            )
            Text(
                text = "$freeSpinsLeft LEFT • ${CurrencyFormatter.formatCompactDollars(accumulatedBonusCents)}",
                style = TabularMoneyStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                color = IvoryText,
            )
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(VelvetAbyss.copy(alpha = 0.78f))
                .border(1.5.dp, ChampagneGoldLight, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(Icons.Filled.Bolt, contentDescription = "Global Multiplier", tint = ChampagneGoldLight, modifier = Modifier.size(18.dp))
            Text(
                text = "TOTAL ${persistentMultiplier}×",
                style = TabularMoneyStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.Black),
                color = ChampagneGoldLight,
            )
        }
    }
}

/**
 * Interactive 12-Envelope Imperial Pick Bonus:
 * Tap 3 golden VIP envelopes to unlock up to 3 active Wheel Pointers, 2x-5x Wheel Multipliers,
 * and boosted Inner Diamond Wheel upgrade wedges!
 */
@Composable
fun ImperialEnvelopePickOverlay(
    state: EnvelopePickState,
    onPickEnvelope: (Int) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = 0.94f))
            .padding(14.dp)
            .testTag("imperial_envelope_pick_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        VegasGodRaysCanvas(
            primaryColor = ChampagneGold,
            secondaryColor = RubyGlow,
            alpha = 0.20f,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF4F0E22), VelvetBurgundy, VelvetCrimsonDeep)))
                .border(2.dp, ChampagneGoldLight, RoundedCornerShape(24.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 3-Step Gala Progression Stepper
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val activeStep = if (state.picksRemaining > 0) 0 else 1
                listOf("1 MASK PICK", "2 CLOCK WHEEL", "3 SPINS / WIN").forEachIndexed { idx, stepLabel ->
                    val isCurrent = idx == activeStep
                    val isDone = idx < activeStep
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when {
                                    isCurrent -> ChampagneGoldLight.copy(alpha = 0.22f)
                                    isDone -> EmeraldWin.copy(alpha = 0.2f)
                                    else -> ObsidianFelt.copy(alpha = 0.7f)
                                }
                            )
                            .border(
                                width = if (isCurrent) 1.2.dp else 0.8.dp,
                                color = when {
                                    isCurrent -> ChampagneGoldLight
                                    isDone -> EmeraldWin
                                    else -> ChampagneGoldDeep.copy(alpha = 0.5f)
                                },
                                shape = RoundedCornerShape(8.dp),
                            )
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stepLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 8.5.sp,
                                fontWeight = if (isCurrent) FontWeight.Black else FontWeight.SemiBold,
                            ),
                            color = if (isCurrent) ChampagneGoldLight else if (isDone) EmeraldWin else WarmSilverText,
                            maxLines = 1,
                        )
                    }
                }
            }

            Text(
                text = "VELVET MASK PICK",
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGoldLight,
            )
            Text(
                text = if (state.picksRemaining > 0) {
                    "TAP ${state.picksRemaining} VELVET MASK${if (state.picksRemaining == 1) "" else "S"} TO ARM THE CLOCKTOWER WHEEL!"
                } else {
                    "MASKS ARMED • LAUNCHING CLOCKTOWER WHEEL!"
                },
                style = MaterialTheme.typography.labelLarge,
                color = IvoryText,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Active Loaded Modifiers Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ModifierPill(
                    label = "POINTERS",
                    value = "${state.activePointers} / 3",
                    accent = RubyGlow,
                    modifier = Modifier.weight(1f),
                )
                ModifierPill(
                    label = "CLOCK MULT",
                    value = "${state.wheelMultiplier}×",
                    accent = EmeraldWin,
                    modifier = Modifier.weight(1f),
                )
                ModifierPill(
                    label = "PALAZZO ↑",
                    value = "+${state.upgradeBoostCount}",
                    accent = ChampagneGoldLight,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4x3 Interactive Sealed Envelopes Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.envelopes.chunked(4).forEach { rowSlots ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowSlots.forEach { slot ->
                            EnvelopeTile(
                                slot = slot,
                                enabled = !slot.isOpened && state.picksRemaining > 0,
                                onClick = { onPickEnvelope(slot.index) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnvelopeTile(
    slot: EnvelopePickSlot,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val flipRot by animateFloatAsState(
        targetValue = if (slot.isOpened) 180f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "env_flip_${slot.index}",
    )
    val accent = Color(slot.reward.accentHex)

    Box(
        modifier = modifier
            .aspectRatio(1.08f)
            .graphicsLayer {
                rotationY = flipRot
                cameraDistance = 14f * density
            }
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (flipRot > 90f) {
                    Brush.verticalGradient(listOf(Color(0xFF280B18), ObsidianFelt))
                } else {
                    Brush.verticalGradient(listOf(VelvetBurgundyElevated, VelvetCrimsonDeep))
                }
            )
            .border(
                width = if (flipRot > 90f) 2.dp else 1.5.dp,
                color = if (flipRot > 90f) accent else ChampagneGold,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(enabled = enabled) { onClick() }
            .testTag("envelope_tile_${slot.index}"),
        contentAlignment = Alignment.Center,
    ) {
        if (flipRot <= 90f) {
            Image(
                painter = painterResource(id = R.drawable.prop_masq_mask),
                contentDescription = "Sealed Velvet Masquerade Invitation",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(4.dp),
            )
        } else {
            Column(
                modifier = Modifier
                    .graphicsLayer { rotationY = 180f }
                    .padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = slot.reward.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
                    color = accent,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
            }
        }
    }
}

/**
 * Interactive 12-Coin Match-3 Gold Coin Jackpot Pick Mini-Game!
 * Tap coins to flip in 3D; when any Jackpot tier reaches 2-of-3, remaining coins tremble with golden tension!
 */
@Composable
fun MatchThreeJackpotPickOverlay(
    state: JackpotPickState,
    denom: Denomination,
    majorPoolCents: Long,
    grandPoolCents: Long,
    onFlipCoin: (Int) -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "jackpot_pick_tension")
    val wobble by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(95, easing = LinearEasing), RepeatMode.Reverse),
        label = "coin_wobble",
    )
    val hasTension = state.tensionTiers.isNotEmpty() && state.wonTier == null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = 0.94f))
            .padding(14.dp)
            .testTag("jackpot_pick_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        VegasGodRaysCanvas(
            primaryColor = if (hasTension) RubyGlow else ChampagneGold,
            secondaryColor = ChampagneGoldLight,
            alpha = if (hasTension) 0.28f else 0.16f,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF4D0D1A), VelvetBurgundy, VelvetCrimsonDeep)))
                .border(2.5.dp, if (hasTension) RubyGlow else ChampagneGoldLight, RoundedCornerShape(24.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "MOLTEN GOLD JACKPOT VAULT",
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGoldLight,
            )
            Text(
                text = when {
                    state.wonTier != null -> "MATCHED 3× ${state.wonTier.label} JACKPOT!"
                    hasTension -> "ONE MORE FOR ${state.tensionTiers.maxByOrNull { it.ordinal }?.label} JACKPOT!"
                    else -> "TAP GOLD COINS • MATCH 3 TO WIN A JACKPOT!"
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (hasTension || state.wonTier != null) RubyGlow else IvoryText,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 4 Jackpot Tier Progress Trackers (3 Pips each!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val tierSpecs = listOf(
                    Triple(JackpotTier.GRAND, grandPoolCents, RubyGlow),
                    Triple(JackpotTier.MAJOR, majorPoolCents, ChampagneGoldLight),
                    Triple(JackpotTier.MINOR, denom.minorCents, Color(0xFFC084FC)),
                    Triple(JackpotTier.MINI, denom.miniCents, SapphireLightning),
                )
                tierSpecs.forEach { (tier, cents, color) ->
                    val count = state.tierCounts[tier] ?: 0
                    val isHot = tier in state.tensionTiers || state.wonTier == tier
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isHot) color.copy(alpha = 0.22f) else ObsidianFelt)
                            .border(if (isHot) 1.5.dp else 1.dp, color.copy(alpha = if (isHot) 1f else 0.55f), RoundedCornerShape(10.dp))
                            .padding(vertical = 5.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(tier.label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Black), color = color)
                        Text(
                            text = CurrencyFormatter.formatCompactDollars(cents),
                            style = TabularMoneyStyle.copy(fontSize = 10.sp),
                            color = IvoryText,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(3) { pip ->
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (pip < count) color else VelvetAbyss)
                                        .border(0.7.dp, color.copy(alpha = 0.7f), CircleShape),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4x3 Gold Coins Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.coins.chunked(4).forEach { rowCoins ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowCoins.forEach { coin ->
                            JackpotCoinTile(
                                coin = coin,
                                enabled = !coin.isFlipped && state.wonTier == null,
                                wobble = if (!coin.isFlipped && hasTension) wobble else 0f,
                                onClick = { onFlipCoin(coin.index) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JackpotCoinTile(
    coin: JackpotPickCoin,
    enabled: Boolean,
    wobble: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val flipRot by animateFloatAsState(
        targetValue = if (coin.isFlipped) 180f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "coin_flip_${coin.index}",
    )
    val tierColor = when {
        coin.isWildCrown -> EmeraldWin
        coin.tier == JackpotTier.GRAND -> RubyGlow
        coin.tier == JackpotTier.MAJOR -> ChampagneGoldLight
        coin.tier == JackpotTier.MINOR -> Color(0xFFC084FC)
        else -> SapphireLightning
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                rotationY = flipRot
                rotationZ = wobble * 4.5f
                cameraDistance = 14f * density
            }
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (flipRot > 90f) {
                    Brush.radialGradient(listOf(tierColor.copy(alpha = 0.35f), ObsidianFelt))
                } else {
                    Brush.verticalGradient(listOf(VelvetBurgundyElevated, ObsidianFelt))
                }
            )
            .border(
                width = if (flipRot > 90f) 2.dp else 1.5.dp,
                color = if (flipRot > 90f) tierColor else ChampagneGoldDeep,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(enabled = enabled) { onClick() }
            .testTag("jackpot_coin_${coin.index}"),
        contentAlignment = Alignment.Center,
    ) {
        if (flipRot <= 90f) {
            Image(
                painter = painterResource(id = R.drawable.prop_masq_coin),
                contentDescription = "Gilded Medallion Jackpot Coin",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(4.dp),
            )
        } else {
            Column(
                modifier = Modifier
                    .graphicsLayer { rotationY = 180f }
                    .padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = tierColor,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = if (coin.isWildCrown) "WILD\nALL" else (coin.tier?.label ?: "MINI"),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
                    color = tierColor,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/**
 * Interactive Pre-Bonus Free Spins Volatility Picker (shared by Imperial & Zeus cabinets).
 */
@Composable
fun FreeSpinsVolatilityPickerOverlay(
    state: VolatilityPickerState,
    onSelectOption: (FreeSpinsVolatilityOption) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = 0.93f))
            .padding(14.dp)
            .testTag("volatility_picker_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        VegasGodRaysCanvas(
            primaryColor = ChampagneGold,
            secondaryColor = SapphireLightning,
            alpha = 0.22f,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF470E20), VelvetBurgundy, VelvetCrimsonDeep)))
                .border(2.dp, ChampagneGoldLight, RoundedCornerShape(24.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = state.title,
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGoldLight,
                textAlign = TextAlign.Center,
            )
            Text(
                text = state.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmSilverText,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(2.dp))

            state.options.forEach { option ->
                val accent = Color(option.accentHex)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(ObsidianFelt, Color(0xFF280B18), ObsidianFelt)))
                        .border(2.dp, accent, RoundedCornerShape(16.dp))
                        .clickable { onSelectOption(option) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("volatility_option_${option.id}"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = option.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = ChampagneGoldLight,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(accent.copy(alpha = 0.22f))
                                .border(1.dp, accent, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = option.badgeText,
                                style = TabularMoneyStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
                                color = accent,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = option.subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = IvoryText,
                    )
                }
            }
        }
    }
}

/**
 * Virtual-Credit Feature Buy Drawer — lets players jump straight into any cabinet's signature bonuses
 * using strictly their existing virtual credit balance (Google Play Creator Program compliant).
 */
@Composable
fun VirtualBonusBuySheet(
    machineTitle: String,
    options: List<BonusBuyOption>,
    betCents: Long,
    balanceCents: Long,
    onBuyOption: (BonusBuyOption) -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = 0.90f))
            .padding(14.dp)
            .testTag("bonus_buy_sheet"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(VelvetBurgundy, VelvetCrimsonDeep)))
                .border(2.dp, ChampagneGold, RoundedCornerShape(22.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = "Feature Buy", tint = ChampagneGoldLight)
                    Column {
                        Text("FEATURE BUY", style = MaterialTheme.typography.headlineMedium.copy(fontSize = 18.sp), color = ChampagneGoldLight)
                        Text(machineTitle, style = MaterialTheme.typography.labelMedium, color = WarmSilverText)
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp).testTag("close_bonus_buy_button")) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Feature Buy", tint = IvoryText)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianFelt)
                    .border(1.dp, AntiqueBronze, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "VIRTUAL CREDITS ONLY • Based on current ${CurrencyFormatter.formatDollars(betCents)} bet",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGoldLight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            options.forEach { option ->
                val costCents = betCents * option.costMultiplier
                val canAfford = balanceCents >= costCents
                val accent = Color(option.accentHex)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianFelt)
                        .border(1.5.dp, accent.copy(alpha = if (canAfford) 0.9f else 0.35f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text(
                                text = option.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = accent,
                            )
                            Text(
                                text = option.subtitle,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = IvoryText,
                            )
                        }
                        Button(
                            onClick = { onBuyOption(option) },
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = VelvetAbyss,
                                disabledContainerColor = VelvetBurgundyElevated,
                                disabledContentColor = WarmSilverText,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("buy_option_${option.id}"),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = CurrencyFormatter.formatCompactDollars(costCents),
                                    style = TabularMoneyStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Black),
                                )
                                Text(
                                    text = "${option.costMultiplier}× BET",
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModifierPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianFelt)
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            .padding(vertical = 5.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.sp), color = WarmSilverText)
        Text(value, style = TabularMoneyStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Black), color = accent)
    }
}
