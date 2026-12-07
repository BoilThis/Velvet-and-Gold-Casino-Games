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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurrencyFormatter
import com.example.domain.CoralCollectBeam
import com.example.domain.DragonEmberFlight
import com.example.domain.DragonPotType
import com.example.domain.JackpotTier
import com.example.domain.WolfBuzzsawSweep
import com.example.domain.WolfOverflowArc
import com.example.domain.ZeusOrbFlight
import com.example.ui.CoralCashCollectState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MoltenAmber
import com.example.ui.theme.RubyGlow
import com.example.ui.theme.SapphireLightning
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.VelvetAbyss
import com.example.ui.theme.VelvetCrimsonDeep
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Live On-Reel Big Wolf Buzzsaw Horizontal Sweep Overlay!
 * Renders directly over the live 5x3 or 5x6 reel grid so the spinning 3D Buzzsaw blade visibly
 * slices Left->Right or Right->Left across the row with a molten kerf beam and directional welding sparks
 * while each cell underneath triggers its animated Straw -> Wood -> Brick border trace!
 */
@Composable
fun OnReelWolfBuzzsawSweepOverlay(
    sweep: WolfBuzzsawSweep,
    progress: Float,
    rows: Int,
    cols: Int = 5,
    modifier: Modifier = Modifier,
) {
    val clampedP = progress.coerceIn(0f, 1f)
    val infinite = rememberInfiniteTransition(label = "onreel_buzzsaw")
    val bladeSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(150, easing = LinearEasing), RepeatMode.Restart),
        label = "blade_spin",
    )
    val sparkPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(240, easing = LinearEasing), RepeatMode.Restart),
        label = "spark_phase",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("wolf_onreel_buzzsaw_fx"),
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val colW = widthPx / cols.toFloat()
        val rowH = heightPx / rows.coerceAtLeast(1).toFloat()

        val startX = colW * (sweep.startCol + 0.5f)
        val endX = colW * (sweep.endCol + 0.5f)
        val bladeX = startX + (endX - startX) * clampedP
        val bladeY = rowH * (sweep.row + 0.5f)
        val dirSign = if (sweep.directionRight) 1f else -1f
        val bladeSizeDp = if (rows >= 5) 68.dp else 94.dp
        val bladeSizePx = with(density) { bladeSizeDp.toPx() }

        // Luminous bioluminescent Manta Current wake + hydro bubble sparks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val aquaGlow = Color(0xFF2DD4BF)
            // Subtle bioluminescent aqua spotlight band along the active row
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color.Transparent,
                        aquaGlow.copy(alpha = 0.24f),
                        Color.Transparent,
                    ),
                    startY = bladeY - rowH * 0.55f,
                    endY = bladeY + rowH * 0.55f,
                ),
                topLeft = Offset(0f, bladeY - rowH * 0.55f),
                size = Size(size.width, rowH * 1.1f),
            )

            // Glowing hydro-gold current trail behind the gliding manta
            val trailStart = Offset(startX, bladeY)
            val trailEnd = Offset(bladeX, bladeY)
            drawLine(
                color = aquaGlow.copy(alpha = 0.52f),
                start = trailStart,
                end = trailEnd,
                strokeWidth = 12.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = ChampagneGold.copy(alpha = 0.88f),
                start = trailStart,
                end = trailEnd,
                strokeWidth = 5.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color.White.copy(alpha = 0.92f),
                start = trailStart,
                end = trailEnd,
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )

            // Bioluminescent bloom behind the gliding manta
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.72f), aquaGlow.copy(alpha = 0.48f), Color.Transparent),
                    center = Offset(bladeX, bladeY),
                    radius = bladeSizePx * 0.72f,
                ),
                radius = bladeSizePx * 0.72f,
                center = Offset(bladeX, bladeY),
            )

            // 18 Directional glowing sea-foam & gold bubble sparks trailing the manta current
            for (i in 0 until 18) {
                val life = (sparkPhase + i * 0.091f) % 1f
                val spreadRad = ((i % 7) - 3) * 0.28f
                val travel = (18f + (i % 4) * 14f).dp.toPx() * life
                val sx = bladeX - dirSign * cos(spreadRad) * travel
                val sy = bladeY + sin(spreadRad) * travel - (life * life * 16.dp.toPx())
                val alpha = (1f - life).coerceIn(0f, 1f)
                val sparkColor = when (i % 3) {
                    0 -> Color.White
                    1 -> ChampagneGoldLight
                    else -> aquaGlow
                }
                drawCircle(
                    color = sparkColor.copy(alpha = alpha),
                    radius = (3.4f * (1f - life * 0.35f)).dp.toPx(),
                    center = Offset(sx, sy),
                )
            }
        }

        // Gliding 3D Electric Manta Sprite sweeping smoothly across the row
        Image(
            painter = painterResource(id = R.drawable.sym_coral_manta),
            contentDescription = "Electric Manta Current",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(bladeSizeDp)
                .offset {
                    val waveY = (sin(sparkPhase * 2.0 * PI) * 5.0).roundToInt()
                    IntOffset(
                        x = (bladeX - bladeSizePx * 0.5f).roundToInt(),
                        y = (bladeY - bladeSizePx * 0.5f).roundToInt() + waveY,
                    )
                }
                .graphicsLayer {
                    val scale = 1.06f + sin(clampedP * PI).toFloat() * 0.14f
                    scaleX = if (sweep.directionRight) scale else -scale
                    scaleY = scale
                    rotationZ = sin(bladeSpin * PI / 180.0).toFloat() * 6f
                },
        )

        // Compact non-blocking live banner pill so the upgraded reef cells remain 100% visible!
        val dirArrow = if (sweep.directionRight) "SWEEPING RIGHT →" else "← SWEEPING LEFT"
        Box(
            modifier = Modifier
                .align(if (sweep.row == 0) Alignment.BottomCenter else Alignment.TopCenter)
                .padding(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF04202C), Color(0xFF0F766E), Color(0xFF04202C))))
                .border(1.5.dp, ChampagneGoldLight, RoundedCornerShape(999.dp))
                .padding(horizontal = 14.dp, vertical = 4.dp),
        ) {
            Text(
                text = if (sweep.isSuper) "✦ 5×6 SUPER MANTA • $dirArrow" else "✦ MANTA CURRENT • $dirArrow",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                ),
                color = ChampagneGoldLight,
            )
        }
    }
}

