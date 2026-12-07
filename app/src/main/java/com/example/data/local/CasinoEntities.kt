package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "machine_stats")
data class MachineStatsEntity(
    @PrimaryKey val machineId: String,
    val totalSpins: Long = 0L,
    val totalWageredCents: Long = 0L,
    val totalWonCents: Long = 0L,
    val biggestWinCents: Long = 0L,
    val biggestMultiplier: Int = 0,
    val bonusTriggersCount: Int = 0,
)

@Entity(tableName = "spin_records")
data class SpinRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val machineId: String,
    val machineTitle: String,
    val betCents: Long,
    val winCents: Long,
    val bonusLabel: String,
    val timestampMs: Long = System.currentTimeMillis(),
)

/**
 * Persists the 5x3 Straw/Stick/Brick frame board independently per denomination & wager tier,
 * mirroring authentic Huff N' Puff casino cabinet persistence.
 */
@Entity(tableName = "wolf_frame_grids", primaryKeys = ["machineId", "denomCents", "betCents"])
data class WolfFrameGridEntity(
    val machineId: String,
    val denomCents: Long,
    val betCents: Long,
    /** Comma-separated 15 integers (0=NONE, 1=STRAW, 2=STICK, 3=BRICK) in row-major order. */
    val encodedFrames: String,
    val updatedAtMs: Long = System.currentTimeMillis(),
)
