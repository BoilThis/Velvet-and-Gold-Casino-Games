package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.RectF
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.WheelSliceSpec
import com.example.domain.WheelThemeStyle
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldDeep
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MoltenAmber
import com.example.ui.theme.ObsidianFelt
import com.example.ui.theme.RubyGlow
import com.example.ui.theme.SapphireLightning
import com.example.ui.theme.VelvetAbyss
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetCrimsonDeep
import com.example.ui.theme.WarmSilverText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private data class WheelVisualTheme(
    val stageGradient: List<Color>,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val borderColors: List<Color>,
    val bulbAltA: Color,
    val bulbAltB: Color,
    val hubBg: Color,
    val tierTag: String,
)

private fun resolveWheelTheme(style: WheelThemeStyle, isSuperOrInner: Boolean): WheelVisualTheme = when (style) {
    WheelThemeStyle.CORAL_REEF -> WheelVisualTheme(
        stageGradient = if (isSuperOrInner) {
            listOf(Color(0xFF042636), Color(0xFF063B4B), Color(0xFF03141E))
        } else {
            listOf(Color(0xFF052432), Color(0xFF0B3942), Color(0xFF04131D))
        },
        primaryAccent = Color(0xFF2DD4BF),
        secondaryAccent = Color(0xFFFF6B6B),
        borderColors = if (isSuperOrInner) {
            listOf(Color(0xFF38BDF8), ChampagneGoldLight, Color(0xFF2DD4BF), ChampagneGoldLight)
        } else {
            listOf(Color(0xFF2DD4BF), ChampagneGold, Color(0xFFFF6B6B))
        },
        bulbAltA = Color(0xFF2DD4BF),
        bulbAltB = ChampagneGoldLight,
        hubBg = Color(0xFF052633),
        tierTag = "★ ABYSSAL 5×6 SUPER WHEEL ★",
    )
    WheelThemeStyle.VENETIAN_PALAZZO -> WheelVisualTheme(
        stageGradient = if (isSuperOrInner) {
            listOf(Color(0xFF1F0C3D), Color(0xFF470D2A), Color(0xFF13061C))
        } else {
            listOf(Color(0xFF2D0B28), Color(0xFF47102A), Color(0xFF140717))
        },
        primaryAccent = ChampagneGoldLight,
        secondaryAccent = Color(0xFFFB7185),
        borderColors = if (isSuperOrInner) {
            listOf(Color(0xFFC084FC), ChampagneGoldLight, Color(0xFFFB7185), ChampagneGoldLight)
        } else {
            listOf(ChampagneGoldLight, Color(0xFFFB7185), ChampagneGold)
        },
        bulbAltA = ChampagneGoldLight,
        bulbAltB = Color(0xFFFB7185),
        hubBg = Color(0xFF26091F),
        tierTag = "★ INNER ASTRAL PALAZZO WHEEL ★",
    )
    WheelThemeStyle.BOUTIQUE_DAILY -> WheelVisualTheme(
        stageGradient = listOf(Color(0xFF0E1B30), Color(0xFF1E1438), Color(0xFF0A0D18)),
        primaryAccent = ChampagneGoldLight,
        secondaryAccent = EmeraldWin,
        borderColors = listOf(ChampagneGoldLight, EmeraldWin, Color(0xFFC084FC), ChampagneGoldLight),
        bulbAltA = EmeraldWin,
        bulbAltB = ChampagneGoldLight,
        hubBg = Color(0xFF10192D),
        tierTag = "★ BOUTIQUE VIP BONUS WHEEL ★",
    )
}

/**
 * High-Drama, Realm-Themed Multi-Pointer & 2-Tier Prize Wheel Overlay:
 * - Renders cached custom 3D artwork medallions directly on every single wheel wedge
 * - Theme-matched ambient stage (Coral bubbles & caustics, Venetian spotlights & clockwork gears, Boutique stardust)
 * - 3-phase theatrical spin: Back-pull recoil wind-up -> High-speed spin -> Final 2-wedge "Peg Creep" near-miss
 * - Live enlarged "Under Pointer" tension crest tracking each slice passing the top pointer
 * - Explosive win shockwave & multi-pointer equation breakdown
 */
