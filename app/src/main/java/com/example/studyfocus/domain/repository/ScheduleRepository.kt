package com.example.studyfocus.domain.repository

import com.example.studyfocus.domain.model.FocusSchedule
import kotlinx.coroutines.flow.Flow

interface ScheduleRepository {
    fun getAllSchedules(): Flow<List<FocusSchedule>>
    suspend fun saveSchedule(schedule: FocusSchedule): Long
    suspend fun toggleScheduleEnabled(id: Long, isEnabled: Boolean)
    suspend fun deleteSchedule(id: Long)
}
