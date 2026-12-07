package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.CurrencyFormatter
import com.example.domain.SlotCell
import com.example.domain.SlotMachineType
import com.example.domain.SlotSymbol
import com.example.domain.SymbolMotionProfile
import com.example.domain.SymbolTier
import com.example.domain.WinLineHit
import com.example.domain.WolfFrameLevel
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.BrickFrameCrimson
import com.example.ui.theme.BrickMortarLight
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldDeep
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MoltenAmber
import com.example.ui.theme.RubyEmber
import com.example.ui.theme.RubyGlow
import com.example.ui.theme.SapphireLightning
import com.example.ui.theme.StickFrameWood
import com.example.ui.theme.StrawFrameGold
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.VelvetAbyss
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * True Smooth Continuous Vertical Ribbon Reel Column:
 * 1. Torque wind-up recoil kick (-15% cell height)
 * 2. Continuous 60fps pixel-scrolled vertical ribbon of (rows + 2) themed 3D icons with directional motion blur
 * 3. Precision target landing with damped mechanical spring-overshoot bounce
 */
@Composable
fun ReelColumnStrip(
    colIndex: Int,
    rows: Int,
    cells: List<SlotCell>,
    machine: SlotMachineType,
    isSpinning: Boolean,
    isAnticipating: Boolean,
    wolfFrameLevels: List<WolfFrameLevel>,
    winningIndices: Set<Int>,
    hasAnyWinHighlighted: Boolean,
    shatteringIndices: Set<Int>,
    stickyWildIndices: Set<Int>,
    isBonusReadablePace: Boolean = false,
    anticipationTeaseLabel: String? = null,
    modifier: Modifier = Modifier,
) {
    // Rich themed reel strip sequence unique to each cabinet
    val themedRibbon = remember(machine, colIndex) {
        val all = machine.allSymbols()
        // Deterministic per-column shuffled ribbon so adjacent reels look organic while scrolling
        val size = all.size.coerceAtLeast(1)
        List(size * 3) { i ->
            val idx = (i * 5 + colIndex * 3 + (i / size) * 2) % size
            SlotCell(all[idx])
        }
    }

    var continuousRowOffset by remember { mutableFloatStateOf(0f) }
    var wasSpinning by remember { mutableStateOf(false) }
    val windUpAndBounce = remember { Animatable(0f) }

    // Continuous 60fps vertical ribbon driver during spin + mechanical spring bounce on stop
    LaunchedEffect(isSpinning, isAnticipating, isBonusReadablePace) {
        if (isSpinning) {
            if (!wasSpinning) {
                // Phase 1: Brief mechanical stepper-motor upward wind-up recoil
                windUpAndBounce.snapTo(0f)
                windUpAndBounce.animateTo(
                    targetValue = -0.16f,
                    animationSpec = tween(durationMillis = 70, easing = FastOutSlowInEasing),
                )
                windUpAndBounce.snapTo(0f)
            }
            wasSpinning = true
            // Phase 2: Crisp readable icon roll (deliberate 10.8 rows/sec during bonuses!)
            var lastNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        val speedRowsPerSec = when {
                            isBonusReadablePace -> if (isAnticipating) 13.5f else 10.8f
                            isAnticipating -> 18.5f
                            else -> 14.8f
                        }
                        continuousRowOffset += dtSec * speedRowsPerSec
                    }
                    lastNanos = frameNanos
                }
            }
        } else if (wasSpinning) {
            wasSpinning = false
            // Phase 3: Target slides down from top into slight mechanical overshoot & damped spring lock
            windUpAndBounce.snapTo(-0.34f)
            windUpAndBounce.animateTo(
                targetValue = 0.11f,
                animationSpec = tween(durationMillis = 80, easing = FastOutSlowInEasing),
            )
            windUpAndBounce.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.52f,
                    stiffness = 480f,
                ),
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .clipToBounds(),
    ) {
        val density = LocalDensity.current
        val cellHeightDp = maxHeight / rows
        val cellHeightPx = with(density) { cellHeightDp.toPx() }
        val cellPad = if (rows >= 5) 2.dp else 3.dp

        // Crimson & gold anticipation spotlight tunnel
        if (isAnticipating) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                RubyGlow.copy(alpha = 0.30f),
                                MoltenAmber.copy(alpha = 0.18f),
                                RubyGlow.copy(alpha = 0.30f),
                            )
                        )
                    )
                    .border(2.dp, MoltenAmber.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
            )
        }

        if (isSpinning) {
            // Render (rows + 2) continuously gliding vertical slots
            val baseIdx = floor(continuousRowOffset).toInt()
            val frac = continuousRowOffset - baseIdx
            val recoilOffsetPx = windUpAndBounce.value * cellHeightPx

            for (slot in -1..rows) {
                val ribbonIdx = ((slot - baseIdx) % themedRibbon.size + themedRibbon.size) % themedRibbon.size
                val yPx = ((slot + frac) * cellHeightPx + recoilOffsetPx).roundToInt()
                val displayCell = themedRibbon[ribbonIdx]

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cellHeightDp)
                        .offset { IntOffset(0, yPx) }
                        .padding(horizontal = 2.dp, vertical = cellPad),
                ) {
                    SlotSymbolTile(
                        cell = displayCell,
                        compact = rows >= 5,
                        seedOffset = (colIndex * 7 + slot) * 0.13f,
                        wolfFrame = WolfFrameLevel.NONE,
                        isMotionBlurred = !isBonusReadablePace,
                        isAnticipatingBlur = isAnticipating && !isBonusReadablePace,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Sticky wilds stay visibly locked above the scrolling strip during Imperial Free Spins
            for (r in 0 until rows) {
                val cellIndex = r * machine.gridCols + colIndex
                if (cellIndex in stickyWildIndices) {
                    val actualCell = cells.getOrElse(r) { SlotCell(machine.defaultFallbackSymbol()) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(cellHeightDp)
                            .offset { IntOffset(0, (r * cellHeightPx).roundToInt()) }
                            .padding(horizontal = 2.dp, vertical = cellPad)
                            .zIndex(5f),
                    ) {
                        SlotSymbolTile(
                            cell = actualCell,
                            compact = rows >= 5,
                            seedOffset = cellIndex * 0.17f,
                            isStickyLocked = true,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            // Subtle light glints only on base speed spins (never obscure crisp rolling icons in bonuses!)
            if (!isBonusReadablePace) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val streakColor = if (isAnticipating) MoltenAmber else ChampagneGoldLight
                    val streakAlpha = if (isAnticipating) 0.18f else 0.07f
                    for (lane in 0 until 2) {
                        val x = size.width * (0.28f + lane * 0.44f)
                        val startY = ((continuousRowOffset * 0.45f + lane * 0.5f) % 1f) * size.height
                        drawLine(
                            brush = Brush.verticalGradient(
                                listOf(Color.Transparent, streakColor.copy(alpha = streakAlpha), Color.Transparent),
                                startY = startY - 30.dp.toPx(),
                                endY = startY + 30.dp.toPx(),
                            ),
                            start = Offset(x, startY - 30.dp.toPx()),
                            end = Offset(x, startY + 30.dp.toPx()),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }

            // Organic Scatter Anticipation Tease Pill on anticipating reel!
            if (isAnticipating && !anticipationTeaseLabel.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 4.dp, start = 2.dp, end = 2.dp)
                        .zIndex(8f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xEE7F1D1D), Color(0xEEB45309))))
                        .border(1.dp, ChampagneGoldLight, RoundedCornerShape(6.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "BONUS?",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.sp, fontWeight = FontWeight.Black),
                        color = ChampagneGoldLight,
                        maxLines = 1,
                    )
                }
            }
        } else {
            // Stopped / Settled Column with damped mechanical overshoot & per-cell alive animations
            val bouncePx = (windUpAndBounce.value * cellHeightPx).roundToInt()
            for (r in 0 until rows) {
                val cellIndex = r * machine.gridCols + colIndex
                val actualCell = cells.getOrElse(r) { SlotCell(machine.defaultFallbackSymbol()) }
                val isSticky = cellIndex in stickyWildIndices
                val isWinning = cellIndex in winningIndices
                val isShattering = cellIndex in shatteringIndices
                val isDimmed = hasAnyWinHighlighted && !isWinning && !isShattering

                // Gravity tumble drop animation for Zeus cascades when a new symbol settles in this slot
                val dropAnim = remember(cellIndex) { Animatable(0f) }
                LaunchedEffect(actualCell.symbol, actualCell.multiplierValue) {
                    if (machine == SlotMachineType.ZEUS_CASCADES && !wasSpinning && windUpAndBounce.value == 0f) {
                        dropAnim.snapTo(-0.55f)
                        dropAnim.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium,
                            ),
                        )
                    }
                }
                val totalYPx = (r * cellHeightPx + bouncePx + dropAnim.value * cellHeightPx).roundToInt()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cellHeightDp)
                        .offset { IntOffset(0, totalYPx) }
                        .padding(horizontal = 2.dp, vertical = cellPad)
                        .zIndex(if (isWinning) 4f else 1f),
                ) {
                    SlotSymbolTile(
                        cell = actualCell,
                        compact = rows >= 5,
                        seedOffset = (cellIndex * 0.19f) % 1f,
                        wolfFrame = wolfFrameLevels.getOrElse(r) { WolfFrameLevel.NONE },
                        isMotionBlurred = false,
                        isWinning = isWinning,
                        isDimmed = isDimmed,
                        isShattering = isShattering,
                        isStickyLocked = isSticky,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

/**
 * Rich 3D Illustrated Vegas Symbol Tile with Alive Per-Symbol Idle Motion,
 * Live Atmospheric Canvas FX (Embers, Lightning Arcs, Chrome Sheen),
 * and Explosive Radial Starburst Win Animations!
 */
@Composable
fun SlotSymbolTile(
    cell: SlotCell,
    compact: Boolean,
    seedOffset: Float = 0f,
    wolfFrame: WolfFrameLevel = WolfFrameLevel.NONE,
    isMotionBlurred: Boolean = false,
    isAnticipatingBlur: Boolean = false,
    isWinning: Boolean = false,
    isDimmed: Boolean = false,
    isShattering: Boolean = false,
    isStickyLocked: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "alive_sym")
    val fastCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "fast_cycle",
    )
    val slowCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "slow_cycle",
    )
    val shatterScale by animateFloatAsState(
        targetValue = if (isShattering) 0.12f else 1f,
        animationSpec = tween(290),
        label = "shatter_scale",
    )

    val phaseSlow = (slowCycle + seedOffset) % 1f
    val phaseFast = (fastCycle + seedOffset) % 1f
    val radSlow = (phaseSlow * 2.0 * PI).toFloat()
    val radFast = (phaseFast * 2.0 * PI).toFloat()

    // Compute alive per-symbol idle vs. explosive win transforms
    var spriteRotation = 0f
    var spriteScale = 1f
    var spriteOffsetY = 0f

    if (!isMotionBlurred && !isShattering) {
        when (cell.symbol.motionProfile) {
            SymbolMotionProfile.SPIN_CONTINUOUS -> {
                spriteRotation = if (isWinning) phaseFast * 360f * 2f else phaseSlow * 360f
                spriteScale = if (isWinning) 1.09f + 0.05f * sin(radFast) else 1.0f + 0.02f * sin(radSlow)
            }
            SymbolMotionProfile.CHARACTER_ALIVE -> {
                if (isWinning) {
                    spriteRotation = sin(radFast * 2f) * 10f
                    spriteScale = 1.10f + 0.07f * sin(radFast)
                    spriteOffsetY = -5f + sin(radFast * 2f) * 4f
                } else {
                    spriteRotation = sin(radSlow) * 3.5f
                    spriteScale = 1.0f + 0.035f * sin(radSlow)
                    spriteOffsetY = sin(radSlow) * 2.5f
                }
            }
            SymbolMotionProfile.SWAY_PENDULUM -> {
                if (isWinning) {
                    spriteRotation = sin(radFast * 2f) * 15f
                    spriteScale = 1.09f + 0.05f * sin(radFast)
                } else {
                    spriteRotation = sin(radSlow) * 6.5f
                    spriteScale = 1.0f + 0.02f * cos(radSlow)
                }
            }
            SymbolMotionProfile.ENERGY_PULSE -> {
                if (isWinning) {
                    spriteScale = 1.11f + 0.07f * sin(radFast * 2f)
                    spriteRotation = sin(radFast) * 5f
                } else {
                    spriteScale = 1.0f + 0.045f * sin(radFast)
                }
            }
            SymbolMotionProfile.GLOSSY_SHEEN -> {
                if (isWinning) {
                    spriteScale = 1.09f + 0.06f * sin(radFast * 2f)
                    spriteOffsetY = -3f + sin(radFast) * 3f
                } else {
                    spriteScale = 1.0f + 0.02f * sin(radSlow)
                    spriteOffsetY = sin(radSlow) * 1.8f
                }
            }
        }
    }

    val tileShape = RoundedCornerShape(if (compact) 7.dp else 10.dp)
    val tileScale = when {
        isShattering -> shatterScale
        isWinning -> 1.06f
        else -> 1f
    }
    val tileAlpha = when {
        isShattering -> 0.2f
        isMotionBlurred -> if (isAnticipatingBlur) 0.90f else 0.95f
        isDimmed -> 0.55f // 45% dim on non-winning tiles
        else -> 1f
    }

    Box(
        modifier = modifier
            .scale(tileScale)
            .alpha(tileAlpha)
            .clip(tileShape)
            .background(tileBackingBrush(cell, isWinning))
            .then(
                when {
                    isWinning -> Modifier.border(2.2.dp, ChampagneGoldLight, tileShape)
                    isStickyLocked -> Modifier.border(2.dp, EmeraldWin, tileShape)
                    cell.isCollectorOrb -> Modifier.border(2.dp, ChampagneGoldLight, tileShape)
                    cell.symbol.tier == SymbolTier.SPECIAL -> Modifier.border(1.4.dp, ChampagneGold.copy(alpha = 0.85f), tileShape)
                    cell.symbol.tier == SymbolTier.PREMIUM -> Modifier.border(1.dp, ChampagneGoldDeep.copy(alpha = 0.85f), tileShape)
                    else -> Modifier.border(0.7.dp, AntiqueBronze.copy(alpha = 0.55f), tileShape)
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Behind-Sprite Atmospheric Energy Glow / Explosive Win Starburst
        if (!isMotionBlurred && (isWinning || cell.symbol.motionProfile == SymbolMotionProfile.ENERGY_PULSE || cell.symbol.tier == SymbolTier.SPECIAL)) {
            SymbolBackdropFxCanvas(
                cell = cell,
                isWinning = isWinning,
                phaseFast = phaseFast,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Main 3D Glossy Illustrated Sprite — stays crisp and legible while rolling!
        Image(
            painter = painterResource(id = cell.resolvedDrawableRes()),
            contentDescription = cell.symbol.shortLabel,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(if (compact) 2.dp else 4.dp)
                .graphicsLayer {
                    if (isMotionBlurred) {
                        scaleY = if (isAnticipatingBlur) 1.04f else 1.02f
                        scaleX = 0.99f
                    } else {
                        rotationZ = spriteRotation
                        scaleX = spriteScale
                        scaleY = spriteScale
                        translationY = spriteOffsetY
                    }
                },
        )

        // Foreground Glossy Sheen Sweep, Rising Embers, Crackling Lightning & Win Spark Burst
        if (!isMotionBlurred) {
            SymbolForegroundFxCanvas(
                cell = cell,
                isWinning = isWinning,
                phaseFast = phaseFast,
                phaseSlow = phaseSlow,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Crisp Functional Overlays (Cash Orb values, Lightning multipliers, Wild/Bonus ribbons)
        if (!isMotionBlurred) {
            SymbolFunctionalBadge(cell = cell, compact = compact)
        }

        // Animated Imperial Sticky Multi-Wild Golden Corner Lock Clamps
        if (isStickyLocked && !isMotionBlurred) {
            StickyWildLockClampsOverlay(modifier = Modifier.fillMaxSize())
        }

        // Zeus Sapphire Gemstone Fracture Cracks & Crystalline Shatter Shards
        if (isShattering) {
            ZeusShatterFractureOverlay(modifier = Modifier.fillMaxSize())
        }

        // Animated Straw -> Wood (Stick) -> Brick Perimeter-Tracing Wolf Frame Overlay
        if (wolfFrame != WolfFrameLevel.NONE) {
            WolfFrameOverlay(level = wolfFrame, modifier = Modifier.fillMaxSize())
        }
    }
}

private fun tileBackingBrush(cell: SlotCell, isWinning: Boolean): Brush {
    if (isWinning) {
        return Brush.radialGradient(listOf(Color(0xFF5D3306), Color(0xFF2B0E09), VelvetAbyss))
    }
    if (cell.isCollectorOrb) {
        return Brush.radialGradient(listOf(Color(0xFF6B4204), Color(0xFF281503), VelvetAbyss))
    }
    return when (cell.symbol.tier) {
        SymbolTier.SPECIAL -> when (cell.symbol) {
            SlotSymbol.LIGHTNING_ORB -> Brush.radialGradient(listOf(Color(0xFF0F3B63), Color(0xFF071729)))
            SlotSymbol.FIREBALL_ORB -> Brush.radialGradient(listOf(Color(0xFF5C120B), Color(0xFF1F0606)))
            SlotSymbol.WOLF_WILD, SlotSymbol.DRAGON_WILD, SlotSymbol.MULTI_WILD ->
                Brush.radialGradient(listOf(Color(0xFF154D32), Color(0xFF091F14)))
            else -> Brush.radialGradient(listOf(Color(0xFF4A2809), Color(0xFF1C0C05)))
        }
        SymbolTier.PREMIUM -> Brush.radialGradient(listOf(Color(0xFF3A0F1B), Color(0xFF17050A)))
        SymbolTier.LOW -> Brush.verticalGradient(listOf(Color(0xFF220A11), Color(0xFF120408)))
    }
}

@Composable
private fun SymbolBackdropFxCanvas(
    cell: SlotCell,
    isWinning: Boolean,
    phaseFast: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val radius = size.minDimension * 0.52f

        if (isWinning) {
            // Rotating champagne-gold & emerald starburst rays behind winning symbol
            val rayCount = 10
            val baseAngle = phaseFast * 360f
            for (i in 0 until rayCount) {
                val deg = baseAngle + i * (360f / rayCount)
                val rad = Math.toRadians(deg.toDouble())
                val end = Offset(
                    center.x + (cos(rad) * radius * 1.1f).toFloat(),
                    center.y + (sin(rad) * radius * 1.1f).toFloat(),
                )
                drawLine(
                    color = if (i % 2 == 0) ChampagneGoldLight.copy(alpha = 0.55f) else MoltenAmber.copy(alpha = 0.35f),
                    start = center,
                    end = end,
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        } else {
            val auraColor = when {
                cell.isCollectorOrb -> ChampagneGoldLight
                cell.symbol == SlotSymbol.LIGHTNING_ORB || cell.symbol == SlotSymbol.ZEUS_CROWN -> SapphireLightning
                cell.symbol == SlotSymbol.FIREBALL_ORB -> MoltenAmber
                cell.symbol == SlotSymbol.WOLF_WILD || cell.symbol == SlotSymbol.DRAGON_WILD || cell.symbol == SlotSymbol.MULTI_WILD -> EmeraldWin
                else -> ChampagneGold
            }
            val pulseAlpha = 0.14f + 0.14f * ((sin(phaseFast * 2.0 * PI).toFloat() + 1f) * 0.5f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auraColor.copy(alpha = pulseAlpha), Color.Transparent),
                    center = center,
                    radius = radius,
                ),
                radius = radius,
                center = center,
            )
        }
    }
}

@Composable
private fun SymbolForegroundFxCanvas(
    cell: SlotCell,
    isWinning: Boolean,
    phaseFast: Float,
    phaseSlow: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Diagonal glossy chrome light sheen sweep across glossy/premium icons
        if (cell.symbol.motionProfile == SymbolMotionProfile.GLOSSY_SHEEN || isWinning) {
            val sweepPos = if (isWinning) phaseFast else phaseSlow
            if (sweepPos < 0.45f) {
                val p = sweepPos / 0.45f
                val x = -w * 0.4f + p * w * 1.8f
                val band = w * 0.22f
                val sheenPath = Path().apply {
                    moveTo(x, 0f)
                    lineTo(x + band, 0f)
                    lineTo(x + band - w * 0.35f, h)
                    lineTo(x - w * 0.35f, h)
                    close()
                }
                drawPath(
                    path = sheenPath,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (isWinning) 0.34f else 0.17f),
                            Color.Transparent,
                        ),
                        startX = x - w * 0.35f,
                        endX = x + band,
                    ),
                )
            }
        }

        // 2. Live rising embers on Fireball / Collector / Firecrackers / Dragon Wild
        if (cell.symbol == SlotSymbol.FIREBALL_ORB || cell.symbol == SlotSymbol.DRAGON_WILD || cell.symbol == SlotSymbol.DRAGON_FIRECRACKERS) {
            for (i in 0 until 4) {
                val life = (phaseFast + i * 0.25f) % 1f
                val ex = w * (0.22f + i * 0.19f) + sin(life * 6.28f + i) * 4f
                val ey = h * (0.85f - life * 0.72f)
                val alpha = (1f - life) * 0.85f
                drawCircle(
                    color = if (cell.isCollectorOrb) ChampagneGoldLight.copy(alpha = alpha) else MoltenAmber.copy(alpha = alpha),
                    radius = (2.4f - life * 1.4f).dp.toPx(),
                    center = Offset(ex, ey),
                )
            }
        }

        // 3. Crackling jagged sapphire lightning arcs on Lightning Orb & Zeus Crown
        if (cell.symbol == SlotSymbol.LIGHTNING_ORB || (cell.symbol == SlotSymbol.ZEUS_CROWN && isWinning)) {
            if (phaseFast < 0.35f || (phaseFast in 0.55f..0.78f)) {
                val boltPath = Path().apply {
                    val jitter = sin(phaseFast * 35f) * w * 0.10f
                    moveTo(w * 0.18f, h * 0.20f)
                    lineTo(w * 0.44f + jitter, h * 0.46f)
                    lineTo(w * 0.32f - jitter, h * 0.55f)
                    lineTo(w * 0.80f, h * 0.82f)
                }
                drawPath(
                    path = boltPath,
                    color = SapphireLightning.copy(alpha = 0.80f),
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }

        // 4. Explosive radial gold spark particles on Winning tiles!
        if (isWinning) {
            val center = Offset(w * 0.5f, h * 0.5f)
            val maxR = size.minDimension * 0.48f
            for (i in 0 until 8) {
                val life = (phaseFast + i * 0.125f) % 1f
                val angle = (i * PI / 4.0).toFloat() + 0.3f
                val r = maxR * (0.25f + life * 0.75f)
                val px = center.x + cos(angle) * r
                val py = center.y + sin(angle) * r
                val alpha = (1f - life).coerceIn(0f, 1f)
                drawCircle(
                    color = ChampagneGoldLight.copy(alpha = alpha),
                    radius = (3.2f * (1f - life * 0.5f)).dp.toPx(),
                    center = Offset(px, py),
                )
            }
        }
    }
}

@Composable
private fun SymbolFunctionalBadge(
    cell: SlotCell,
    compact: Boolean,
) {
    when {
        cell.symbol == SlotSymbol.FIREBALL_ORB -> {
            val isPower = cell.powerOrbType != com.example.domain.DragonPowerOrbType.NONE
            val topText = when {
                isPower -> cell.powerOrbType.badge
                cell.orbJackpot != null -> cell.orbJackpot.label
                else -> CurrencyFormatter.formatCompactDollars(cell.orbCents)
            }
            val borderColor = if (isPower) Color(cell.powerOrbType.accentHex) else MoltenAmber
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(VelvetAbyss.copy(alpha = 0.82f))
                    .border(
                        width = if (isPower) 1.5.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(8.dp),
                    )
                    .padding(horizontal = if (compact) 3.dp else 5.dp, vertical = 2.dp),
            ) {
                Text(
                    text = topText,
                    style = TabularMoneyStyle.copy(
                        fontSize = if (compact) 7.5.sp else 10.sp,
                        fontWeight = FontWeight.Black,
                    ),
                    color = if (isPower) borderColor else ChampagneGoldLight,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
                if (isPower || cell.orbJackpot != null) {
                    Text(
                        text = CurrencyFormatter.formatCompactDollars(cell.orbCents),
                        style = TabularMoneyStyle.copy(fontSize = if (compact) 7.5.sp else 9.sp),
                        color = EmeraldWin,
                        maxLines = 1,
                    )
                }
            }
        }
        cell.symbol == SlotSymbol.LIGHTNING_ORB -> {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(VelvetAbyss.copy(alpha = 0.72f))
                    .border(1.dp, SapphireLightning, RoundedCornerShape(8.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
            ) {
                Text(
                    text = "${cell.multiplierValue}×",
                    style = TabularMoneyStyle.copy(
                        fontSize = if (compact) 10.sp else 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = ChampagneGoldLight,
                )
            }
        }
        cell.symbol == SlotSymbol.MULTI_WILD || cell.symbol == SlotSymbol.WOLF_WILD || cell.symbol == SlotSymbol.DRAGON_WILD -> {
            val label = if (cell.symbol == SlotSymbol.MULTI_WILD) "${cell.multiplierValue}× WILD" else "WILD"
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 2.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = if (compact) 7.sp else 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.7.sp,
                    ),
                    color = VelvetAbyss,
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(Brush.horizontalGradient(listOf(ChampagneGoldLight, EmeraldWin)))
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                    maxLines = 1,
                )
            }
        }
        cell.symbol == SlotSymbol.HARD_HAT && (cell.orbCents > 0L || cell.orbJackpot != null) -> {
            val jp = cell.orbJackpot
            val jpAccent = when (jp) {
                com.example.domain.JackpotTier.MINI -> Color(0xFF38BDF8)
                com.example.domain.JackpotTier.MINOR -> Color(0xFFC084FC)
                com.example.domain.JackpotTier.MAJOR -> ChampagneGoldLight
                com.example.domain.JackpotTier.GRAND -> Color(0xFFFF4D6D)
                null -> Color(0xFF2DD4BF)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 2.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (jp != null) Color(0xEE180A26) else Color(0xDD041C24)
                        )
                        .border(
                            width = if (jp != null) 1.4.dp else 1.dp,
                            color = jpAccent,
                            shape = RoundedCornerShape(6.dp),
                        )
                        .padding(horizontal = if (compact) 3.dp else 5.dp, vertical = 1.dp),
                ) {
                    if (jp != null) {
                        Text(
                            text = jp.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = if (compact) 6.5.sp else 8.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp,
                            ),
                            color = jpAccent,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = CurrencyFormatter.formatCompactDollars(cell.orbCents),
                        style = TabularMoneyStyle.copy(
                            fontSize = if (compact) 7.5.sp else 9.5.sp,
                            fontWeight = FontWeight.Black,
                        ),
                        color = if (jp != null) ChampagneGoldLight else EmeraldWin,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        }
        cell.symbol == SlotSymbol.BUZZSAW && cell.isCoralCollector -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 2.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Text(
                    text = "COLLECT",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = if (compact) 6.5.sp else 8.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp,
                    ),
                    color = VelvetAbyss,
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF2DD4BF), ChampagneGoldLight)))
                        .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(5.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    maxLines = 1,
                )
            }
        }
        cell.symbol == SlotSymbol.BUZZSAW || cell.symbol == SlotSymbol.WHEEL_SCATTER -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 2.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Text(
                    text = "BONUS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = if (compact) 7.sp else 8.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.7.sp,
                    ),
                    color = ChampagneGoldLight,
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(RubyEmber.copy(alpha = 0.92f))
                        .border(0.8.dp, ChampagneGoldLight, RoundedCornerShape(5.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Animated Burnished-Gold Corner Lock Clamps that snap shut around Imperial Sticky Multi-Wilds!
 */
@Composable
private fun StickyWildLockClampsOverlay(
    modifier: Modifier = Modifier,
) {
    val snapAnim = remember { Animatable(1.55f) }
    val flashAnim = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        snapAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.48f, stiffness = 460f),
        )
    }
    LaunchedEffect(Unit) {
        flashAnim.animateTo(0f, animationSpec = tween(420, easing = FastOutSlowInEasing))
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val inset = 2.dp.toPx() + (snapAnim.value - 1f) * 14.dp.toPx()
        val arm = size.minDimension * 0.24f
        val stroke = 3.dp.toPx()

        if (flashAnim.value > 0.02f) {
            drawRoundRect(
                color = ChampagneGoldLight.copy(alpha = flashAnim.value * 0.52f),
                cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx()),
            )
        }

        // 4 L-shaped golden corner clamps snapping inward
        val corners = listOf(
            // Top-Left
            Triple(Offset(inset, inset + arm), Offset(inset, inset), Offset(inset + arm, inset)),
            // Top-Right
            Triple(Offset(w - inset - arm, inset), Offset(w - inset, inset), Offset(w - inset, inset + arm)),
            // Bottom-Right
            Triple(Offset(w - inset, h - inset - arm), Offset(w - inset, h - inset), Offset(w - inset - arm, h - inset)),
            // Bottom-Left
            Triple(Offset(inset + arm, h - inset), Offset(inset, h - inset), Offset(inset, h - inset - arm)),
        )
        corners.forEach { (p1, corner, p2) ->
            val path = Path().apply {
                moveTo(p1.x, p1.y)
                lineTo(corner.x, corner.y)
                lineTo(p2.x, p2.y)
            }
            drawPath(path = path, color = VelvetAbyss.copy(alpha = 0.7f), style = Stroke(width = stroke + 2.dp.toPx(), cap = StrokeCap.Round))
            drawPath(path = path, color = ChampagneGoldLight, style = Stroke(width = stroke, cap = StrokeCap.Round))
            drawCircle(color = EmeraldWin, radius = 2.2.dp.toPx(), center = corner)
        }
    }
}

