package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MachineStatsEntity::class,
        SpinRecordEntity::class,
        WolfFrameGridEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class CasinoDatabase : RoomDatabase() {
    abstract fun casinoDao(): CasinoDao

    companion object {
        @Volatile
        private var INSTANCE: CasinoDatabase? = null

        fun getInstance(context: Context): CasinoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CasinoDatabase::class.java,
                    "velvet_gold_casino.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
