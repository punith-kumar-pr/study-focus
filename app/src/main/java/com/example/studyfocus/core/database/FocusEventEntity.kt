package com.example.studyfocus.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_events")
data class FocusEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sessionId: Long,
    val timestampMillis: Long,
    val packageName: String,
    val eventType: String = "DISTRACTION_ATTEMPT"
)
