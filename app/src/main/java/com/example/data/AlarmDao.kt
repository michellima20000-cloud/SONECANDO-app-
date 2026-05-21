package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmDao {
    // Alarms
    @Query("SELECT * FROM location_alarms ORDER BY createdAt DESC")
    fun getAllAlarmsFlow(): Flow<List<LocationAlarm>>

    @Query("SELECT * FROM location_alarms WHERE isEnabled = 1")
    fun getActiveAlarms(): Flow<List<LocationAlarm>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: LocationAlarm): Long

    @Update
    suspend fun updateAlarm(alarm: LocationAlarm)

    @Delete
    suspend fun deleteAlarm(alarm: LocationAlarm)

    @Query("DELETE FROM location_alarms WHERE id = :id")
    suspend fun deleteAlarmById(id: Long)

    @Query("SELECT * FROM location_alarms WHERE id = :id LIMIT 1")
    suspend fun getAlarmById(id: Long): LocationAlarm?

    // Presets
    @Query("SELECT * FROM location_presets")
    fun getAllPresetsFlow(): Flow<List<LocationPreset>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: LocationPreset): Long

    @Delete
    suspend fun deletePreset(preset: LocationPreset)

    @Query("SELECT COUNT(*) FROM location_presets")
    suspend fun getPresetsCount(): Int
}
