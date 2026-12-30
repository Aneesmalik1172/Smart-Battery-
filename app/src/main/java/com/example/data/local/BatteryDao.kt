package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BatteryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSample(sample: BatterySampleEntity)

    @Query("SELECT * FROM battery_samples ORDER BY timestampMs DESC LIMIT :limit")
    fun observeRecentSamples(limit: Int = 120): Flow<List<BatterySampleEntity>>

    @Query("SELECT * FROM battery_samples WHERE timestampMs >= :sinceMs ORDER BY timestampMs ASC")
    fun observeSamplesSince(sinceMs: Long): Flow<List<BatterySampleEntity>>

    @Query("SELECT * FROM battery_samples WHERE timestampMs >= :sinceMs ORDER BY timestampMs ASC")
    suspend fun getSamplesSince(sinceMs: Long): List<BatterySampleEntity>

    @Query("SELECT * FROM battery_samples ORDER BY timestampMs DESC LIMIT 1")
    suspend fun getLatestSample(): BatterySampleEntity?

    @Query("DELETE FROM battery_samples WHERE timestampMs < :cutoffMs")
    suspend fun deleteSamplesOlderThan(cutoffMs: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChargingSession(session: ChargingSessionEntity): Long

    @Update
    suspend fun updateChargingSession(session: ChargingSessionEntity)

    @Query("SELECT * FROM charging_sessions WHERE endTimestampMs IS NULL ORDER BY startTimestampMs DESC LIMIT 1")
    suspend fun getOpenChargingSession(): ChargingSessionEntity?

    @Query("SELECT * FROM charging_sessions ORDER BY startTimestampMs DESC LIMIT :limit")
    fun observeChargingSessions(limit: Int = 50): Flow<List<ChargingSessionEntity>>

    @Query("SELECT * FROM charging_sessions WHERE startTimestampMs >= :sinceMs ORDER BY startTimestampMs DESC")
    suspend fun getChargingSessionsSince(sinceMs: Long): List<ChargingSessionEntity>

    @Query("DELETE FROM charging_sessions WHERE startTimestampMs < :cutoffMs")
    suspend fun deleteChargingSessionsOlderThan(cutoffMs: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOptimizationLog(log: OptimizationLogEntity)

    @Query("SELECT * FROM optimization_logs ORDER BY timestampMs DESC LIMIT :limit")
    fun observeOptimizationLogs(limit: Int = 30): Flow<List<OptimizationLogEntity>>

    @Query("SELECT * FROM optimization_logs WHERE timestampMs >= :sinceMs ORDER BY timestampMs DESC")
    suspend fun getOptimizationLogsSince(sinceMs: Long): List<OptimizationLogEntity>

    @Query("DELETE FROM optimization_logs WHERE timestampMs < :cutoffMs")
    suspend fun deleteOptimizationLogsOlderThan(cutoffMs: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlertEvent(event: AlertEventEntity)

    @Query("SELECT * FROM alert_events ORDER BY timestampMs DESC LIMIT :limit")
    fun observeAlertEvents(limit: Int = 40): Flow<List<AlertEventEntity>>

    @Query("DELETE FROM alert_events WHERE timestampMs < :cutoffMs")
    suspend fun deleteAlertsOlderThan(cutoffMs: Long)

    @Query("DELETE FROM battery_samples")
    suspend fun clearSamples()

    @Query("DELETE FROM charging_sessions")
    suspend fun clearSessions()

    @Query("DELETE FROM optimization_logs")
    suspend fun clearOptimizationLogs()

    @Query("DELETE FROM alert_events")
    suspend fun clearAlerts()
}