/**
 * Live On-Reel Mega Hard Hat Stamp Overlay: drops a massive 3D Hard Hat onto the exact
 * 3x3 or 3x4 center reel block with golden shockwave rings directly over the live grid!
 */
@Composable
fun OnReelWolfMegaHatStampOverlay(
    targetCells: List<Int>,
    isSuper: Boolean,
    rows: Int,
    cols: Int = 5,
    modifier: Modifier = Modifier,
) {
    if (targetCells.isEmpty()) return
    val stampAnim = remember(targetCells) { Animatable(0f) }
    LaunchedEffect(targetCells) {
        stampAnim.snapTo(0f)
        stampAnim.animateTo(1f, animationSpec = tween(900, easing = FastOutSlowInEasing))
    }
    val p = stampAnim.value

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val colW = widthPx / cols.toFloat()
        val rowH = heightPx / rows.coerceAtLeast(1).toFloat()

        val avgCol = targetCells.map { it % cols }.average().toFloat()
        val avgRow = targetCells.map { it / cols }.average().toFloat()
        val cx = colW * (avgCol + 0.5f)
        val cy = rowH * (avgRow + 0.5f)
        val hatSizeDp = if (isSuper) 172.dp else 154.dp
        val hatSizePx = with(density) { hatSizeDp.toPx() }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val waveAlpha = (1f - p).coerceIn(0f, 1f)
            if (p > 0.25f) {
                val ringP = ((p - 0.25f) / 0.75f).coerceIn(0f, 1f)
                drawCircle(
                    color = ChampagneGoldLight.copy(alpha = (1f - ringP) * 0.9f),
                    radius = colW * (0.6f + ringP * 2.2f),
                    center = Offset(cx, cy),
                    style = Stroke(width = (6.dp.toPx() * (1f - ringP * 0.6f)).coerceAtLeast(1.5f)),
                )
                drawCircle(
                    color = MoltenAmber.copy(alpha = (1f - ringP) * 0.6f),
                    radius = colW * (0.3f + ringP * 1.6f),
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
            // Radial burst sparks on impact
            for (i in 0 until 14) {
                val angle = (i * (360.0 / 14.0)) * PI / 180.0
                val dist = colW * (0.4f + p * 1.9f)
                drawCircle(
                    color = (if (i % 2 == 0) ChampagneGoldLight else MoltenAmber).copy(alpha = waveAlpha),
                    radius = (3.4f * (1f - p * 0.4f)).dp.toPx(),
                    center = Offset(cx + cos(angle).toFloat() * dist, cy + sin(angle).toFloat() * dist),
                )
            }
        }

        val slamScale = if (p < 0.30f) {
            2.15f - (p / 0.30f) * 1.12f
        } else {
            1.03f + sin((p - 0.30f) * 14f) * 0.04f * (1f - p)
        }
        val hatAlpha = if (p > 0.78f) ((1f - p) / 0.22f).coerceIn(0f, 1f) else 1f

        Image(
            painter = painterResource(id = R.drawable.sym_coral_pearl),
            contentDescription = "Giant Pearl Shell Stamp",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(hatSizeDp)
                .offset {
                    IntOffset(
                        x = (cx - hatSizePx * 0.5f).roundToInt(),
                        y = (cy - hatSizePx * 0.5f).roundToInt(),
                    )
                }
                .graphicsLayer {
                    scaleX = slamScale
                    scaleY = slamScale
                    alpha = hatAlpha
                },
        )
    }
}

