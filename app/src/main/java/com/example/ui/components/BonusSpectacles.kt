package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurrencyFormatter
import com.example.domain.SlotCell
import com.example.domain.SlotSymbol
import com.example.domain.WinCelebrationTier
import com.example.domain.WolfWheelOutcome
import com.example.ui.BonusIntroState
import com.example.ui.WinCelebrationState
import com.example.ui.WolfFeatureFxState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldDeep
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MoltenAmber
import com.example.ui.theme.RubyGlow
import com.example.ui.theme.SapphireLightning
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.VelvetAbyss
import com.example.ui.theme.VelvetCrimsonDeep
import com.example.ui.theme.WarmSilverText
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Rotating Vegas theater spotlight god-rays canvas shared across high-excitement bonus overlays.
 */
@Composable
fun VegasGodRaysCanvas(
    primaryColor: Color,
    secondaryColor: Color,
    alpha: Float = 0.22f,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "vegas_god_rays")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "god_ray_angle",
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val rayRadius = size.maxDimension * 0.85f
        val beamCount = 12
        val beamStep = 360f / beamCount
        rotate(degrees = angle, pivot = center) {
            for (i in 0 until beamCount) {
                val startRad = (i * beamStep) * PI / 180.0
                val endRad = (i * beamStep + beamStep * 0.42f) * PI / 180.0
                val path = Path().apply {
                    moveTo(center.x, center.y)
                    lineTo(center.x + cos(startRad).toFloat() * rayRadius, center.y + sin(startRad).toFloat() * rayRadius)
                    lineTo(center.x + cos(endRad).toFloat() * rayRadius, center.y + sin(endRad).toFloat() * rayRadius)
                    close()
                }
                val color = if (i % 2 == 0) primaryColor else secondaryColor
                drawPath(
                    path = path,
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = alpha), Color.Transparent),
                        center = center,
                        radius = rayRadius,
                    ),
                )
            }
        }
    }
}

/**
 * Pre-Bonus Entry Rule Card & Stage Transition Splash:
 * - When `intro.awaitingUserStart` is true (initial bonus entry), displays the hero prop,
 *   goal badge, 3 crisp plain-English rules, and an accessible `START BONUS` CTA so players
 *   always know what the bonus is and how it pays before action begins.
 * - When `intro.awaitingUserStart` is false (mid-chain transitions), plays a brisk celebratory splash.
 */
