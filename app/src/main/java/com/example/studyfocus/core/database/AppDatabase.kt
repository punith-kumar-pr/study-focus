package com.example.studyfocus.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        AllowedAppEntity::class,
        FocusSessionEntity::class,
        FocusEventEntity::class,
        FocusScheduleEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun allowedAppDao(): AllowedAppDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun focusEventDao(): FocusEventDao
    abstract fun focusScheduleDao(): FocusScheduleDao
}