/**
 * Live On-Reel Mansions Drop Overlay: beams crimson-gold vertical spotlights onto target cells
 * as Brick Mansion borders ignite around every cell!
 */
@Composable
fun OnReelWolfMansionDropOverlay(
    targetCells: List<Int>,
    rows: Int,
    cols: Int = 5,
    modifier: Modifier = Modifier,
) {
    if (targetCells.isEmpty()) return
    val beamAnim = remember(targetCells) { Animatable(0f) }
    LaunchedEffect(targetCells) {
        beamAnim.snapTo(0f)
        beamAnim.animateTo(1f, animationSpec = tween(820, easing = FastOutSlowInEasing))
    }
    val p = beamAnim.value
    val fade = sin(p * PI).toFloat().coerceIn(0f, 1f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val colW = size.width / cols.toFloat()
        val rowH = size.height / rows.coerceAtLeast(1).toFloat()
        targetCells.forEach { idx ->
            val c = idx % cols
            val r = idx / cols
            val cx = colW * (c + 0.5f)
            val cy = rowH * (r + 0.5f)
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0xFF2DD4BF).copy(alpha = 0.40f * fade), ChampagneGoldLight.copy(alpha = 0.58f * fade), Color.Transparent),
                    startY = 0f,
                    endY = cy + rowH * 0.5f,
                ),
                topLeft = Offset(cx - colW * 0.36f, 0f),
                size = Size(colW * 0.72f, cy + rowH * 0.5f),
            )
            drawCircle(
                color = ChampagneGoldLight.copy(alpha = (1f - p) * 0.85f),
                radius = colW * (0.25f + p * 0.52f),
                center = Offset(cx, cy),
                style = Stroke(width = 2.5.dp.toPx()),
            )
        }
    }
}

/**
 * Live On-Reel Brick Overflow Energy Arcs: when a Hard Hat lands on an already-Brick cell,
 * launches a glowing crimson-gold orb along a parabolic Bezier curve directly to the neighbor cell!
 */
@Composable
fun OnReelWolfOverflowArcsOverlay(
    arcs: List<WolfOverflowArc>,
    rows: Int,
    cols: Int = 5,
    modifier: Modifier = Modifier,
) {
    if (arcs.isEmpty()) return
    val progress = remember(arcs) { Animatable(0f) }
    LaunchedEffect(arcs) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(560, easing = FastOutSlowInEasing))
    }
    val t = progress.value

    Canvas(modifier = modifier.fillMaxSize()) {
        val colW = size.width / cols.toFloat()
        val rowH = size.height / rows.coerceAtLeast(1).toFloat()

        arcs.forEach { arc ->
            val from = Offset(colW * ((arc.fromCell % cols) + 0.5f), rowH * ((arc.fromCell / cols) + 0.5f))
            val to = Offset(colW * ((arc.toCell % cols) + 0.5f), rowH * ((arc.toCell / cols) + 0.5f))
            val ctrl = Offset((from.x + to.x) * 0.5f, minOf(from.y, to.y) - rowH * 0.75f)

            val inv = 1f - t
            val headX = inv * inv * from.x + 2f * inv * t * ctrl.x + t * t * to.x
            val headY = inv * inv * from.y + 2f * inv * t * ctrl.y + t * t * to.y

            val prevT = (t - 0.18f).coerceAtLeast(0f)
            val pInv = 1f - prevT
            val tailX = pInv * pInv * from.x + 2f * pInv * prevT * ctrl.x + prevT * prevT * to.x
            val tailY = pInv * pInv * from.y + 2f * pInv * prevT * ctrl.y + prevT * prevT * to.y

            val alpha = sin(t * PI).toFloat().coerceIn(0.25f, 1f)
            drawLine(
                brush = Brush.linearGradient(
                    listOf(Color.Transparent, RubyGlow.copy(alpha = alpha), ChampagneGoldLight),
                    start = Offset(tailX, tailY),
                    end = Offset(headX, headY),
                ),
                start = Offset(tailX, tailY),
                end = Offset(headX, headY),
                strokeWidth = 5.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = 6.dp.toPx(),
                center = Offset(headX, headY),
            )
            drawCircle(
                color = ChampagneGoldLight.copy(alpha = alpha * 0.65f),
                radius = 12.dp.toPx(),
                center = Offset(headX, headY),
            )
        }
    }
}

