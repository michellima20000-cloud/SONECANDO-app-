package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "location_alarms")
data class LocationAlarm(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val radiusInMeters: Double,
    val isEnabled: Boolean = true,
    val isTriggered: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "location_presets")
data class LocationPreset(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, // e.g. "Casa", "Trabalho", etc.
    val iconName: String, // Icon ID or description
    val latitude: Double,
    val longitude: Double
)