/**
 * Zeus Sapphire Gemstone Fracture Cracks & Crystalline Shatter Shards bursting outward on cluster wins!
 */
@Composable
private fun ZeusShatterFractureOverlay(
    modifier: Modifier = Modifier,
) {
    val burst = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        burst.animateTo(1f, animationSpec = tween(320, easing = FastOutSlowInEasing))
    }
    val p = burst.value
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val maxR = size.minDimension * 0.65f
        val alpha = (1f - p * 0.7f).coerceIn(0f, 1f)

        // Electric sapphire fracture cracks across the face
        for (i in 0 until 6) {
            val angle = (i * 60.0 + 15.0) * PI / 180.0
            val rMid = maxR * 0.42f * p.coerceAtLeast(0.35f)
            val rEnd = maxR * 0.92f * p.coerceAtLeast(0.45f)
            val crack = Path().apply {
                moveTo(cx, cy)
                lineTo(cx + cos(angle + 0.14).toFloat() * rMid, cy + sin(angle + 0.14).toFloat() * rMid)
                lineTo(cx + cos(angle).toFloat() * rEnd, cy + sin(angle).toFloat() * rEnd)
            }
            drawPath(crack, color = SapphireLightning.copy(alpha = alpha), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            drawPath(crack, color = Color.White.copy(alpha = alpha), style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round))
        }

        // Flying faceted gemstone shards
        for (i in 0 until 8) {
            val angle = (i * 45.0 + 22.5) * PI / 180.0
            val dist = maxR * (0.25f + p * 0.95f)
            val sx = cx + cos(angle).toFloat() * dist
            val sy = cy + sin(angle).toFloat() * dist
            val shardSize = (5.5f * (1f - p * 0.4f)).dp.toPx()
            rotate(degrees = (i * 45f + p * 180f), pivot = Offset(sx, sy)) {
                val shard = Path().apply {
                    moveTo(sx, sy - shardSize)
                    lineTo(sx + shardSize * 0.7f, sy + shardSize * 0.6f)
                    lineTo(sx - shardSize * 0.7f, sy + shardSize * 0.5f)
                    close()
                }
                drawPath(shard, color = (if (i % 2 == 0) SapphireLightning else ChampagneGoldLight).copy(alpha = (1f - p).coerceIn(0f, 1f)))
            }
        }
    }
}

