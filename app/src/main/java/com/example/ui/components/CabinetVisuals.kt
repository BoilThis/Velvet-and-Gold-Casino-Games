package com.example.ui.components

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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurrencyFormatter
import com.example.domain.Denomination
import com.example.domain.SlotMachineType
import com.example.ui.CabinetLedMode
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldDeep
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MoltenAmber
import com.example.ui.theme.ObsidianFelt
import com.example.ui.theme.ObsidianFeltCenter
import com.example.ui.theme.RubyEmber
import com.example.ui.theme.RubyGlow
import com.example.ui.theme.SapphireLightning
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.VelvetAbyss
import com.example.ui.theme.VelvetBurgundy
import com.example.ui.theme.VelvetCrimsonDeep
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Brushed Champagne-Gold Metallic Cabinet Bezel with animated Edge LED Chaser Bulbs
 * that dynamically shift color & rhythm across IDLE, SPINNING, ANTICIPATION, WIN, and BONUS.
 */
@Composable
fun CabinetEdgeLedFrame(
    ledMode: CabinetLedMode,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "cabinet_leds")
    val duration = when (ledMode) {
        CabinetLedMode.IDLE -> 3200
        CabinetLedMode.SPINNING -> 900
        CabinetLedMode.ANTICIPATION -> 420
        CabinetLedMode.WIN, CabinetLedMode.BONUS -> 650
    }
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(duration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "led_phase",
    )

    val bezelShape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .clip(bezelShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        ChampagneGoldDeep,
                        ChampagneGold,
                        ChampagneGoldLight,
                        ChampagneGoldDeep,
                        AntiqueBronze,
                    )
                )
            )
            .padding(6.dp)
    ) {
        // Animated LED chaser bulbs embedded right in the gold metallic bezel
        Canvas(modifier = Modifier.matchParentSize()) {
            val topBottomCount = 14
            val sideCount = 8
            val totalBulbs = topBottomCount * 2 + sideCount * 2
            val bulbRadius = 3.2.dp.toPx()

            fun drawBulb(index: Int, x: Float, y: Float) {
                val norm = index.toFloat() / totalBulbs
                val wave = sin(((norm - phase) * 2.0 * PI * 3.0)).toFloat()
                val lit = (wave + 1f) * 0.5f
                val activeColor = when (ledMode) {
                    CabinetLedMode.IDLE -> if (lit > 0.5f) ChampagneGoldLight else MoltenAmber
                    CabinetLedMode.SPINNING -> if (lit > 0.35f) ChampagneGoldLight else ChampagneGold
                    CabinetLedMode.ANTICIPATION -> if (lit > 0.3f) RubyGlow else MoltenAmber
                    CabinetLedMode.WIN -> if (index % 2 == 0) EmeraldWin else ChampagneGoldLight
                    CabinetLedMode.BONUS -> if (index % 2 == 0) MoltenAmber else SapphireLightning
                }
                val alpha = 0.25f + lit * 0.75f
                drawCircle(
                    color = activeColor.copy(alpha = alpha * 0.45f),
                    radius = bulbRadius * 2.1f,
                    center = Offset(x, y),
                )
                drawCircle(
                    color = activeColor.copy(alpha = alpha),
                    radius = bulbRadius,
                    center = Offset(x, y),
                )
            }

            var idx = 0
            for (i in 0 until topBottomCount) {
                val x = size.width * (i + 0.5f) / topBottomCount
                drawBulb(idx++, x, 0f)
            }
            for (i in 0 until sideCount) {
                val y = size.height * (i + 0.5f) / sideCount
                drawBulb(idx++, size.width, y)
            }
            for (i in (topBottomCount - 1) downTo 0) {
                val x = size.width * (i + 0.5f) / topBottomCount
                drawBulb(idx++, x, size.height)
            }
            for (i in (sideCount - 1) downTo 0) {
                val y = size.height * (i + 0.5f) / sideCount
                drawBulb(idx++, 0f, y)
            }
        }

        // Recessed inner obsidian felt drum housing
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(13.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(ObsidianFeltCenter, ObsidianFelt, VelvetAbyss)
                    )
                )
                .border(1.dp, AntiqueBronze, RoundedCornerShape(13.dp)),
            content = content,
        )
    }
}

