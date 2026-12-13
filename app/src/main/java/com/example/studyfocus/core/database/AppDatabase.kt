package com.example.studyfocus.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [AllowedAppEntity::class, FocusSessionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun allowedAppDao(): AllowedAppDao
    abstract fun focusSessionDao(): FocusSessionDao
}