@Composable
fun BonusIntroSplashOverlay(
    intro: BonusIntroState,
    onConfirmStart: () -> Unit = {},
) {
    val accent = Color(intro.accentColorHex)
    val slamScale = remember(intro) { Animatable(0.35f) }
    val ringExpand = remember(intro) { Animatable(0f) }

    LaunchedEffect(intro) {
        slamScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
        )
    }
    LaunchedEffect(intro) {
        ringExpand.animateTo(1f, animationSpec = tween(950, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = 0.88f))
            .clickable(enabled = intro.awaitingUserStart) { onConfirmStart() }
            .testTag("bonus_intro_splash"),
        contentAlignment = Alignment.Center,
    ) {
        VegasGodRaysCanvas(
            primaryColor = accent,
            secondaryColor = ChampagneGoldLight,
            alpha = 0.28f,
            modifier = Modifier.fillMaxSize(),
        )

        // Expanding golden trigger shockwave + orbiting sparks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val p = ringExpand.value
            val ringAlpha = (1f - p).coerceIn(0f, 1f)
            drawCircle(
                color = accent.copy(alpha = ringAlpha * 0.85f),
                radius = size.minDimension * (0.14f + p * 0.56f),
                center = center,
                style = Stroke(width = (6.dp.toPx() * ringAlpha).coerceAtLeast(1f)),
            )
            for (i in 0 until 16) {
                val a = (i * 22.5 + p * 45.0) * PI / 180.0
                val dist = size.minDimension * (0.18f + p * 0.42f)
                drawCircle(
                    color = (if (i % 2 == 0) ChampagneGoldLight else accent).copy(alpha = ringAlpha),
                    radius = (3.5f * (1f - p * 0.4f)).dp.toPx(),
                    center = Offset(center.x + cos(a).toFloat() * dist, center.y + sin(a).toFloat() * dist),
                )
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 410.dp)
                .fillMaxWidth(0.90f)
                .graphicsLayer {
                    scaleX = slamScale.value
                    scaleY = slamScale.value
                }
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF471024), VelvetCrimsonDeep)))
                .border(
                    width = 3.dp,
                    brush = Brush.linearGradient(listOf(ChampagneGoldLight, accent, ChampagneGoldLight)),
                    shape = RoundedCornerShape(26.dp),
                )
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = if (intro.goalBadge.isNotBlank()) "★ ${intro.goalBadge} ★" else "★ BONUS TRIGGERED ★",
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.6.sp, fontWeight = FontWeight.Black),
                color = accent,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier.size(if (intro.rules.isNotEmpty()) 104.dp else 134.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.55f), Color.Transparent)),
                        radius = size.minDimension * 0.58f,
                    )
                }
                Image(
                    painter = painterResource(id = intro.heroPropResId),
                    contentDescription = intro.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(if (intro.rules.isNotEmpty()) 96.dp else 126.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = intro.title,
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 24.sp),
                color = ChampagneGoldLight,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = intro.subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = IvoryText,
                textAlign = TextAlign.Center,
            )

            if (intro.rules.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(VelvetAbyss.copy(alpha = 0.72f))
                        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    intro.rules.forEachIndexed { idx, rule ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(18.dp)
                                    .clip(androidx.compose.foundation.shape.CircleShape)
                                    .background(accent.copy(alpha = 0.25f))
                                    .border(1.dp, accent, androidx.compose.foundation.shape.CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = TabularMoneyStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
                                    color = ChampagneGoldLight,
                                )
                            }
                            Text(
                                text = rule,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 16.sp),
                                color = IvoryText,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            if (intro.awaitingUserStart) {
                Spacer(modifier = Modifier.height(14.dp))
                androidx.compose.material3.Button(
                    onClick = onConfirmStart,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = VelvetAbyss,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .border(1.5.dp, ChampagneGoldLight, RoundedCornerShape(14.dp))
                        .testTag("start_bonus_button"),
                ) {
                    Text(
                        text = "START BONUS",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Dramatic Wolf Feature Wheel Reel-Takeover FX Overlay:
 * - BUZZSAW_SLICE: Twin spinning chrome saws slicing across the reels with blazing spark trails
 * - MEGA_HAT_3X3: Giant 3D Hard Hat slamming down with golden shockwave
 * - MANSION_FEATURE: Golden lightning transforming frames into opulent Brick Mansions
 */
@Composable
fun WolfFeatureReelFxOverlay(
    fx: WolfFeatureFxState,
) {
    val progress = remember(fx) { Animatable(0f) }
    val infinite = rememberInfiniteTransition(label = "wolf_fx_spin")
    val bladeAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(220, easing = LinearEasing), RepeatMode.Restart),
        label = "buzzsaw_spin",
    )

    LaunchedEffect(fx) {
        progress.animateTo(1f, animationSpec = tween(1180, easing = FastOutSlowInEasing))
    }

    val p = progress.value
    val accent = when (fx.outcome) {
        WolfWheelOutcome.BUZZSAW_SLICE, WolfWheelOutcome.SUPER_BUZZSAW -> MoltenAmber
        WolfWheelOutcome.MEGA_HAT_3X3, WolfWheelOutcome.SUPER_MEGA_HAT -> ChampagneGoldLight
        else -> RubyGlow
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = 0.80f))
            .testTag("wolf_feature_fx_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        VegasGodRaysCanvas(
            primaryColor = accent,
            secondaryColor = if (fx.outcome.isSuperExpanded) SapphireLightning else ChampagneGold,
            alpha = 0.28f,
            modifier = Modifier.fillMaxSize(),
        )

        when (fx.outcome) {
            WolfWheelOutcome.BUZZSAW_SLICE, WolfWheelOutcome.SUPER_BUZZSAW -> {
                // Bioluminescent turquoise-gold tidal wake ribbons across the viewport
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val xHead = size.width * (-0.15f + p * 1.35f)
                    listOf(0.35f, 0.50f, 0.65f).forEachIndexed { idx, yFrac ->
                        val y = size.height * yFrac
                        val xDir = if (idx % 2 == 0) xHead else size.width - xHead
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, Color(0xFF2DD4BF), Color.White, ChampagneGoldLight, Color.Transparent),
                                startX = (xDir - 220f).coerceAtLeast(0f),
                                endX = (xDir + 220f).coerceAtMost(size.width),
                            ),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = (if (fx.outcome.isSuperExpanded) 10 else 8).dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
                // Twin electric 3D Manta Rays gliding across opposite currents!
                Image(
                    painter = painterResource(id = R.drawable.sym_coral_manta),
                    contentDescription = "Electric Manta Ray",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(if (fx.outcome.isSuperExpanded) 136.dp else 120.dp)
                        .graphicsLayer {
                            translationX = (-380f + p * 760f)
                            translationY = -75f
                            rotationZ = sin(bladeAngle * PI / 180.0).toFloat() * 8f
                        },
                )
                Image(
                    painter = painterResource(id = R.drawable.sym_coral_manta),
                    contentDescription = "Electric Manta Ray",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(if (fx.outcome.isSuperExpanded) 136.dp else 120.dp)
                        .graphicsLayer {
                            translationX = (380f - p * 760f)
                            translationY = 75f
                            scaleX = -1f
                            rotationZ = -sin(bladeAngle * PI / 180.0).toFloat() * 8f
                        },
                )
            }

            WolfWheelOutcome.MEGA_HAT_3X3, WolfWheelOutcome.SUPER_MEGA_HAT -> {
                val slamScale = if (p < 0.35f) 2.2f - (p / 0.35f) * 1.15f else 1.05f + sin((p - 0.35f) * 12f) * 0.04f
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val waveAlpha = (1f - p).coerceIn(0f, 1f)
                    drawCircle(
                        color = ChampagneGoldLight.copy(alpha = waveAlpha),
                        radius = size.minDimension * (0.12f + p * 0.54f),
                        style = Stroke(width = 7.dp.toPx()),
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.sym_coral_pearl),
                    contentDescription = "Giant Pearl Shell",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(if (fx.outcome.isSuperExpanded) 205.dp else 185.dp)
                        .graphicsLayer {
                            scaleX = slamScale
                            scaleY = slamScale
                        },
                )
            }

            else -> {
                // MANSION_FEATURE / SUPER_MANSIONS: Golden Pearl Vaults surging into view!
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.graphicsLayer {
                        val s = (0.45f + p * 0.65f).coerceAtMost(1.12f)
                        scaleX = s
                        scaleY = s
                    },
                ) {
                    repeat(3) { idx ->
                        Image(
                            painter = painterResource(id = R.drawable.prop_coral_pearl_vault),
                            contentDescription = "Golden Pearl Vault Upgrade",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(if (idx == 1) 136.dp else 98.dp),
                        )
                    }
                }
            }
        }

        // Bold Feature Activation Banner Plaque
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 90.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(listOf(VelvetCrimsonDeep, Color(0xFF5D1322), VelvetCrimsonDeep)))
                .border(2.dp, accent, RoundedCornerShape(18.dp))
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = fx.outcome.label,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = ChampagneGoldLight,
            )
            Text(
                text = if (fx.outcome.isSuperExpanded) {
                    "5×6 SUPER REELS UNLOCKED — ENTERING 6 FREE SPINS!"
                } else {
                    "FRAMES UPGRADED — ENTERING 6 FREE SPINS!"
                },
                style = MaterialTheme.typography.labelMedium,
                color = IvoryText,
            )
        }
    }
}