/**
 * 3D Cylindrical Drum Shading + Curved Anti-Glare Glass Specular Reflection
 * rendered over the reel viewport to give physical cabinet depth.
 */
@Composable
fun CurvedGlassReelOverlay(
    cols: Int,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        // Subtle vertical chrome reel dividers
        val colWidth = size.width / cols
        for (c in 1 until cols) {
            val x = colWidth * c
            drawLine(
                brush = Brush.verticalGradient(
                    listOf(
                        Color.Transparent,
                        ChampagneGoldDeep.copy(alpha = 0.45f),
                        ChampagneGold.copy(alpha = 0.25f),
                        ChampagneGoldDeep.copy(alpha = 0.45f),
                        Color.Transparent,
                    )
                ),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1.5.dp.toPx(),
            )
        }

        // Top 3D cylindrical reel drum shadow
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.62f),
                    Color.Black.copy(alpha = 0.16f),
                    Color.Transparent,
                ),
                startY = 0f,
                endY = size.height * 0.20f,
            ),
            size = Size(size.width, size.height * 0.20f),
        )

        // Bottom 3D cylindrical reel drum shadow
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.18f),
                    Color.Black.copy(alpha = 0.65f),
                ),
                startY = size.height * 0.80f,
                endY = size.height,
            ),
            topLeft = Offset(0f, size.height * 0.80f),
            size = Size(size.width, size.height * 0.20f),
        )

        // Subtle curved-glass upper diagonal glare
        val glarePath = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width * 0.55f, 0f)
            lineTo(size.width * 0.22f, size.height * 0.34f)
            lineTo(0f, size.height * 0.20f)
            close()
        }
        drawPath(
            path = glarePath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.08f),
                    Color.White.copy(alpha = 0.01f),
                    Color.Transparent,
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width * 0.45f, size.height * 0.35f),
            ),
        )

        // Recessed brass inner rim highlight
        drawRoundRect(
            color = ChampagneGoldLight.copy(alpha = 0.14f),
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

@Composable
fun ProgressiveMarqueeBar(
    denom: Denomination,
    majorPoolCents: Long,
    grandPoolCents: Long,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        JackpotMeterPill(
            label = "GRAND",
            amountCents = grandPoolCents,
            accent = RubyGlow,
            bgStart = Color(0xFF6B0B1A),
            bgEnd = Color(0xFF2D040A),
            modifier = Modifier.weight(1.25f),
        )
        JackpotMeterPill(
            label = "MAJOR",
            amountCents = majorPoolCents,
            accent = ChampagneGoldLight,
            bgStart = Color(0xFF5D3A08),
            bgEnd = Color(0xFF2A1803),
            modifier = Modifier.weight(1.1f),
        )
        JackpotMeterPill(
            label = "MINOR",
            amountCents = denom.minorCents,
            accent = Color(0xFFC084FC),
            bgStart = Color(0xFF3E155F),
            bgEnd = Color(0xFF1D092E),
            modifier = Modifier.weight(0.95f),
        )
        JackpotMeterPill(
            label = "MINI",
            amountCents = denom.miniCents,
            accent = SapphireLightning,
            bgStart = Color(0xFF0C3B5E),
            bgEnd = Color(0xFF061B2E),
            modifier = Modifier.weight(0.9f),
        )
    }
}