@Composable
fun InteractiveWheelOverlay(
    title: String,
    subtitle: String,
    slices: List<WheelSliceSpec>,
    targetSliceIndex: Int,
    @DrawableRes centerIconResId: Int = R.drawable.sym_masq_wheel,
    themeStyle: WheelThemeStyle = WheelThemeStyle.VENETIAN_PALAZZO,
    activePointerCount: Int = 1,
    wheelMultiplier: Int = 1,
    isSuperOrInnerTier: Boolean = false,
    onPegCrossed: (speedRatio: Float) -> Unit,
    onSpinCompleted: (WheelSliceSpec) -> Unit,
    onMultiPointerCompleted: ((List<WheelSliceSpec>) -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    if (slices.isEmpty()) return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val visualTheme = remember(themeStyle, isSuperOrInnerTier) { resolveWheelTheme(themeStyle, isSuperOrInnerTier) }

    // Decode & cache every wedge's custom 3D drawable icon once for silky 60fps canvas rendering
    val sliceBitmaps = remember(slices) {
        val map = mutableMapOf<Int, Bitmap>()
        val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
        slices.forEach { s ->
            if (s.iconResId != 0 && s.iconResId !in map) {
                runCatching {
                    BitmapFactory.decodeResource(context.resources, s.iconResId, opts)
                }.getOrNull()?.let { bmp -> map[s.iconResId] = bmp }
            }
        }
        map
    }

    val rotationAnim = remember { Animatable(0f) }
    val winBurstAnim = remember { Animatable(0f) }
    val wheelZoomAnim = remember { Animatable(1f) }
    var hasSpun by remember { mutableStateOf(false) }
    var isSpinning by remember { mutableStateOf(false) }
    var isNearMissCreep by remember { mutableStateOf(false) }
    var landedSlices by remember { mutableStateOf<List<WheelSliceSpec>>(emptyList()) }
    var revealedPointerCount by remember { mutableIntStateOf(0) }
    var skipPauseRequested by remember { mutableStateOf(false) }
    var lastPegBucket by remember { mutableIntStateOf(-1) }
    var flapperKick by remember { mutableFloatStateOf(0f) }
    var sparkBurstAlpha by remember { mutableFloatStateOf(0f) }
    var suspenseShake by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(title, slices, targetSliceIndex) {
        rotationAnim.snapTo(0f)
        winBurstAnim.snapTo(0f)
        wheelZoomAnim.snapTo(1f)
        hasSpun = false
        isSpinning = false
        isNearMissCreep = false
        landedSlices = emptyList()
        revealedPointerCount = 0
        skipPauseRequested = false
        lastPegBucket = -1
        flapperKick = 0f
        sparkBurstAlpha = 0f
        suspenseShake = 0f
    }

    val clampedPointers = activePointerCount.coerceIn(1, 3)
    val pointerAngles = remember(clampedPointers) {
        when (clampedPointers) {
            1 -> listOf(270f)
            2 -> listOf(270f, 180f)
            else -> listOf(270f, 180f, 0f)
        }
    }

    val infinite = rememberInfiniteTransition(label = "wheel_theater")
    val spotlightAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(if (isNearMissCreep) 5_500 else 12_000, easing = LinearEasing), RepeatMode.Restart),
        label = "spotlight_rot",
    )
    val ambientPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6_000, easing = LinearEasing), RepeatMode.Restart),
        label = "wheel_ambient",
    )
    val bulbPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(
                durationMillis = when {
                    landedSlices.isNotEmpty() -> 320
                    isNearMissCreep -> 240
                    isSpinning -> 420
                    else -> 1400
                },
                easing = LinearEasing,
            ),
            RepeatMode.Restart,
        ),
        label = "bulb_phase",
    )

    val winnerScale by animateFloatAsState(
        targetValue = if (landedSlices.isNotEmpty()) 1.05f else 0.94f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "winner_badge_scale",
    )

    val sliceSweep = 360f / slices.size
    val safeTarget = targetSliceIndex.coerceIn(0, slices.lastIndex)

    // Determine which slice is currently passing directly underneath the Top Pointer (270°)
    val currentTopSlice = remember(rotationAnim.value, slices) {
        val localDeg = ((270f - rotationAnim.value) % 360f + 360f) % 360f
        val idx = (localDeg / sliceSweep).toInt().coerceIn(0, slices.lastIndex)
        slices[idx]
    }

    fun launchWheel(extraBoostTurns: Int = 0) {
        if (hasSpun || isSpinning) return
        hasSpun = true
        isSpinning = true
        isNearMissCreep = false
        skipPauseRequested = false
        scope.launch {
            val targetCenterDeg = (safeTarget + 0.5f) * sliceSweep
            val desiredMod = (270f - targetCenterDeg + 360f) % 360f
            val totalTurns = 6 + extraBoostTurns.coerceIn(0, 2)
            val finalAngle = totalTurns * 360f + desiredMod

            // Phase 1: Crisp mechanical back-pull wind-up (-12°)
            rotationAnim.animateTo(
                targetValue = -12f,
                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
            )

            // Phase 2: One continuous, natural casino-wheel deceleration straight into the winning wedge
            // (Zero cross-wedge fake-out pause, zero dramatic switch to the next option!)
            var prevDeg = rotationAnim.value
            val spinDurationMs = 3_950 + extraBoostTurns * 260
            rotationAnim.animateTo(
                targetValue = finalAngle,
                animationSpec = tween(
                    durationMillis = spinDurationMs,
                    easing = CubicBezierEasing(0.10f, 0.90f, 0.22f, 1.0f),
                ),
            ) {
                val curDeg = value
                val remaining = (finalAngle - curDeg).coerceAtLeast(0f)
                isNearMissCreep = remaining < sliceSweep * 1.15f && remaining > 1.5f
                val bucket = floor((curDeg / sliceSweep).toDouble()).toInt()
                if (bucket != lastPegBucket) {
                    val delta = abs(curDeg - prevDeg)
                    val speedRatio = (delta / 14f).coerceIn(0.16f, 1f)
                    lastPegBucket = bucket
                    flapperKick = -24f * speedRatio
                    sparkBurstAlpha = (0.40f + speedRatio * 0.55f).coerceIn(0f, 1f)
                    onPegCrossed(speedRatio)
                }
                prevDeg = curDeg
            }

            flapperKick = 0f
            sparkBurstAlpha = 0f
            suspenseShake = 0f
            isNearMissCreep = false
            isSpinning = false

            // Resolve every slice sitting under an active pointer & explode radial celebration!
            val wonList = pointerAngles.map { pAngle ->
                val localDeg = ((pAngle - finalAngle) % 360f + 360f) % 360f
                val idx = (localDeg / sliceSweep).toInt().coerceIn(0, slices.lastIndex)
                slices[idx]
            }
            landedSlices = wonList
            launch {
                wheelZoomAnim.animateTo(1f, spring(dampingRatio = 0.6f))
            }
            launch {
                winBurstAnim.snapTo(0f)
                winBurstAnim.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
            }

            for (pStep in 1..wonList.size) {
                revealedPointerCount = pStep
                onPegCrossed(1.0f)
                val stepWait = if (wonList.size > 1) 780L else 1_350L
                var waited = 0L
                while (waited < stepWait && !skipPauseRequested) {
                    delay(45L)
                    waited += 45L
                }
            }
            if (wonList.size > 1 && !skipPauseRequested) {
                var tailWait = 0L
                while (tailWait < 750L && !skipPauseRequested) {
                    delay(45L)
                    tailWait += 45L
                }
            }

            if (onMultiPointerCompleted != null) {
                onMultiPointerCompleted(wonList)
            } else {
                onSpinCompleted(wonList.first())
            }
        }
    }

    LaunchedEffect(flapperKick) {
        if (flapperKick != 0f) {
            delay(80L)
            flapperKick = 0f
            sparkBurstAlpha = 0f
            suspenseShake = 0f
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = if (isNearMissCreep) 0.96f else 0.92f))
            .then(
                if (landedSlices.isNotEmpty()) {
                    Modifier.clickable { skipPauseRequested = true }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        // 1. Theme-Matched Theater Stage Backdrop (Rotating Spotlights + Coral Bubbles / Venetian Stardust)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.48f)
            val maxR = size.maxDimension * 0.85f
            rotate(degrees = spotlightAngle, pivot = center) {
                val rays = 12
                for (i in 0 until rays) {
                    val start = i * (360f / rays)
                    drawArc(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                visualTheme.primaryAccent.copy(
                                    alpha = when {
                                        landedSlices.isNotEmpty() -> 0.30f
                                        isNearMissCreep -> 0.26f
                                        else -> 0.16f
                                    }
                                ),
                                visualTheme.secondaryAccent.copy(alpha = 0.06f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = maxR,
                        ),
                        startAngle = start,
                        sweepAngle = 14f,
                        useCenter = true,
                        topLeft = Offset(center.x - maxR, center.y - maxR),
                        size = Size(maxR * 2f, maxR * 2f),
                    )
                }
            }

            // Realm-specific ambient particles floating around the wheel stage
            when (themeStyle) {
                WheelThemeStyle.CORAL_REEF -> {
                    for (i in 0 until 20) {
                        val life = (ambientPhase + i * 0.097f) % 1f
                        val bx = ((i * 53 + 7) % 100) / 100f * size.width + sin((life * 3.0 * PI + i).toDouble()).toFloat() * 14.dp.toPx()
                        val by = size.height * (1.05f - life * 1.15f)
                        val r = (3f + (i % 4) * 1.6f).dp.toPx()
                        val alpha = sin(life * PI).toFloat().coerceIn(0f, 1f) * 0.52f
                        drawCircle(visualTheme.primaryAccent.copy(alpha = alpha * 0.35f), r, Offset(bx, by))
                        drawCircle(Color.White.copy(alpha = alpha), r, Offset(bx, by), style = Stroke(1.2.dp.toPx()))
                    }
                }
                WheelThemeStyle.VENETIAN_PALAZZO, WheelThemeStyle.BOUTIQUE_DAILY -> {
                    for (i in 0 until 22) {
                        val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin((ambientPhase * 4.0 * PI + i * 0.9)).toFloat())
                        val sx = ((i * 61 + 11) % 100) / 100f * size.width
                        val sy = ((i * 41 + 9) % 100) / 100f * size.height
                        val c = if (i % 3 == 0) visualTheme.secondaryAccent else ChampagneGoldLight
                        drawCircle(c.copy(alpha = twinkle * 0.65f), (1.8f + (i % 3)).dp.toPx(), Offset(sx, sy))
                    }
                }
            }
        }

        // Confetti & Coin Fountain once winning slice(s) lock!
        if (landedSlices.isNotEmpty()) {
            GoldCoinFountainCanvas(modifier = Modifier.fillMaxSize())
        }

        Column(
            modifier = Modifier
                .padding(12.dp)
                .widthIn(max = 474.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(visualTheme.stageGradient))
                .border(
                    width = if (isSuperOrInnerTier || isNearMissCreep) 3.dp else 2.4.dp,
                    brush = Brush.linearGradient(visualTheme.borderColors),
                    shape = RoundedCornerShape(26.dp),
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (isSuperOrInnerTier) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.horizontalGradient(listOf(visualTheme.primaryAccent.copy(alpha = 0.28f), visualTheme.secondaryAccent.copy(alpha = 0.32f))))
                        .border(1.4.dp, ChampagneGoldLight, RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = visualTheme.tierTag,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.9.sp,
                        ),
                        color = ChampagneGoldLight,
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
            }

            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 21.sp),
                color = ChampagneGoldLight,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                color = WarmSilverText,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            // Active Multi-Pointer & Multiplier Boost Badges
            if (clampedPointers > 1 || wheelMultiplier > 1) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (clampedPointers > 1) {
                        WheelBoostPill(
                            text = "▼ $clampedPointers ACTIVE POINTERS",
                            accent = RubyGlow,
                        )
                    }
                    if (wheelMultiplier > 1) {
                        WheelBoostPill(
                            text = "✦ ${wheelMultiplier}× GALA MULT",
                            accent = EmeraldWin,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Live Enlarged "Under Pointer" Tension Crest (tracks every wedge passing underneath!)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isNearMissCreep) {
                            Brush.horizontalGradient(listOf(Color(0xFF4A1220), Color(0xFF6B240C), Color(0xFF4A1220)))
                        } else {
                            Brush.horizontalGradient(listOf(VelvetAbyss.copy(alpha = 0.85f), ObsidianFelt))
                        }
                    )
                    .border(
                        width = if (isNearMissCreep || landedSlices.isNotEmpty()) 1.8.dp else 1.dp,
                        color = if (isNearMissCreep) MoltenAmber else visualTheme.primaryAccent.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(12.dp),
                    )
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val previewSlice = if (landedSlices.isNotEmpty()) landedSlices.first() else currentTopSlice
                if (previewSlice.iconResId != 0) {
                    Image(
                        painter = painterResource(id = previewSlice.iconResId),
                        contentDescription = previewSlice.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Column {
                    Text(
                        text = when {
                            landedSlices.isNotEmpty() -> "LOCKED WINNER"
                            isNearMissCreep -> "HOLD YOUR BREATH..."
                            isSpinning -> "PASSING POINTER"
                            else -> "PRIZE PREVIEW"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp),
                        color = if (isNearMissCreep) MoltenAmber else visualTheme.primaryAccent,
                    )
                    Text(
                        text = if (previewSlice.subLabel.isNotBlank()) "${previewSlice.label} • ${previewSlice.subLabel}" else previewSlice.label,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp, fontWeight = FontWeight.Black),
                        color = ChampagneGoldLight,
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Flickable Mechanical Multi-Pointer Themed Prize Wheel Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .aspectRatio(1f)
                    .graphicsLayer {
                        scaleX = wheelZoomAnim.value
                        scaleY = wheelZoomAnim.value
                        translationX = suspenseShake
                    }
                    .pointerInput(hasSpun, title) {
                        detectDragGestures(
                            onDragEnd = {
                                if (!hasSpun) launchWheel(extraBoostTurns = 2)
                            },
                            onDrag = { _, dragAmount ->
                                if (!hasSpun && (abs(dragAmount.x) + abs(dragAmount.y)) > 16f) {
                                    launchWheel(extraBoostTurns = 2)
                                }
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension * 0.42f
                    val center = Offset(size.width * 0.5f, size.height * 0.5f)
                    val rimOuter = radius * 1.14f

                    // Drop ambient realm glow behind wheel
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                (if (landedSlices.isNotEmpty()) EmeraldWin else visualTheme.primaryAccent).copy(
                                    alpha = if (isNearMissCreep) 0.52f else 0.36f
                                ),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = rimOuter * 1.15f,
                        ),
                        radius = rimOuter * 1.15f,
                        center = center,
                    )

                    // Optional Clockwork Gear Teeth for Venetian Palazzo Wheel!
                    if (themeStyle == WheelThemeStyle.VENETIAN_PALAZZO) {
                        val teeth = 36
                        for (t in 0 until teeth) {
                            val deg = t * (360f / teeth) + (rotationAnim.value * 0.15f)
                            val rad = Math.toRadians(deg.toDouble())
                            val innerP = Offset(center.x + (cos(rad) * rimOuter * 0.98f).toFloat(), center.y + (sin(rad) * rimOuter * 0.98f).toFloat())
                            val outerP = Offset(center.x + (cos(rad) * rimOuter * 1.055f).toFloat(), center.y + (sin(rad) * rimOuter * 1.055f).toFloat())
                            drawLine(
                                color = ChampagneGold.copy(alpha = 0.72f),
                                start = innerP,
                                end = outerP,
                                strokeWidth = 3.5.dp.toPx(),
                                cap = StrokeCap.Butt,
                            )
                        }
                    }

                    // 3D Sculpted Themed Outer Rim Housing
                    drawCircle(
                        brush = Brush.linearGradient(visualTheme.borderColors),
                        radius = rimOuter,
                        center = center,
                    )
                    drawCircle(
                        color = VelvetAbyss,
                        radius = radius * 1.02f,
                        center = center,
                    )

                    // 24 Animated Marquee Chaser Bulbs around outer bezel
                    val bulbCount = 24
                    val bulbRingR = radius * 1.08f
                    for (b in 0 until bulbCount) {
                        val deg = b * (360f / bulbCount)
                        val rad = Math.toRadians(deg.toDouble())
                        val pos = Offset(
                            center.x + (cos(rad) * bulbRingR).toFloat(),
                            center.y + (sin(rad) * bulbRingR).toFloat(),
                        )
                        val wave = sin(((b.toFloat() / bulbCount - bulbPhase) * 2.0 * PI * 4.0)).toFloat()
                        val lit = (wave + 1f) * 0.5f
                        val c = when {
                            landedSlices.isNotEmpty() -> if (b % 2 == 0) EmeraldWin else ChampagneGoldLight
                            isNearMissCreep -> if (lit > 0.45f) Color.White else MoltenAmber
                            isSpinning -> if (lit > 0.35f) visualTheme.bulbAltB else visualTheme.bulbAltA
                            else -> if (b % 2 == 0) visualTheme.bulbAltA else visualTheme.bulbAltB
                        }
                        drawCircle(color = c.copy(alpha = 0.40f * lit), radius = 5.6.dp.toPx(), center = pos)
                        drawCircle(color = c.copy(alpha = 0.32f + lit * 0.68f), radius = 2.8.dp.toPx(), center = pos)
                    }

                    // Rotating slices with custom 3D Outer-Rim Medallions & High-Contrast Labels
                    rotate(degrees = rotationAnim.value, pivot = center) {
                        slices.forEachIndexed { idx, slice ->
                            val startDeg = idx * sliceSweep
                            val baseColor = Color(slice.colorArgb)
                            drawArc(
                                brush = Brush.radialGradient(
                                    colors = listOf(baseColor.copy(alpha = 0.92f), baseColor, VelvetAbyss.copy(alpha = 0.58f)),
                                    center = center,
                                    radius = radius * 1.15f,
                                ),
                                startAngle = startDeg,
                                sweepAngle = sliceSweep,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2f, radius * 2f),
                            )
                            drawArc(
                                color = ChampagneGoldLight.copy(alpha = 0.78f),
                                startAngle = startDeg,
                                sweepAngle = sliceSweep,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2f, radius * 2f),
                                style = Stroke(width = 1.6.dp.toPx()),
                            )

                            // Metallic / Pearl Boundary Peg
                            val pegRad = Math.toRadians(startDeg.toDouble())
                            val pegPos = Offset(
                                center.x + (cos(pegRad) * (radius * 0.955f)).toFloat(),
                                center.y + (sin(pegRad) * (radius * 0.955f)).toFloat(),
                            )
                            drawCircle(
                                color = if (themeStyle == WheelThemeStyle.CORAL_REEF) Color(0xFF0E7490) else AntiqueBronze,
                                radius = 4.6.dp.toPx(),
                                center = pegPos,
                            )
                            drawCircle(
                                color = if (themeStyle == WheelThemeStyle.CORAL_REEF) Color(0xFFE0F7FA) else ChampagneGoldLight,
                                radius = 3.1.dp.toPx(),
                                center = pegPos,
                            )

                            val midDeg = startDeg + sliceSweep * 0.5f
                            val midRad = Math.toRadians(midDeg.toDouble())

                            // Outer-Rim Glowing Medallion Zone holding each option's 3D graphic!
                            val iconCenterR = radius * 0.77f
                            val iconCenter = Offset(
                                center.x + (cos(midRad) * iconCenterR).toFloat(),
                                center.y + (sin(midRad) * iconCenterR).toFloat(),
                            )
                            val medallionR = (radius * (if (slices.size >= 10) 0.125f else 0.145f))

                            // Luminous backing medallion disc so every 3D icon pops crisply
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(VelvetAbyss.copy(alpha = 0.78f), VelvetAbyss.copy(alpha = 0.42f)),
                                    center = iconCenter,
                                    radius = medallionR * 1.1f,
                                ),
                                radius = medallionR * 1.05f,
                                center = iconCenter,
                            )
                            drawCircle(
                                color = ChampagneGoldLight.copy(alpha = 0.82f),
                                radius = medallionR * 1.05f,
                                center = iconCenter,
                                style = Stroke(width = 1.2.dp.toPx()),
                            )

                            val bmp = sliceBitmaps[slice.iconResId]
                            drawContext.canvas.nativeCanvas.apply {
                                save()
                                rotate(midDeg, center.x, center.y)

                                // Draw 3D artwork centered inside outer-rim medallion (rotated radially upright)
                                if (bmp != null) {
                                    save()
                                    val ix = center.x + iconCenterR
                                    val iy = center.y
                                    rotate(90f, ix, iy)
                                    val half = medallionR * 0.92f
                                    drawBitmap(bmp, null, RectF(ix - half, iy - half, ix + half, iy + half), null)
                                    restore()
                                }

                                // Crisp bold prize label positioned cleanly inward from the 3D icon
                                val textAnchorX = center.x + radius * (if (bmp != null) 0.61f else 0.84f)
                                val paint = android.graphics.Paint().apply {
                                    color = android.graphics.Color.parseColor("#FFF9F0")
                                    textSize = radius * (if (slices.size >= 10) 0.084f else 0.098f)
                                    isAntiAlias = true
                                    isFakeBoldText = true
                                    setShadowLayer(4f, 0f, 2f, android.graphics.Color.BLACK)
                                    textAlign = android.graphics.Paint.Align.RIGHT
                                }
                                drawText(slice.label, textAnchorX, center.y + paint.textSize * 0.22f, paint)
                                if (slice.subLabel.isNotBlank()) {
                                    paint.textSize = radius * (if (slices.size >= 10) 0.054f else 0.062f)
                                    paint.color = android.graphics.Color.parseColor("#FFE58A")
                                    drawText(slice.subLabel, textAnchorX, center.y + paint.textSize * 1.55f, paint)
                                }
                                restore()
                            }
                        }
                    }

                    // Narrowing Golden Suspense Spotlight Beam onto Top Pointer during Near-Miss Creep!
                    if (isNearMissCreep) {
                        val cone = Path().apply {
                            moveTo(center.x, center.y - rimOuter * 1.08f)
                            lineTo(center.x - radius * 0.36f, center.y)
                            lineTo(center.x + radius * 0.36f, center.y)
                            close()
                        }
                        drawPath(
                            path = cone,
                            brush = Brush.verticalGradient(
                                listOf(ChampagneGoldLight.copy(alpha = 0.32f), Color.Transparent),
                                startY = center.y - rimOuter,
                                endY = center.y,
                            ),
                        )
                    }

                    // Sequentially highlight winning wedges (Pointer 1 -> 2 -> 3) with radiant beams & radial burst!
                    if (landedSlices.isNotEmpty() && revealedPointerCount > 0) {
                        val half = sliceSweep * 0.5f
                        pointerAngles.take(revealedPointerCount).forEachIndexed { pIdx, pAngle ->
                            val isLatest = pIdx == revealedPointerCount - 1
                            drawArc(
                                color = (if (isLatest) ChampagneGoldLight else EmeraldWin).copy(
                                    alpha = if (isLatest) 0.32f + 0.18f * bulbPhase else 0.22f
                                ),
                                startAngle = pAngle - half,
                                sweepAngle = sliceSweep,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2f, radius * 2f),
                            )
                            drawArc(
                                color = if (isLatest) Color.White else ChampagneGoldLight,
                                startAngle = pAngle - half,
                                sweepAngle = sliceSweep,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2f, radius * 2f),
                                style = Stroke(width = if (isLatest) 4.2.dp.toPx() else 2.8.dp.toPx()),
                            )
                        }

                        // Explosive radial firework sparks & shockwave ring on win lock-in!
                        val bp = winBurstAnim.value
                        if (bp > 0f && bp < 1f) {
                            val bAlpha = (1f - bp).coerceIn(0f, 1f)
                            drawCircle(
                                color = ChampagneGoldLight.copy(alpha = bAlpha * 0.85f),
                                radius = radius * (0.35f + bp * 0.95f),
                                center = center,
                                style = Stroke(width = (5f * bAlpha).dp.toPx()),
                            )
                            for (s in 0 until 18) {
                                val ang = (s * 20.0 + bp * 25.0) * PI / 180.0
                                val dist = radius * (0.28f + bp * 0.98f)
                                val sx = center.x + (cos(ang) * dist).toFloat()
                                val sy = center.y + (sin(ang) * dist).toFloat()
                                drawCircle(
                                    color = (if (s % 2 == 0) ChampagneGoldLight else visualTheme.primaryAccent).copy(alpha = bAlpha),
                                    radius = (4.2f * (1f - bp * 0.5f)).dp.toPx(),
                                    center = Offset(sx, sy),
                                )
                            }
                        }
                    }

                    // Glossy upper hemisphere specular reflection
                    drawArc(
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                            startY = center.y - radius,
                            endY = center.y,
                        ),
                        startAngle = 195f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(center.x - radius * 0.94f, center.y - radius * 0.94f),
                        size = Size(radius * 1.88f, radius * 1.88f),
                    )

                    // Center metallic hub housing
                    drawCircle(
                        brush = Brush.radialGradient(listOf(ChampagneGoldLight, ChampagneGold, ChampagneGoldDeep), center, radius * 0.25f),
                        radius = radius * 0.24f,
                        center = center,
                    )
                    drawCircle(color = visualTheme.hubBg, radius = radius * 0.19f, center = center)

                    // Render 1, 2, or 3 themed jeweled pointers around the rim!
                    val tipY = center.y - radius * 0.77f
                    val pivotY = center.y - rimOuter * 1.03f
                    pointerAngles.forEachIndexed { pIdx, pAngle ->
                        val orbitRot = (pAngle - 270f)
                        rotate(degrees = orbitRot, pivot = center) {
                            rotate(degrees = flapperKick, pivot = Offset(center.x, pivotY)) {
                                val pointerPath = Path().apply {
                                    moveTo(center.x, tipY)
                                    lineTo(center.x - 14.dp.toPx(), pivotY)
                                    lineTo(center.x + 14.dp.toPx(), pivotY)
                                    close()
                                }
                                val pointerColors = when {
                                    pIdx > 0 -> listOf(EmeraldWin, Color(0xFF065F46))
                                    themeStyle == WheelThemeStyle.CORAL_REEF -> listOf(Color(0xFF2DD4BF), Color(0xFF0F766E))
                                    else -> listOf(RubyGlow, Color(0xFF7F1D1D))
                                }
                                drawPath(pointerPath, brush = Brush.verticalGradient(pointerColors))
                                drawPath(pointerPath, color = ChampagneGoldLight, style = Stroke(2.2.dp.toPx()))
                                drawCircle(
                                    color = ChampagneGoldLight,
                                    radius = 3.8.dp.toPx(),
                                    center = Offset(center.x, pivotY + 5.5.dp.toPx()),
                                )
                            }
                            if (sparkBurstAlpha > 0.05f) {
                                for (s in -2..2) {
                                    val angle = Math.toRadians((90 + s * 28).toDouble())
                                    val len = (10 + abs(s) * 4f).dp.toPx() * sparkBurstAlpha
                                    drawLine(
                                        color = ChampagneGoldLight.copy(alpha = sparkBurstAlpha),
                                        start = Offset(center.x, tipY),
                                        end = Offset(
                                            center.x + (cos(angle) * len).toFloat(),
                                            tipY + (sin(angle) * len).toFloat(),
                                        ),
                                        strokeWidth = 2.2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )
                                }
                            }
                        }
                    }
                }

                // Illustrated 3D Center Medallion inside the Hub
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(visualTheme.hubBg)
                        .border(2.dp, ChampagneGoldLight, CircleShape)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = centerIconResId),
                        contentDescription = "Wheel Emblem",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (landedSlices.isNotEmpty()) {
                val visibleSlices = landedSlices.take(revealedPointerCount.coerceAtLeast(1))
                val multSuffix = if (wheelMultiplier > 1) "  (×${wheelMultiplier} GALA MULT!)" else ""
                val summaryText = if (landedSlices.size > 1) {
                    visibleSlices.mapIndexed { idx, s ->
                        "P${idx + 1}: ${s.label}"
                    }.joinToString("  •  ") + multSuffix
                } else {
                    val s = visibleSlices.first()
                    (if (s.subLabel.isNotBlank()) "${s.label} ${s.subLabel}" else s.label) + multSuffix
                }
                Box(
                    modifier = Modifier
                        .scale(winnerScale)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF155E37), Color(0xFF0A331D), Color(0xFF155E37))))
                        .border(2.dp, ChampagneGoldLight, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "★ $summaryText ★",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.5.sp, fontWeight = FontWeight.Black),
                            color = ChampagneGoldLight,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = if (revealedPointerCount < landedSlices.size) {
                                "Tallying pointer ${revealedPointerCount + 1} of ${landedSlices.size}... (Tap to speed up)"
                            } else {
                                "Tap anywhere to continue"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                            color = WarmSilverText,
                        )
                    }
                }
            } else {
                Button(
                    onClick = { launchWheel(extraBoostTurns = 1) },
                    enabled = !hasSpun,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = VelvetAbyss,
                        disabledContainerColor = ChampagneGoldDeep.copy(alpha = 0.5f),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("wheel_spin_button"),
                ) {
                    Text(
                        text = when {
                            isNearMissCreep -> "HOLD ON... ALMOST THERE!"
                            isSpinning -> "SPINNING THE WHEEL..."
                            else -> "FLICK WHEEL OR TAP TO SPIN"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    )
                }
            }

            if (onDismiss != null && !isSpinning && landedSlices.isEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("wheel_dismiss_button"),
                ) {
                    Text("Later", color = WarmSilverText)
                }
            }
        }
    }
}

@Composable
private fun WheelBoostPill(text: String, accent: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(ObsidianFelt)
            .border(1.2.dp, accent, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
            ),
            color = accent,
        )
    }
}