/**
 * Zeus Live Lightning Bolt Multiplier Surge Overlay rendered right over the 6x5 reel cabinet!
 * Draws the 3D Zeus Thunder Fist at top-center shooting jagged sapphire-and-gold lightning bolts
 * straight into every LIGHTNING_ORB cell on the grid.
 */
@Composable
fun ZeusLightningSurgeOverlay(
    grid: List<SlotCell>,
    totalMultiplier: Int,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "zeus_lightning_surge")
    val flicker by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(110, easing = LinearEasing), RepeatMode.Reverse),
        label = "bolt_flicker",
    )
    val badgePop = remember(totalMultiplier) { Animatable(0.4f) }
    LaunchedEffect(totalMultiplier) {
        badgePop.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
        )
    }

    val orbIndices = remember(grid) {
        grid.withIndex()
            .filter { it.value.symbol == SlotSymbol.LIGHTNING_ORB }
            .map { it.index }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Branching sapphire & champagne-gold lightning bolts striking every orb cell!
        Canvas(modifier = Modifier.fillMaxSize()) {
            val origin = Offset(size.width * 0.5f, size.height * 0.14f)
            val colW = size.width / 6f
            val rowH = size.height / 5f

            // Ambient electric flash wash
            drawRect(
                color = SapphireLightning.copy(alpha = 0.08f + flicker * 0.10f),
            )

            orbIndices.forEachIndexed { i, idx ->
                val c = idx % 6
                val r = idx / 6
                val target = Offset(colW * (c + 0.5f), rowH * (r + 0.5f))
                val jitter = (if (flicker > 0.5f) 1f else -1f) * (10f + (i % 3) * 6f)

                val mid1 = Offset(
                    origin.x + (target.x - origin.x) * 0.34f + jitter,
                    origin.y + (target.y - origin.y) * 0.34f,
                )
                val mid2 = Offset(
                    origin.x + (target.x - origin.x) * 0.68f - jitter * 0.9f,
                    origin.y + (target.y - origin.y) * 0.68f,
                )
                val boltPath = Path().apply {
                    moveTo(origin.x, origin.y)
                    lineTo(mid1.x, mid1.y)
                    lineTo(mid2.x, mid2.y)
                    lineTo(target.x, target.y)
                }

                // Outer sapphire glow stroke
                drawPath(
                    path = boltPath,
                    color = SapphireLightning.copy(alpha = 0.55f + flicker * 0.35f),
                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                )
                // Inner white-hot gold lightning core
                drawPath(
                    path = boltPath,
                    color = if (flicker > 0.45f) Color.White else ChampagneGoldLight,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )

                // Impact shockwave ring around the struck Orb cell
                drawCircle(
                    color = ChampagneGoldLight.copy(alpha = 0.7f + flicker * 0.3f),
                    radius = colW * (0.42f + flicker * 0.14f),
                    center = target,
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
        }

        // Hovering 3D Zeus Thunder Fist + Blazing Multiplier Plaque
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 6.dp)
                .graphicsLayer {
                    scaleX = badgePop.value
                    scaleY = badgePop.value
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(id = R.drawable.prop_alchemy_chalice),
                contentDescription = "Alchemist Elixir Chalice",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(84.dp),
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF1D1248), Color(0xFFC084FC), Color(0xFF1D1248))))
                    .border(2.dp, ChampagneGoldLight, RoundedCornerShape(999.dp))
                    .padding(horizontal = 16.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "✦ ${totalMultiplier}× ELIXIR SURGE!",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp),
                    color = ChampagneGoldLight,
                )
            }
        }
    }
}