@Composable
private fun JackpotMeterPill(
    label: String,
    amountCents: Long,
    accent: Color,
    bgStart: Color,
    bgEnd: Color,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(bgStart, bgEnd)))
            .border(1.dp, accent.copy(alpha = 0.7f), shape)
            .padding(horizontal = 5.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 9.sp,
                letterSpacing = 0.8.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = accent,
            maxLines = 1,
        )
        Text(
            text = CurrencyFormatter.formatCompactDollars(amountCents),
            style = TabularMoneyStyle.copy(fontSize = 11.sp),
            color = IvoryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Metamorphic Tension Badge (Wolf Barn / Dragon Cauldron / Royal Crown / Zeus Thunder Orb)
 * visibly shakes and flares when trigger symbols land on the reels!
 */
@Composable
fun MetamorphicTensionBadge(
    machine: SlotMachineType,
    pulseTick: Int,
    secondaryInfo: String,
    modifier: Modifier = Modifier,
) {
    var targetScale by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(pulseTick) {
        if (pulseTick > 0) {
            targetScale = 1.14f
            delay(170L)
            targetScale = 1f
        }
    }
    val animScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "metamorphic_scale",
    )

    val accent = when (machine) {
        SlotMachineType.WOLF_FRAMES -> MoltenAmber
        SlotMachineType.DRAGON_HOLD_SPIN -> RubyGlow
        SlotMachineType.IMPERIAL_WHEEL -> ChampagneGold
        SlotMachineType.ZEUS_CASCADES -> SapphireLightning
    }

    Row(
        modifier = modifier
            .scale(animScale)
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(VelvetBurgundy, VelvetCrimsonDeep, VelvetBurgundy)
                )
            )
            .border(1.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = machine.metamorphicTitle,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
            ),
            color = accent,
        )
        if (secondaryInfo.isNotBlank()) {
            Text(
                text = "• $secondaryInfo",
                style = MaterialTheme.typography.labelSmall,
                color = IvoryText,
                maxLines = 1,
            )
        }
    }
}

/**
 * 60fps Champagne-Gold Casino Coin Fountain Canvas for Big / Mega / Super Mega / Jackpot Wins!
 */
@Composable
fun GoldCoinFountainCanvas(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "coin_fountain")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "coin_time",
    )

    val seeds = remember {
        List(36) { idx ->
            CoinParticleSeed(
                phaseOffset = (idx * 0.087f) % 1f,
                vx = ((idx * 37 % 100) - 50) / 50f,
                peakHeight = 0.55f + ((idx * 19) % 40) / 100f,
                radiusFactor = 0.7f + ((idx * 13) % 50) / 100f,
                spinRate = 4f + (idx % 5),
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val originX = size.width * 0.5f
        val originY = size.height * 0.88f
        seeds.forEach { p ->
            val life = (t + p.phaseOffset) % 1f
            val x = originX + p.vx * size.width * 0.48f * life
            val y = originY - (4f * p.peakHeight * size.height * life * (1f - life))
            val r = 10.dp.toPx() * p.radiusFactor
            val flipWidth = (r * (0.25f + 0.75f * kotlin.math.abs(cos(life * p.spinRate * PI.toFloat()))))
            val alpha = (1f - (life * life * 0.85f)).coerceIn(0f, 1f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(ChampagneGoldLight, ChampagneGold, ChampagneGoldDeep),
                    center = Offset(x - flipWidth * 0.25f, y - r * 0.25f),
                    radius = r * 1.4f,
                ),
                topLeft = Offset(x - flipWidth, y - r),
                size = Size(flipWidth * 2f, r * 2f),
                alpha = alpha,
            )
            drawOval(
                color = IvoryText.copy(alpha = alpha * 0.65f),
                topLeft = Offset(x - flipWidth * 0.6f, y - r * 0.6f),
                size = Size(flipWidth * 1.2f, r * 1.2f),
                style = Stroke(width = 1.dp.toPx()),
            )
        }
    }
}

private data class CoinParticleSeed(
    val phaseOffset: Float,
    val vx: Float,
    val peakHeight: Float,
    val radiusFactor: Float,
    val spinRate: Float,
)
