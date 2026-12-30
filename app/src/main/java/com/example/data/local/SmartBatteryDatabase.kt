package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BatterySampleEntity::class,
        ChargingSessionEntity::class,
        OptimizationLogEntity::class,
        AlertEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SmartBatteryDatabase : RoomDatabase() {
    abstract fun batteryDao(): BatteryDao

    companion object {
        @Volatile
        private var INSTANCE: SmartBatteryDatabase? = null

        fun getInstance(context: Context): SmartBatteryDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SmartBatteryDatabase::class.java,
                    "smartbattery_offline.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