/**
 * Upgraded Tiered BIG / MEGA / SUPER MEGA / JACKPOT Celebration Overlay!
 * Features rotating theater god-rays, dual-layer gold coins + metallic Vegas confetti burst,
 * 3D glowing crown crest, and spring-slam tier escalation bounce whenever the win crosses
 * 15x -> 30x -> 60x live during count-up!
 */
@Composable
fun BigWinCelebrationOverlay(
    celebration: WinCelebrationState,
    onTapSkip: () -> Unit,
) {
    val tierBounce = remember { Animatable(0.65f) }
    LaunchedEffect(celebration.tier) {
        tierBounce.snapTo(0.72f)
        tierBounce.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
        )
    }

    val infinite = rememberInfiniteTransition(label = "big_win_confetti")
    val confettiPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "confetti_t",
    )
    val crownPulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "crown_pulse",
    )

    val (tierAccent, bgTop, crestResId) = when (celebration.tier) {
        WinCelebrationTier.JACKPOT -> Triple(RubyGlow, Color(0xFF4C0D26), R.drawable.sym_alch_chalice)
        WinCelebrationTier.SUPER_MEGA -> Triple(RubyGlow, Color(0xFF3E1238), R.drawable.sym_masq_crown)
        WinCelebrationTier.MEGA -> Triple(MoltenAmber, Color(0xFF471E0F), R.drawable.sym_coral_vault)
        else -> Triple(ChampagneGoldLight, Color(0xFF1A2340), R.drawable.sym_magma_crown)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = 0.84f))
            .clickable { onTapSkip() }
            .testTag("big_win_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        // 1. Rotating Vegas Spotlight God-Rays
        VegasGodRaysCanvas(
            primaryColor = tierAccent,
            secondaryColor = ChampagneGoldLight,
            alpha = 0.30f,
            modifier = Modifier.fillMaxSize(),
        )

        // 2. 60fps Champagne-Gold Casino Coin Fountain
        GoldCoinFountainCanvas(modifier = Modifier.fillMaxSize())

        // 3. Falling Metallic Vegas Confetti Ribbons
        Canvas(modifier = Modifier.fillMaxSize()) {
            val palette = listOf(ChampagneGoldLight, RubyGlow, EmeraldWin, SapphireLightning, MoltenAmber)
            for (i in 0 until 28) {
                val life = (confettiPhase + i * 0.067f) % 1f
                val x = ((i * 43) % 100) / 100f * size.width + sin(life * 2.0 * PI + i).toFloat() * 24f
                val y = -30f + life * (size.height + 60f)
                val alpha = (1f - life * 0.35f).coerceIn(0f, 1f)
                rotate(degrees = (life * 360f * (if (i % 2 == 0) 1f else -1f)) + i * 25f, pivot = Offset(x, y)) {
                    drawRect(
                        color = palette[i % palette.size].copy(alpha = alpha),
                        topLeft = Offset(x - 6.dp.toPx(), y - 3.dp.toPx()),
                        size = Size(12.dp.toPx(), 6.dp.toPx()),
                    )
                }
            }
        }

        // 4. Tier-Escalating Glowing Vegas Medallion Plaque
        Column(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth(0.90f)
                .graphicsLayer {
                    scaleX = tierBounce.value
                    scaleY = tierBounce.value
                }
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(bgTop, VelvetCrimsonDeep)))
                .border(
                    width = 3.5.dp,
                    brush = Brush.linearGradient(listOf(ChampagneGoldLight, tierAccent, ChampagneGoldLight)),
                    shape = RoundedCornerShape(28.dp),
                )
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(id = crestResId),
                contentDescription = "Royal Celebration Crest",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(72.dp)
                    .graphicsLayer {
                        scaleX = crownPulse
                        scaleY = crownPulse
                    },
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = celebration.label,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                ),
                color = tierAccent,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(VelvetAbyss.copy(alpha = 0.7f))
                    .border(1.5.dp, ChampagneGoldDeep, RoundedCornerShape(14.dp))
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text(
                    text = CurrencyFormatter.formatDollars(celebration.displayedWinCents),
                    style = TabularMoneyStyle.copy(fontSize = 36.sp, fontWeight = FontWeight.Black),
                    color = EmeraldWin,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Tap anywhere to skip count-up",
                style = MaterialTheme.typography.labelMedium,
                color = WarmSilverText,
            )
        }
    }
}
