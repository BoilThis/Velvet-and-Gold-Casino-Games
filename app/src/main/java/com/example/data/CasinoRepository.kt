package com.example.data

import com.example.data.local.CasinoDao
import com.example.data.local.MachineStatsEntity
import com.example.data.local.SpinRecordEntity
import com.example.data.local.WalletPreferences
import com.example.data.local.WalletSnapshot
import com.example.data.local.WolfFrameGridEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.NumberFormat
import java.util.Locale

enum class VipTier(
    val displayName: String,
    val minPoints: Long,
    val maxUnlockedBetCents: Long,
    val dailyBonusMultiplier: Double,
    val perkSummary: String,
) {
    CLASSIC("Classic Velvet", 0L, 2_500L, 1.0, "Up to $25.00 max bet • Standard Daily Wheel"),
    SILVER("Silver Lounge", 250L, 2_500L, 1.25, "1.25x Daily Bonus Wheel • Silver Cabinet Trim"),
    GOLD("Gold High-Limit", 1_000L, 5_000L, 1.5, "Unlocks $50.00 High-Limit Bets • 1.5x Daily Wheel"),
    PLATINUM("Platinum Salon", 3_500L, 10_000L, 2.0, "Unlocks $100.00 Max High-Limit • 2.0x Daily Wheel"),
    NOIR("Noir Velvet VIP", 10_000L, 10_000L, 2.5, "Noir Gold Trim • 2.5x Daily Wheel • All Limits"),
    ;

    fun nextTier(): VipTier? = entries.getOrNull(ordinal + 1)

    companion object {
        fun fromPoints(points: Long): VipTier {
            return entries.lastOrNull { points >= it.minPoints } ?: CLASSIC
        }
    }
}

object CurrencyFormatter {
    private val usdFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale.US)
    private val intFormat: NumberFormat = NumberFormat.getIntegerInstance(Locale.US)

    fun formatDollars(cents: Long): String {
        return usdFormat.format(cents / 100.0)
    }

    fun formatCompactDollars(cents: Long): String {
        return if (cents % 100L == 0L) {
            "$${intFormat.format(cents / 100L)}"
        } else {
            formatDollars(cents)
        }
    }

    fun formatDisplayAmount(
        cents: Long,
        showCredits: Boolean,
        denomCents: Long = 1L,
    ): String {
        return if (showCredits) {
            val safeDenom = denomCents.coerceAtLeast(1L)
            val credits = cents / safeDenom
            "${intFormat.format(credits)} CR"
        } else {
            formatDollars(cents)
        }
    }
}

class CasinoRepository(
    private val dao: CasinoDao,
    private val walletPreferences: WalletPreferences,
) {
    val walletFlow: Flow<WalletSnapshot> = walletPreferences.walletFlow
    val allMachineStatsFlow: Flow<List<MachineStatsEntity>> = dao.observeAllMachineStats()
    val recentNotableSpinsFlow: Flow<List<SpinRecordEntity>> = dao.observeRecentNotableSpins()

    fun observeWolfFrameSummary(machineId: String): Flow<Pair<Int, Int>> {
        return dao.observeAllWolfFrameGrids(machineId).map { grids ->
            var bestTotal = 0
            var bestBricks = 0
            grids.forEach { entity ->
                val levels = decodeFrames(entity.encodedFrames)
                val total = levels.count { it > 0 }
                val bricks = levels.count { it == 3 }
                if (total > bestTotal || (total == bestTotal && bricks > bestBricks)) {
                    bestTotal = total
                    bestBricks = bricks
                }
            }
            bestTotal to bestBricks
        }
    }

    suspend fun getWolfFrames(machineId: String, denomCents: Long, betCents: Long): List<Int> {
        val entity = dao.getWolfFrameGrid(machineId, denomCents, betCents)
        return if (entity == null) List(15) { 0 } else decodeFrames(entity.encodedFrames)
    }

    suspend fun saveWolfFrames(machineId: String, denomCents: Long, betCents: Long, frames: List<Int>) {
        val normalized = if (frames.size == 15) frames else List(15) { frames.getOrElse(it) { 0 } }
        if (normalized.all { it == 0 }) {
            dao.clearWolfFrameGrid(machineId, denomCents, betCents)
        } else {
            dao.upsertWolfFrameGrid(
                WolfFrameGridEntity(
                    machineId = machineId,
                    denomCents = denomCents,
                    betCents = betCents,
                    encodedFrames = normalized.joinToString(","),
                )
            )
        }
    }

    suspend fun deductWager(betCents: Long): Boolean {
        return walletPreferences.deductWagerAndAccruePools(betCents)
    }

    suspend fun recordSpinOutcome(
        machineId: String,
        machineTitle: String,
        betCents: Long,
        winCents: Long,
        bonusTriggered: Boolean,
        bonusLabel: String,
        resetMajorPool: Boolean = false,
        resetGrandPool: Boolean = false,
    ) {
        if (winCents > 0L || resetMajorPool || resetGrandPool) {
            walletPreferences.creditWin(winCents, resetMajorPool, resetGrandPool)
        }
        val prev = dao.getMachineStats(machineId) ?: MachineStatsEntity(machineId = machineId)
        val multiplier = if (betCents > 0L) (winCents / betCents).toInt() else 0
        dao.upsertMachineStats(
            prev.copy(
                totalSpins = prev.totalSpins + 1L,
                totalWageredCents = prev.totalWageredCents + betCents,
                totalWonCents = prev.totalWonCents + winCents,
                biggestWinCents = maxOf(prev.biggestWinCents, winCents),
                biggestMultiplier = maxOf(prev.biggestMultiplier, multiplier),
                bonusTriggersCount = prev.bonusTriggersCount + if (bonusTriggered) 1 else 0,
            )
        )
        // Record notable wins (>= 5x bet or bonus hits) in the Cashier Vault log
        if (winCents >= betCents * 5L || bonusTriggered) {
            dao.insertSpinRecord(
                SpinRecordEntity(
                    machineId = machineId,
                    machineTitle = machineTitle,
                    betCents = betCents,
                    winCents = winCents,
                    bonusLabel = bonusLabel.ifBlank { if (multiplier >= 15) "${multiplier}x HIT" else "LINE WIN" },
                )
            )
            dao.pruneOldSpinRecords()
        }
    }

    suspend fun claimDailyBonus(prizeCents: Long, nowMs: Long = System.currentTimeMillis()) {
        walletPreferences.claimDailyBonus(prizeCents, nowMs)
    }

    suspend fun claimCourtesyRefill(): Boolean = walletPreferences.claimCourtesyRefill()

    suspend fun toggleCreditsMode() = walletPreferences.toggleCreditsMode()

    suspend fun setSoundEnabled(enabled: Boolean) = walletPreferences.setSoundEnabled(enabled)

    suspend fun setHapticsEnabled(enabled: Boolean) = walletPreferences.setHapticsEnabled(enabled)

    private fun decodeFrames(encoded: String): List<Int> {
        val parts = encoded.split(",").mapNotNull { it.trim().toIntOrNull() }
        return List(15) { idx -> parts.getOrElse(idx) { 0 }.coerceIn(0, 3) }
    }
}