/**
 * Live On-Reel Dragon Ember-to-Pot Flight Arcs:
 * Landed Fireballs launch blazing Crimson, Jade, or Gold ember comets arcing smoothly
 * upward out of the reel window into the corresponding Metamorphic Pot in the top bar!
 */
@Composable
fun OnReelDragonEmberFlightOverlay(
    flights: List<DragonEmberFlight>,
    rows: Int = 3,
    cols: Int = 5,
    modifier: Modifier = Modifier,
) {
    if (flights.isEmpty()) return
    val progress = remember(flights) { Animatable(0f) }
    LaunchedEffect(flights) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(580, easing = FastOutSlowInEasing))
    }
    val p = progress.value

    Canvas(modifier = modifier.fillMaxSize()) {
        val colW = size.width / cols.toFloat()
        val rowH = size.height / rows.coerceAtLeast(1).toFloat()

        flights.forEachIndexed { idx, flight ->
            val stagger = (idx * 0.08f).coerceAtMost(0.24f)
            val t = ((p - stagger) / (1f - stagger)).coerceIn(0f, 1f)
            if (t <= 0f || t >= 1f) return@forEachIndexed

            val start = Offset(colW * ((flight.fromCell % cols) + 0.5f), rowH * ((flight.fromCell / cols) + 0.5f))
            val targetXFrac = when (flight.targetPot) {
                DragonPotType.CRIMSON_EXPAND -> 0.17f
                DragonPotType.JADE_POWER_ORBS -> 0.50f
                DragonPotType.GOLD_JACKPOT_PICK -> 0.83f
            }
            val end = Offset(size.width * targetXFrac, -14.dp.toPx())
            val ctrl = Offset(
                x = (start.x + end.x) * 0.5f + (if (idx % 2 == 0) 36.dp.toPx() else -36.dp.toPx()),
                y = start.y * 0.35f,
            )

            val inv = 1f - t
            val hx = inv * inv * start.x + 2f * inv * t * ctrl.x + t * t * end.x
            val hy = inv * inv * start.y + 2f * inv * t * ctrl.y + t * t * end.y

            val prevT = (t - 0.22f).coerceAtLeast(0f)
            val pInv = 1f - prevT
            val tx = pInv * pInv * start.x + 2f * pInv * prevT * ctrl.x + prevT * prevT * end.x
            val ty = pInv * pInv * start.y + 2f * pInv * prevT * ctrl.y + prevT * prevT * end.y

            val emberColor = when (flight.targetPot) {
                DragonPotType.CRIMSON_EXPAND -> RubyGlow
                DragonPotType.JADE_POWER_ORBS -> EmeraldWin
                DragonPotType.GOLD_JACKPOT_PICK -> ChampagneGoldLight
            }

            drawLine(
                brush = Brush.linearGradient(
                    listOf(Color.Transparent, emberColor.copy(alpha = 0.85f), Color.White),
                    start = Offset(tx, ty),
                    end = Offset(hx, hy),
                ),
                start = Offset(tx, ty),
                end = Offset(hx, hy),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.White, emberColor, Color.Transparent),
                    center = Offset(hx, hy),
                    radius = 16.dp.toPx(),
                ),
                radius = 16.dp.toPx(),
                center = Offset(hx, hy),
            )
        }
    }
}

/**
 * Live On-Reel Imperial Expanding Full-Reel Wild Beam Rise:
 * Shoots champagne-gold vertical spotlight columns from center across the entire reel height
 * with gilded stardust particles right before Noir VIP Free Spins wins evaluate!
 */
