package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurrencyFormatter
import com.example.domain.CabinetBonusGuideEntry
import com.example.domain.SlotMachineType
import com.example.ui.BonusSummaryState
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianFelt
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.VelvetAbyss
import com.example.ui.theme.VelvetBurgundyElevated
import com.example.ui.theme.VelvetCrimsonDeep
import com.example.ui.theme.WarmSilverText
import com.example.ui.theme.realmPalette

/**
 * Persistent Live Bonus Goal HUD shown above the main reels during active Free Spins / Feature Rounds.
 * Displays the bonus name, active phase stepper (e.g., 1. BUILD -> 2. UPGRADE -> 3. SURGE),
 * live plain-English play-by-play goal, and a one-tap 1× / 2× Speed Toggle!
 */
@Composable
fun ActiveBonusGoalHudBar(
    bonusTitle: String,
    goalHint: String,
    phases: List<String>,
    activePhaseIndex: Int,
    accentColor: Color,
    isFastMode: Boolean,
    onToggleFastMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(listOf(VelvetAbyss.copy(alpha = 0.92f), ObsidianFelt, VelvetAbyss.copy(alpha = 0.92f))))
            .border(1.3.dp, accentColor.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("active_bonus_goal_hud"),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bonusTitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp),
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = goalHint,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp),
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // One-tap 1× / 2× Dynamic Bonus Speed Toggle
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isFastMode) accentColor else VelvetBurgundyElevated)
                    .border(1.dp, if (isFastMode) ChampagneGoldLight else accentColor.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                    .clickable { onToggleFastMode() }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("bonus_speed_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.FastForward,
                    contentDescription = "Toggle bonus speed",
                    tint = if (isFastMode) VelvetAbyss else ChampagneGoldLight,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = if (isFastMode) "2× FAST" else "1× PACE",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Black),
                    color = if (isFastMode) VelvetAbyss else ChampagneGoldLight,
                )
            }
        }

        if (phases.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                phases.forEachIndexed { idx, label ->
                    val isActive = idx == activePhaseIndex
                    val isDone = idx < activePhaseIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                when {
                                    isActive -> accentColor.copy(alpha = 0.28f)
                                    isDone -> EmeraldWin.copy(alpha = 0.22f)
                                    else -> VelvetAbyss.copy(alpha = 0.65f)
                                }
                            )
                            .border(
                                width = if (isActive) 1.dp else 0.6.dp,
                                color = when {
                                    isActive -> accentColor
                                    isDone -> EmeraldWin.copy(alpha = 0.7f)
                                    else -> AntiqueBronze.copy(alpha = 0.35f)
                                },
                                shape = RoundedCornerShape(6.dp),
                            )
                            .padding(vertical = 2.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 8.sp,
                                fontWeight = if (isActive) FontWeight.Black else FontWeight.SemiBold,
                            ),
                            color = when {
                                isActive -> ChampagneGoldLight
                                isDone -> EmeraldWin
                                else -> WarmSilverText.copy(alpha = 0.75f)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive Visual "HOW BONUSES WORK" Guide Sheet tailored to the active Mythic Nature cabinet.
 * Shows real 3D trigger symbols, hero props, trigger rules, mechanic walkthroughs, and top prizes.
 */
@Composable
fun CabinetBonusGuideSheet(
    machine: SlotMachineType,
    onDismiss: () -> Unit,
) {
    val palette = machine.realmPalette()
    val entries = machine.bonusGuideEntries()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = 0.90f))
            .padding(14.dp)
            .testTag("cabinet_bonus_guide_sheet"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(palette.backdropTop, palette.backdropMid, VelvetAbyss)))
                .border(2.dp, palette.cardBorderAccent, RoundedCornerShape(24.dp))
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BONUS GUIDE",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp, fontWeight = FontWeight.Black),
                        color = palette.primaryAccent,
                    )
                    Text(
                        text = machine.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGoldLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp).testTag("close_bonus_guide_button"),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close bonus guide", tint = IvoryText)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tap any bonus reel while spinning to speed up, or switch between 1× and 2× pace anytime.",
                style = MaterialTheme.typography.labelMedium,
                color = WarmSilverText,
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(entries) { entry ->
                    BonusGuideCard(entry = entry)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = VelvetAbyss),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("got_it_bonus_guide_button"),
            ) {
                Text("GOT IT — BACK TO REELS", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black))
            }
        }
    }
}

@Composable
private fun BonusGuideCard(entry: CabinetBonusGuideEntry) {
    val accent = Color(entry.accentHex)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianFelt.copy(alpha = 0.90f))
            .border(1.3.dp, accent.copy(alpha = 0.78f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VelvetAbyss)
                    .border(1.2.dp, accent, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = entry.triggerIconResId),
                    contentDescription = entry.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.badge,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Black, letterSpacing = 0.7.sp),
                    color = accent,
                )
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = ChampagneGoldLight,
                )
            }
            Image(
                painter = painterResource(id = entry.heroPropResId),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(40.dp),
            )
        }

        Text(
            text = "Trigger: ${entry.howToTrigger}",
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
            color = IvoryText,
        )
        Text(
            text = entry.howItPlays,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = WarmSilverText,
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = 0.16f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
            Text(
                text = "Top Reward: ${entry.topReward}",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Black),
                color = ChampagneGoldLight,
            )
        }
    }
}

/**
 * Itemized End-of-Bonus Summary Receipt Overlay so players see exactly how their bonus payout built up!
 */
@Composable
fun BonusSummaryReceiptOverlay(
    summary: BonusSummaryState,
    onCollect: () -> Unit,
) {
    val accent = Color(summary.accentColorHex)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetAbyss.copy(alpha = 0.90f))
            .clickable { onCollect() }
            .padding(16.dp)
            .testTag("bonus_summary_receipt"),
        contentAlignment = Alignment.Center,
    ) {
        VegasGodRaysCanvas(
            primaryColor = accent,
            secondaryColor = ChampagneGoldLight,
            alpha = 0.24f,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1E1332), VelvetCrimsonDeep, VelvetAbyss)))
                .border(2.5.dp, Brush.linearGradient(listOf(ChampagneGoldLight, accent, ChampagneGoldLight)), RoundedCornerShape(24.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "★ BONUS COMPLETE ★",
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.6.sp, fontWeight = FontWeight.Black),
                color = accent,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Image(
                painter = painterResource(id = summary.heroPropResId),
                contentDescription = summary.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(84.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = summary.title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = ChampagneGoldLight,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianFelt.copy(alpha = 0.85f))
                    .border(1.dp, ChampagneGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                summary.breakdownRows.forEach { (label, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = WarmSilverText)
                        Text(
                            text = value,
                            style = TabularMoneyStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                            color = IvoryText,
                        )
                    }
                }
                HorizontalDivider(color = ChampagneGold.copy(alpha = 0.35f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "TOTAL BONUS WIN",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = ChampagneGoldLight,
                    )
                    Text(
                        text = CurrencyFormatter.formatDollars(summary.totalCents),
                        style = TabularMoneyStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Black),
                        color = EmeraldWin,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onCollect,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = VelvetAbyss),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("bonus_summary_collect_button"),
            ) {
                Text("COLLECT WIN", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
            }
        }
    }
}
