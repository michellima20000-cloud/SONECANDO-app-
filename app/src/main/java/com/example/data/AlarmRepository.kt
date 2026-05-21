package com.example.data

import kotlinx.coroutines.flow.Flow

class AlarmRepository(private val alarmDao: AlarmDao) {

    val allAlarms: Flow<List<LocationAlarm>> = alarmDao.getAllAlarmsFlow()
    val activeAlarms: Flow<List<LocationAlarm>> = alarmDao.getActiveAlarms()
    val allPresets: Flow<List<LocationPreset>> = alarmDao.getAllPresetsFlow()

    suspend fun insertAlarm(alarm: LocationAlarm): Long {
        return alarmDao.insertAlarm(alarm)
    }

    suspend fun updateAlarm(alarm: LocationAlarm) {
        alarmDao.updateAlarm(alarm)
    }

    suspend fun deleteAlarm(alarm: LocationAlarm) {
        alarmDao.deleteAlarm(alarm)
    }

    suspend fun deleteAlarmById(id: Long) {
        alarmDao.deleteAlarmById(id)
    }

    suspend fun getAlarmById(id: Long): LocationAlarm? {
        return alarmDao.getAlarmById(id)
    }

    suspend fun insertPreset(preset: LocationPreset): Long {
        return alarmDao.insertPreset(preset)
    }

    suspend fun deletePreset(preset: LocationPreset) {
        alarmDao.deletePreset(preset)
    }
}