@Composable
fun OnReelImperialExpandingWildOverlay(
    expandingCols: Set<Int>,
    cols: Int = 5,
    modifier: Modifier = Modifier,
) {
    if (expandingCols.isEmpty()) return
    val beamAnim = remember(expandingCols) { Animatable(0f) }
    LaunchedEffect(expandingCols) {
        beamAnim.snapTo(0f)
        beamAnim.animateTo(1f, animationSpec = tween(680, easing = FastOutSlowInEasing))
    }
    val p = beamAnim.value
    val halfReach = (p * 1.25f).coerceIn(0f, 1f)
    val glowAlpha = sin(p * PI).toFloat().coerceIn(0f, 1f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val colW = size.width / cols.toFloat()
        val midY = size.height * 0.5f

        expandingCols.forEach { col ->
            val left = colW * col + 3.dp.toPx()
            val w = (colW - 6.dp.toPx()).coerceAtLeast(4f)
            val topY = midY * (1f - halfReach)
            val beamH = size.height * halfReach

            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(
                        ChampagneGold.copy(alpha = 0.15f * glowAlpha),
                        ChampagneGoldLight.copy(alpha = 0.65f * glowAlpha),
                        Color.White.copy(alpha = 0.78f * glowAlpha),
                        ChampagneGoldLight.copy(alpha = 0.65f * glowAlpha),
                        ChampagneGold.copy(alpha = 0.15f * glowAlpha),
                    ),
                    startX = left,
                    endX = left + w,
                ),
                topLeft = Offset(left, topY),
                size = Size(w, beamH),
            )

            // Vertical gilded rail borders shooting up and down
            drawLine(
                color = ChampagneGoldLight.copy(alpha = glowAlpha),
                start = Offset(left + 2.dp.toPx(), topY),
                end = Offset(left + 2.dp.toPx(), topY + beamH),
                strokeWidth = 2.5.dp.toPx(),
            )
            drawLine(
                color = ChampagneGoldLight.copy(alpha = glowAlpha),
                start = Offset(left + w - 2.dp.toPx(), topY),
                end = Offset(left + w - 2.dp.toPx(), topY + beamH),
                strokeWidth = 2.5.dp.toPx(),
            )

            // Rising champagne stardust specks inside the column
            for (i in 0 until 10) {
                val sx = left + ((i * 29 + 11) % 80 + 10) / 100f * w
                val sy = topY + ((i * 37 + (p * 120).toInt()) % 100) / 100f * beamH
                drawCircle(
                    color = (if (i % 2 == 0) Color.White else ChampagneGoldLight).copy(alpha = glowAlpha),
                    radius = (2f + (i % 3)).dp.toPx(),
                    center = Offset(sx, sy),
                )
            }
        }
    }
}

/**
 * Live On-Reel Zeus Orb-to-Pedestal Lightning Flight Overlay!
 * Launches jagged sapphire-and-gold lightning arcs carrying glowing multiplier orb pills
 * sequentially from each landed LIGHTNING_ORB cell straight up into the Global Multiplier Pedestal!
 */
@Composable
fun OnReelZeusOrbFlightOverlay(
    activeFlight: ZeusOrbFlight,
    rows: Int = 5,
    cols: Int = 6,
    modifier: Modifier = Modifier,
) {
    val flightAnim = remember(activeFlight) { Animatable(0f) }
    LaunchedEffect(activeFlight) {
        flightAnim.snapTo(0f)
        flightAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(420, easing = FastOutSlowInEasing),
        )
    }
    val t = flightAnim.value

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val colW = widthPx / cols.toFloat()
        val rowH = heightPx / rows.toFloat()

        val start = Offset(
            x = colW * ((activeFlight.fromCell % cols) + 0.5f),
            y = rowH * ((activeFlight.fromCell / cols) + 0.5f),
        )
        val end = Offset(x = widthPx * 0.5f, y = 4f)
        val curX = start.x + (end.x - start.x) * t
        val curY = start.y + (end.y - start.y) * t

        Canvas(modifier = Modifier.fillMaxSize()) {
            val jitter = if ((t * 12).toInt() % 2 == 0) 14.dp.toPx() else -14.dp.toPx()
            val mid1 = Offset(
                start.x + (curX - start.x) * 0.35f + jitter,
                start.y + (curY - start.y) * 0.35f,
            )
            val mid2 = Offset(
                start.x + (curX - start.x) * 0.70f - jitter * 0.8f,
                start.y + (curY - start.y) * 0.70f,
            )
            val boltPath = Path().apply {
                moveTo(start.x, start.y)
                lineTo(mid1.x, mid1.y)
                lineTo(mid2.x, mid2.y)
                lineTo(curX, curY)
            }
            val alpha = (1f - t * 0.35f).coerceIn(0.25f, 1f)
            drawPath(
                path = boltPath,
                color = SapphireLightning.copy(alpha = alpha * 0.85f),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
            )
            drawPath(
                path = boltPath,
                color = Color.White.copy(alpha = alpha),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
            )
            // Top impact burst as the orb slams into the Global Multiplier Pedestal
            if (t > 0.72f) {
                val burstP = ((t - 0.72f) / 0.28f).coerceIn(0f, 1f)
                drawCircle(
                    color = ChampagneGoldLight.copy(alpha = (1f - burstP) * 0.9f),
                    radius = (18f + burstP * 44f).dp.toPx(),
                    center = end,
                    style = Stroke(width = 3.5.dp.toPx()),
                )
            }
        }

        // Flying Glowing Multiplier Pill streaking straight into the pedestal!
        val pillScale = 1.0f + sin(t * PI).toFloat() * 0.32f
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (curX - with(density) { 28.dp.toPx() }).roundToInt(),
                        y = (curY - with(density) { 14.dp.toPx() }).roundToInt(),
                    )
                }
                .graphicsLayer {
                    scaleX = pillScale
                    scaleY = pillScale
                }
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF1A103D), Color(0xFF8B5CF6), Color(0xFF1A103D))))
                .border(2.dp, ChampagneGoldLight, RoundedCornerShape(999.dp))
                .padding(horizontal = 10.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "✦+${activeFlight.multiplierValue}×",
                style = TabularMoneyStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Black),
                color = ChampagneGoldLight,
            )
        }
    }
}

