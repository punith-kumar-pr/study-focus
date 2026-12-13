package com.example.studyfocus.data.repository

import com.example.studyfocus.core.database.FocusScheduleDao
import com.example.studyfocus.core.database.FocusScheduleEntity
import com.example.studyfocus.domain.model.FocusSchedule
import com.example.studyfocus.domain.repository.ScheduleRepository
import com.example.studyfocus.platform.schedule.ScheduleManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleRepositoryImpl @Inject constructor(
    private val focusScheduleDao: FocusScheduleDao,
    private val scheduleManager: ScheduleManager
) : ScheduleRepository {

    override fun getAllSchedules(): Flow<List<FocusSchedule>> {
        return focusScheduleDao.getAllSchedules().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveSchedule(schedule: FocusSchedule): Long = withContext(Dispatchers.IO) {
        val entity = FocusScheduleEntity(
            id = schedule.id,
            title = schedule.title,
            startHour = schedule.startHour,
            startMinute = schedule.startMinute,
            durationMinutes = schedule.durationMinutes,
            daysDescription = schedule.daysDescription,
            isEnabled = schedule.isEnabled
        )
        val id = focusScheduleDao.insert(entity)
        if (schedule.isEnabled) {
            scheduleManager.scheduleSession(schedule.copy(id = id))
        }
        id
    }

    override suspend fun toggleScheduleEnabled(id: Long, isEnabled: Boolean) = withContext(Dispatchers.IO) {
        // We can load and update or cancel/reschedule
        if (!isEnabled) {
            scheduleManager.cancelScheduledSession(id)
        }
    }

    override suspend fun deleteSchedule(id: Long) = withContext(Dispatchers.IO) {
        scheduleManager.cancelScheduledSession(id)
        focusScheduleDao.delete(id)
    }

    private fun FocusScheduleEntity.toDomain() = FocusSchedule(
        id = id,
        title = title,
        startHour = startHour,
        startMinute = startMinute,
        durationMinutes = durationMinutes,
        daysDescription = daysDescription,
        isEnabled = isEnabled
    )
}
