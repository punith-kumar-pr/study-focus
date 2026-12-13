package com.example.studyfocus.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val startTimeMillis: Long,
    val plannedDurationMinutes: Int,
    val actualDurationMinutes: Int = 0,
    val profileName: String = "Deep Focus",
    val isCompleted: Boolean = false,
    val dndEnabled: Boolean = true,
    val distractionMonitoringEnabled: Boolean = true
)
