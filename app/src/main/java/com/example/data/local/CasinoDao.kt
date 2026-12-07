package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CasinoDao {

    @Query("SELECT * FROM machine_stats")
    fun observeAllMachineStats(): Flow<List<MachineStatsEntity>>

    @Query("SELECT * FROM machine_stats WHERE machineId = :machineId")
    suspend fun getMachineStats(machineId: String): MachineStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMachineStats(stats: MachineStatsEntity)

    @Query("SELECT * FROM spin_records ORDER BY timestampMs DESC LIMIT 30")
    fun observeRecentNotableSpins(): Flow<List<SpinRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpinRecord(record: SpinRecordEntity)

    @Query("DELETE FROM spin_records WHERE id NOT IN (SELECT id FROM spin_records ORDER BY timestampMs DESC LIMIT 40)")
    suspend fun pruneOldSpinRecords()

    @Query("SELECT * FROM wolf_frame_grids WHERE machineId = :machineId AND denomCents = :denomCents AND betCents = :betCents")
    fun observeWolfFrameGrid(
        machineId: String,
        denomCents: Long,
        betCents: Long,
    ): Flow<WolfFrameGridEntity?>

    @Query("SELECT * FROM wolf_frame_grids WHERE machineId = :machineId AND denomCents = :denomCents AND betCents = :betCents")
    suspend fun getWolfFrameGrid(
        machineId: String,
        denomCents: Long,
        betCents: Long,
    ): WolfFrameGridEntity?

    @Query("SELECT * FROM wolf_frame_grids WHERE machineId = :machineId")
    fun observeAllWolfFrameGrids(machineId: String): Flow<List<WolfFrameGridEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWolfFrameGrid(entity: WolfFrameGridEntity)

    @Query("DELETE FROM wolf_frame_grids WHERE machineId = :machineId AND denomCents = :denomCents AND betCents = :betCents")
    suspend fun clearWolfFrameGrid(
        machineId: String,
        denomCents: Long,
        betCents: Long,
    )
}