/**
 * Sunken Coral Kingdom: On-Reel Tidal Surge Rescue Shimmer!
 * Highlights cells transforming into fresh Treasure Pearls when a lone Golden Manta triggers Tidal Surge.
 */
@Composable
fun OnReelCoralTidalSurgeOverlay(
    surgeCells: Set<Int>,
    rows: Int = 3,
    cols: Int = 5,
    modifier: Modifier = Modifier,
) {
    if (surgeCells.isEmpty()) return
    val infinite = rememberInfiniteTransition(label = "coral_tidal_surge")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(460, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "surge_pulse",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val colW = size.width / cols.toFloat()
        val rowH = size.height / rows.coerceAtLeast(1).toFloat()
        val inset = 3.dp.toPx()

        surgeCells.forEach { cellIdx ->
            val col = cellIdx % cols
            val row = cellIdx / cols
            val left = col * colW + inset
            val top = row * rowH + inset
            val w = (colW - inset * 2f).coerceAtLeast(4f)
            val h = (rowH - inset * 2f).coerceAtLeast(4f)
            val center = Offset(colW * (col + 0.5f), rowH * (row + 0.5f))

            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF2DD4BF).copy(alpha = 0.55f * (0.6f + 0.4f * pulse)),
                        Color(0xFF0EA5E9).copy(alpha = 0.25f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = maxOf(w, h) * 0.72f,
                ),
                topLeft = Offset(left, top),
                size = Size(w, h),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
            )
            drawRoundRect(
                color = Color(0xFF2DD4BF).copy(alpha = 0.75f + 0.25f * pulse),
                topLeft = Offset(left, top),
                size = Size(w, h),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                style = Stroke(width = 3.dp.toPx()),
            )
        }
    }
}

/**
 * Sunken Coral Kingdom: On-Reel Pearl-to-Manta Cash-Collect Beam Sweep!
 * Draws a luminous aqua-gold current arcing from the active Treasure Pearl into the Golden Manta Collector,
 * carrying a floating "+$XX.XX" (or "★ JACKPOT!") prize pill.
 */
