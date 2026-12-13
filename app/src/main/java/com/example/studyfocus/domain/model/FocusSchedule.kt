package com.example.studyfocus.domain.model

data class FocusSchedule(
    val id: Long = 0,
    val title: String,
    val startHour: Int,
    val startMinute: Int,
    val durationMinutes: Int,
    val daysDescription: String = "Mon, Tue, Wed, Thu, Fri",
    val isEnabled: Boolean = true
)
