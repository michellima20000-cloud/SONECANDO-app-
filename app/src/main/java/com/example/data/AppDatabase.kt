package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [LocationAlarm::class, LocationPreset::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "location_alarm_db"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val dao = database.alarmDao()
                    // Prepopulate presets
                    if (dao.getPresetsCount() == 0) {
                        dao.insertPreset(
                            LocationPreset(
                                name = "Casa",
                                iconName = "home",
                                latitude = -23.5615,
                                longitude = -46.6560
                            )
                        )
                        dao.insertPreset(
                            LocationPreset(
                                name = "Trabalho",
                                iconName = "work",
                                latitude = -23.5505,
                                longitude = -46.6333
                            )
                        )
                    }
                }
            }
        }
    }
}