@Composable
fun OnReelCoralCollectBeamOverlay(
    activeBeam: CoralCollectBeam,
    sweepTotalCents: Long,
    activeMultiplier: Int,
    rows: Int = 3,
    cols: Int = 5,
    modifier: Modifier = Modifier,
) {
    val progress = remember(activeBeam) { Animatable(0f) }
    LaunchedEffect(activeBeam) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing))
    }
    val t = progress.value
    val isJackpot = activeBeam.jackpotTier != null
    val beamAccent = when (activeBeam.jackpotTier) {
        JackpotTier.GRAND -> Color(0xFFFF4D6D)
        JackpotTier.MAJOR -> ChampagneGoldLight
        JackpotTier.MINOR -> Color(0xFFC084FC)
        JackpotTier.MINI -> Color(0xFF38BDF8)
        null -> Color(0xFF2DD4BF)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val colW = widthPx / cols.toFloat()
        val rowH = heightPx / rows.coerceAtLeast(1).toFloat()

        val start = Offset(
            x = colW * ((activeBeam.pearlCell % cols) + 0.5f),
            y = rowH * ((activeBeam.pearlCell / cols) + 0.5f),
        )
        val end = Offset(
            x = colW * ((activeBeam.mantaCell % cols) + 0.5f),
            y = rowH * ((activeBeam.mantaCell / cols) + 0.5f),
        )
        val ctrl = Offset(
            x = (start.x + end.x) * 0.5f,
            y = minOf(start.y, end.y) - with(density) { 26.dp.toPx() },
        )
        val inv = 1f - t
        val curX = inv * inv * start.x + 2f * inv * t * ctrl.x + t * t * end.x
        val curY = inv * inv * start.y + 2f * inv * t * ctrl.y + t * t * end.y

        Canvas(modifier = Modifier.fillMaxSize()) {
            // Luminous highlight ring around the Pearl being swept
            drawCircle(
                color = beamAccent.copy(alpha = (1f - t * 0.4f) * 0.9f),
                radius = minOf(colW, rowH) * 0.40f,
                center = start,
                style = Stroke(width = 3.dp.toPx()),
            )
            // Luminous target ring around the Golden Manta Collector
            drawCircle(
                color = ChampagneGoldLight.copy(alpha = 0.55f + 0.45f * t),
                radius = minOf(colW, rowH) * (0.34f + 0.12f * t),
                center = end,
                style = Stroke(width = 3.5.dp.toPx()),
            )
            // Curved beam trail from Pearl to Manta
            val beamPath = Path().apply {
                moveTo(start.x, start.y)
                quadraticTo(ctrl.x, ctrl.y, curX, curY)
            }
            drawPath(
                path = beamPath,
                color = beamAccent.copy(alpha = 0.42f),
                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
            )
            drawPath(
                path = beamPath,
                color = Color.White.copy(alpha = 0.92f),
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round),
            )
            // Radiant orb head
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, beamAccent, Color.Transparent),
                    center = Offset(curX, curY),
                    radius = 18.dp.toPx(),
                ),
                radius = 18.dp.toPx(),
                center = Offset(curX, curY),
            )
        }

        // Gliding cash / jackpot badge along the sweep beam
        val pillLabel = if (isJackpot) {
            "★ ${activeBeam.jackpotTier!!.label} +${CurrencyFormatter.formatCompactDollars(activeBeam.multipliedCents)}"
        } else {
            val multNote = if (activeMultiplier > 1) " (${activeMultiplier}×)" else ""
            "+${CurrencyFormatter.formatCompactDollars(activeBeam.multipliedCents)}$multNote"
        }
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (curX - with(density) { 42.dp.toPx() }).roundToInt().coerceIn(4, (widthPx - 96).roundToInt().coerceAtLeast(4)),
                        y = (curY - with(density) { 16.dp.toPx() }).roundToInt().coerceIn(4, (heightPx - 32).roundToInt().coerceAtLeast(4)),
                    )
                }
                .clip(RoundedCornerShape(999.dp))
                .background(
                    if (isJackpot) Brush.horizontalGradient(listOf(Color(0xFF4C0519), Color(0xFF9F1239)))
                    else Brush.horizontalGradient(listOf(Color(0xFF042F2E), Color(0xFF0F766E)))
                )
                .border(1.5.dp, if (isJackpot) ChampagneGoldLight else beamAccent, RoundedCornerShape(999.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
                .testTag("coral_collect_beam_pill"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = pillLabel,
                style = TabularMoneyStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
                color = ChampagneGoldLight,
                maxLines = 1,
            )
        }

        // Running spin sweep accumulator pill at top center
        if (sweepTotalCents > 0L) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xEE041E28))
                    .border(1.5.dp, Color(0xFF2DD4BF), RoundedCornerShape(999.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "✦ COLLECTING: ${CurrencyFormatter.formatDollars(sweepTotalCents)}",
                    style = TabularMoneyStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
                    color = ChampagneGoldLight,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Sunken Coral Kingdom: 4-Stage Tidal Collector Trail Header Bar!
 * - Base Game: compact, readable preview showing "3+ MANTAS = 10–20 CASH-COLLECT SPINS" + stage pills (1×→2×→3×→10×).
 * - Cash-Collect Free Spins: live 12-pip Manta Trail ([••••] 2× +10 | [••••] 3× +10 | [••••] 10× +10),
 *   remaining spins, active multiplier, total bonus won, and NORMAL/FAST speed toggle!
 */
@Composable
fun CoralTidalTrailHeaderBar(
    coralState: CoralCashCollectState?,
    isFastMode: Boolean,
    onToggleFastMode: () -> Unit,
    onTapGuide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tealAccent = Color(0xFF2DD4BF)
    val deepReefBg = Brush.horizontalGradient(
        listOf(Color(0xEE031A24), Color(0xEE07323F), Color(0xEE031A24))
    )

    if (coralState == null) {
        // Clean, uncluttered Base-Game Preview Bar (min 48dp touch height for accessibility)
        Row(
            modifier = modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(deepReefBg)
                .border(1.dp, tealAccent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                .clickable(onClick = onTapGuide)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("coral_tidal_trail_preview"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.prop_coral_tidal_manta),
                    contentDescription = "Golden Manta Collector",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "PEARL CASH-COLLECT • 243 WAYS",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                        ),
                        color = tealAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "3+ Mantas = 10–20 Free Spins • Trail up to 10×!",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = IvoryText.copy(alpha = 0.90f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("1×", "2×", "3×", "10×").forEachIndexed { idx, tag ->
                    val highlight = idx == 3
                    Text(
                        text = tag,
                        style = TabularMoneyStyle.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Black),
                        color = if (highlight) VelvetAbyss else ChampagneGoldLight,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (highlight) ChampagneGoldLight else Color(0xFF0A2A36))
                            .border(0.8.dp, if (highlight) ChampagneGoldLight else tealAccent.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                    )
                }
            }
        }
        return
    }

    // Active Cash-Collect Free Spins HUD with live 12-pip 4-Stage Tidal Collector Trail!
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(deepReefBg)
            .border(1.5.dp, tealAccent, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("coral_tidal_trail_active_hud"),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        // Row 1: Spins Left • Active Multiplier • Bonus Win • Speed Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.prop_coral_tidal_manta),
                    contentDescription = "Golden Manta Collector",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = "${coralState.spinsLeft} SPINS",
                    style = TabularMoneyStyle.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Black),
                    color = VelvetAbyss,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(tealAccent)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                )
                Text(
                    text = "${coralState.activeMultiplier}× CASH",
                    style = TabularMoneyStyle.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Black),
                    color = VelvetAbyss,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ChampagneGoldLight)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = CurrencyFormatter.formatDollars(coralState.accumulatedWinCents),
                    style = TabularMoneyStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Black),
                    color = EmeraldWin,
                )
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isFastMode) ChampagneGold.copy(alpha = 0.28f) else Color(0xFF0A2A36))
                        .border(1.dp, if (isFastMode) ChampagneGoldLight else tealAccent.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleFastMode)
                        .padding(horizontal = 7.dp, vertical = 4.dp)
                        .testTag("coral_bonus_speed_toggle"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isFastMode) "⚡FAST" else "1× PACE",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                        color = if (isFastMode) ChampagneGoldLight else IvoryText,
                    )
                }
            }
        }

        // Row 2: 4-Stage 12-Pip Tidal Collector Trail (3 segments × 4 Manta pips → 2×, 3×, 10× +10 Spins!)
        val milestones = listOf(
            Triple(4, "2×", "+10"),
            Triple(8, "3×", "+10"),
            Triple(12, "10×", "+10"),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            milestones.forEachIndexed { segIdx, (threshold, multLabel, spinsLabel) ->
                val segStart = segIdx * 4
                val reached = coralState.mantasCollected >= threshold
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    // 4 Manta Pips in this stage
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (p in 1..4) {
                            val filled = coralState.mantasCollected >= (segStart + p)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        if (filled) Brush.horizontalGradient(listOf(tealAccent, ChampagneGoldLight))
                                        else Brush.horizontalGradient(listOf(Color(0xFF0A2430), Color(0xFF0E3140)))
                                    )
                                    .border(
                                        width = 0.8.dp,
                                        color = if (filled) Color.White.copy(alpha = 0.85f) else tealAccent.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(999.dp),
                                    ),
                            )
                        }
                    }
                    // Milestone Unlock Badge (2× +10, 3× +10, 10× +10)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (reached) ChampagneGoldLight else Color(0xFF08222E))
                            .border(
                                width = 1.dp,
                                color = if (reached) Color.White else ChampagneGold.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(6.dp),
                            )
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "$multLabel$spinsLabel",
                            style = TabularMoneyStyle.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Black),
                            color = if (reached) VelvetAbyss else ChampagneGoldLight,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Level-Up Celebration Banner inside the HUD when crossing 4 / 8 / 12 Mantas!
        coralState.levelUpBanner?.let { banner ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF065F46), Color(0xFF0D9488), Color(0xFF065F46))))
                    .border(1.dp, ChampagneGoldLight, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = banner,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
                    color = ChampagneGoldLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

