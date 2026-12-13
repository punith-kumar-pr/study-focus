package com.example.studyfocus.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_schedules")
data class FocusScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val startHour: Int,
    val startMinute: Int,
    val durationMinutes: Int,
    val daysDescription: String = "Mon, Tue, Wed, Thu, Fri",
    val isEnabled: Boolean = true
)