/**
 * Animated Straw -> Wood (Stick) -> Brick Perimeter-Tracing Wolf Frame Overlay!
 * Whenever a Hard Hat lands or a Buzzsaw/Mega Hat upgrades a cell, a blazing spark tip
 * visibly traces clockwise around the icon perimeter (PathMeasure) while the frame color
 * and material styling morph through Straw Gold -> Timber Wood -> Crimson Brick Mansion!
 */
@Composable
fun WolfFrameOverlay(
    level: WolfFrameLevel,
    modifier: Modifier = Modifier,
) {
    if (level == WolfFrameLevel.NONE) return

    val targetBorderColor = when (level) {
        WolfFrameLevel.STRAW -> StrawFrameGold
        WolfFrameLevel.STICK -> StickFrameWood
        WolfFrameLevel.BRICK -> BrickFrameCrimson
        WolfFrameLevel.NONE -> Color.Transparent
    }
    val badgeBg = when (level) {
        WolfFrameLevel.STRAW -> Color(0xDD064E3B)
        WolfFrameLevel.STICK -> Color(0xDD7F1D1D)
        WolfFrameLevel.BRICK -> Color(0xEE78350F)
        WolfFrameLevel.NONE -> Color.Transparent
    }
    val label = when (level) {
        WolfFrameLevel.STRAW -> "KELP"
        WolfFrameLevel.STICK -> "CORAL"
        WolfFrameLevel.BRICK -> "VAULT"
        WolfFrameLevel.NONE -> ""
    }

    val animatedBorderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "wolf_frame_color",
    )

    // Trace clockwise around the entire perimeter whenever this cell newly receives or upgrades a frame!
    var lastLevelValue by remember { mutableIntStateOf(0) }
    val traceProgress = remember { Animatable(0f) }
    val upgradeFlash = remember { Animatable(0f) }
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(level) {
        if (level.level != lastLevelValue) {
            lastLevelValue = level.level
            traceProgress.snapTo(0f)
            upgradeFlash.snapTo(1f)
            popScale.snapTo(1.13f)
            traceProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            )
        }
    }
    LaunchedEffect(level) {
        if (upgradeFlash.value > 0f) {
            upgradeFlash.animateTo(0f, animationSpec = tween(560, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(level) {
        if (popScale.value > 1f) {
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
            )
        }
    }

    val t = traceProgress.value
    val flash = upgradeFlash.value

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = popScale.value
            scaleY = popScale.value
        },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = when (level) {
                WolfFrameLevel.STRAW -> 3.dp.toPx()
                WolfFrameLevel.STICK -> 3.6.dp.toPx()
                WolfFrameLevel.BRICK -> 4.4.dp.toPx()
                WolfFrameLevel.NONE -> 0f
            }
            val inset = strokeW * 0.55f
            val cornerR = 9.dp.toPx()

            // Brief radiant tier-colored upgrade wash inside the cell
            if (flash > 0.02f) {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        listOf(
                            Color.White.copy(alpha = flash * 0.34f),
                            animatedBorderColor.copy(alpha = flash * 0.42f),
                            Color.Transparent,
                        )
                    ),
                    cornerRadius = CornerRadius(cornerR, cornerR),
                )
            }

            // Build rounded-rect perimeter path starting at top-center for clockwise trace
            val fullPerimeter = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(inset, inset, size.width - inset, size.height - inset),
                        cornerRadius = CornerRadius(cornerR, cornerR),
                    )
                )
            }

            // Dim previous-tier under-glow while the new tier border traces over it
            if (t < 1f && level.level > 1) {
                val prevColor = if (level == WolfFrameLevel.BRICK) StickFrameWood else StrawFrameGold
                drawPath(
                    path = fullPerimeter,
                    color = prevColor.copy(alpha = (1f - t) * 0.72f),
                    style = Stroke(width = strokeW * 0.85f),
                )
            }

            val measure = PathMeasure().apply { setPath(fullPerimeter, false) }
            val segment = Path()
            val len = measure.length
            if (len > 0f) {
                measure.getSegment(0f, len * t.coerceIn(0.01f, 1f), segment, true)
                // Outer luminous aura stroke
                drawPath(
                    path = segment,
                    color = animatedBorderColor.copy(alpha = 0.45f + flash * 0.45f),
                    style = Stroke(width = strokeW + 3.2.dp.toPx(), cap = StrokeCap.Round),
                )
                // Crisp solid themed tier border
                drawPath(
                    path = segment,
                    color = animatedBorderColor,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round),
                )

                // Blazing white-gold leading spark tip while the border is tracing around the icon!
                if (t in 0.02f..0.97f) {
                    val tip = measure.getPosition(len * t)
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color.White, ChampagneGoldLight, animatedBorderColor, Color.Transparent),
                            center = tip,
                            radius = 11.dp.toPx(),
                        ),
                        radius = 11.dp.toPx(),
                        center = tip,
                    )
                    drawCircle(color = Color.White, radius = 3.2.dp.toPx(), center = tip)
                }
            }

            // Material-specific border craftsmanship details once traced in!
            if (t > 0.75f) {
                val detailAlpha = ((t - 0.75f) / 0.25f).coerceIn(0f, 1f)
                when (level) {
                    WolfFrameLevel.STRAW -> {
                        // Woven golden straw chaff diagonal highlight ticks along top & bottom edges
                        for (i in 1..4) {
                            val x = size.width * (i / 5f)
                            drawLine(
                                color = ChampagneGoldLight.copy(alpha = 0.85f * detailAlpha),
                                start = Offset(x - 3.dp.toPx(), inset + 1.dp.toPx()),
                                end = Offset(x + 3.dp.toPx(), inset - 1.5.dp.toPx()),
                                strokeWidth = 1.4.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawLine(
                                color = ChampagneGoldLight.copy(alpha = 0.85f * detailAlpha),
                                start = Offset(x - 3.dp.toPx(), size.height - inset - 1.dp.toPx()),
                                end = Offset(x + 3.dp.toPx(), size.height - inset + 1.5.dp.toPx()),
                                strokeWidth = 1.4.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                    WolfFrameLevel.STICK -> {
                        // Notched cedar log-cabin corner cross-joints
                        val notch = 6.dp.toPx()
                        val cornerPts = listOf(
                            Offset(inset + 3.dp.toPx(), inset + 3.dp.toPx()),
                            Offset(size.width - inset - 3.dp.toPx(), inset + 3.dp.toPx()),
                            Offset(inset + 3.dp.toPx(), size.height - inset - 3.dp.toPx()),
                            Offset(size.width - inset - 3.dp.toPx(), size.height - inset - 3.dp.toPx()),
                        )
                        cornerPts.forEach { pt ->
                            drawCircle(
                                color = Color(0xFF4A2108).copy(alpha = detailAlpha),
                                radius = notch * 0.52f,
                                center = pt,
                            )
                            drawCircle(
                                color = ChampagneGoldLight.copy(alpha = 0.85f * detailAlpha),
                                radius = notch * 0.26f,
                                center = pt,
                            )
                        }
                    }
                    WolfFrameLevel.BRICK -> {
                        // Inner gold-mortar mansion line + staggered masonry joints + corner rivets
                        drawRoundRect(
                            color = BrickMortarLight.copy(alpha = 0.82f * detailAlpha),
                            topLeft = Offset(strokeW * 0.85f, strokeW * 0.85f),
                            size = Size(size.width - strokeW * 1.7f, size.height - strokeW * 1.7f),
                            cornerRadius = CornerRadius(6.5.dp.toPx(), 6.5.dp.toPx()),
                            style = Stroke(width = 1.1.dp.toPx()),
                        )
                        for (i in 1..3) {
                            val x = size.width * (i / 4f)
                            drawLine(
                                color = ChampagneGoldLight.copy(alpha = 0.9f * detailAlpha),
                                start = Offset(x, inset - 1.5.dp.toPx()),
                                end = Offset(x, inset + 2.2.dp.toPx()),
                                strokeWidth = 1.3.dp.toPx(),
                            )
                            drawLine(
                                color = ChampagneGoldLight.copy(alpha = 0.9f * detailAlpha),
                                start = Offset(x, size.height - inset - 2.2.dp.toPx()),
                                end = Offset(x, size.height - inset + 1.5.dp.toPx()),
                                strokeWidth = 1.3.dp.toPx(),
                            )
                        }
                    }
                    WolfFrameLevel.NONE -> Unit
                }
            }

            // Corner spark shower burst during frame upgrade impact!
            if (flash > 0.05f) {
                val center = Offset(size.width * 0.5f, size.height * 0.5f)
                val progress = 1f - flash
                for (i in 0 until 8) {
                    val angle = (i * 45.0 + 22.5) * PI / 180.0
                    val dist = size.minDimension * (0.30f + progress * 0.40f)
                    drawCircle(
                        color = (if (i % 2 == 0) ChampagneGoldLight else animatedBorderColor).copy(alpha = flash),
                        radius = (2.8f * (1f - progress * 0.4f)).dp.toPx(),
                        center = Offset(center.x + cos(angle).toFloat() * dist, center.y + sin(angle).toFloat() * dist),
                    )
                }
            }
        }

        // Crisp Tier Plaque Pill (STRAW / WOOD / BRICK)
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 7.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp,
            ),
            color = ChampagneGoldLight,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 2.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(badgeBg)
                .border(0.6.dp, animatedBorderColor, RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 0.5.dp),
        )
    }
}

