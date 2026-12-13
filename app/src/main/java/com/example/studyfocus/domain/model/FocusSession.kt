package com.example.studyfocus.domain.model

data class FocusSession(
    val id: Long = 0,
    val startTimeMillis: Long,
    val plannedDurationMinutes: Int,
    val actualDurationMinutes: Int = 0,
    val profileName: String = "Deep Focus",
    val isCompleted: Boolean = false,
    val dndEnabled: Boolean = true,
    val distractionMonitoringEnabled: Boolean = true
)