/**
 * Animated Vegas Payline & Branching 243-Ways Tracer:
 * - Connects EVERY winning icon involved in each line win (draws full branching paths across
 *   multi-row columns in 243-Ways cabinets instead of averaging through non-winning rows).
 * - Renders luminous node rings and glowing frames around every participating icon.
 * - Supports both an initial multi-color All-Lines Flash and crisp per-line cycling.
 */
@Composable
fun PaylineOverlayCanvas(
    cols: Int,
    rows: Int,
    lineHits: List<WinLineHit>,
    highlightedHitIndex: Int,
    showAllLines: Boolean,
    modifier: Modifier = Modifier,
) {
    if (lineHits.isEmpty()) return
    val infinite = rememberInfiniteTransition(label = "payline_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(460, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "payline_glow_pulse",
    )

    val linePalette = remember {
        listOf(
            ChampagneGoldLight,
            Color(0xFF2DD4BF),
            Color(0xFFFB7185),
            Color(0xFF38BDF8),
            Color(0xFFC084FC),
            EmeraldWin,
            MoltenAmber,
        )
    }

    val hitsToDraw: List<Pair<Int, WinLineHit>> = remember(lineHits, highlightedHitIndex, showAllLines) {
        if (showAllLines) {
            lineHits.mapIndexed { idx, hit -> idx to hit }
        } else if (highlightedHitIndex in lineHits.indices) {
            listOf(highlightedHitIndex to lineHits[highlightedHitIndex])
        } else {
            emptyList()
        }
    }
    if (hitsToDraw.isEmpty()) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val colW = size.width / cols
        val rowH = size.height / rows
        val outerWidth = (if (showAllLines) 6.5f else 9.0f).dp.toPx()
        val coreWidth = (if (showAllLines) 2.4f else 3.4f).dp.toPx()
        val nodeRadius = (minOf(colW, rowH) * 0.14f).coerceIn(5.dp.toPx(), 10.dp.toPx())
        val frameInset = 3.dp.toPx()
        val frameCorner = 10.dp.toPx()

        hitsToDraw.forEach { (lineIdx, hit) ->
            val accent = if (showAllLines) linePalette[lineIdx % linePalette.size] else ChampagneGoldLight
            val glowColor = if (showAllLines) accent else MoltenAmber
            val colToRows = (0 until cols).mapNotNull { col ->
                val rowsInCol = hit.cellIndices
                    .filter { it % cols == col }
                    .map { it / cols }
                    .distinct()
                    .sorted()
                if (rowsInCol.isEmpty()) null else col to rowsInCol
            }

            // 1. Connect EVERY winning cell in column c to EVERY winning cell in column c+1
            for (i in 0 until colToRows.size - 1) {
                val (c1, rows1) = colToRows[i]
                val (c2, rows2) = colToRows[i + 1]
                for (r1 in rows1) {
                    val start = Offset(colW * (c1 + 0.5f), rowH * (r1 + 0.5f))
                    for (r2 in rows2) {
                        val end = Offset(colW * (c2 + 0.5f), rowH * (r2 + 0.5f))
                        drawLine(
                            color = glowColor.copy(alpha = (if (showAllLines) 0.36f else 0.52f) * pulse),
                            start = start,
                            end = end,
                            strokeWidth = outerWidth,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = accent.copy(alpha = if (showAllLines) 0.88f else 1.0f),
                            start = start,
                            end = end,
                            strokeWidth = coreWidth,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }

            // 2. Highlight EVERY participating icon with a luminous border frame & center anchor node
            hit.cellIndices.forEach { idx ->
                val col = idx % cols
                val row = idx / cols
                val center = Offset(colW * (col + 0.5f), rowH * (row + 0.5f))

                drawRoundRect(
                    color = accent.copy(alpha = (if (showAllLines) 0.65f else 0.95f) * pulse),
                    topLeft = Offset(col * colW + frameInset, row * rowH + frameInset),
                    size = Size(colW - frameInset * 2f, rowH - frameInset * 2f),
                    cornerRadius = CornerRadius(frameCorner, frameCorner),
                    style = Stroke(width = (if (showAllLines) 2.dp else 3.dp).toPx()),
                )

                drawCircle(
                    color = glowColor.copy(alpha = 0.55f * pulse),
                    radius = nodeRadius * 1.45f,
                    center = center,
                )
                drawCircle(
                    color = accent,
                    radius = nodeRadius * 0.72f,
                    center = center,
                )
            }
        }
    }
}
