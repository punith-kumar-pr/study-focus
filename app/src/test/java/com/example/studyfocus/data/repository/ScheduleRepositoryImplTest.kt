package com.example.studyfocus.data.repository

import com.example.studyfocus.core.database.FocusScheduleDao
import com.example.studyfocus.core.database.FocusScheduleEntity
import com.example.studyfocus.domain.model.FocusSchedule
import com.example.studyfocus.platform.schedule.ScheduleManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleRepositoryImplTest {

    private val schedules = mutableMapOf<Long, FocusScheduleEntity>()
    private var nextId = 1L

    private val fakeDao = object : FocusScheduleDao {
        override fun insert(schedule: FocusScheduleEntity): Long {
            val id = nextId++
            schedules[id] = schedule.copy(id = id)
            return id
        }

        override fun update(schedule: FocusScheduleEntity) {
            schedules[schedule.id] = schedule
        }

        override fun delete(id: Long) {
            schedules.remove(id)
        }

        override fun getAllSchedules(): Flow<List<FocusScheduleEntity>> =
            MutableStateFlow(schedules.values.toList())
    }

    private var scheduledAlarmId: Long? = null
    private var cancelledAlarmId: Long? = null

    private val fakeScheduleManager = object : ScheduleManager {
        override fun scheduleSession(schedule: FocusSchedule) {
            scheduledAlarmId = schedule.id
        }

        override fun cancelScheduledSession(scheduleId: Long) {
            cancelledAlarmId = scheduleId
        }
    }

    @Test
    fun `saveSchedule inserts entity and registers alarm when enabled`() = runTest {
        val repository = ScheduleRepositoryImpl(fakeDao, fakeScheduleManager)

        val schedule = FocusSchedule(
            title = "Morning Study",
            startHour = 8,
            startMinute = 30,
            durationMinutes = 60,
            isEnabled = true
        )

        val id = repository.saveSchedule(schedule)

        assertEquals(1L, id)
        assertEquals(1L, scheduledAlarmId)
        assertTrue(schedules.containsKey(1L))
    }

    @Test
    fun `deleteSchedule removes entity and cancels alarm`() = runTest {
        val repository = ScheduleRepositoryImpl(fakeDao, fakeScheduleManager)

        val id = repository.saveSchedule(
            FocusSchedule(
                title = "Evening Study",
                startHour = 19,
                startMinute = 0,
                durationMinutes = 45,
                isEnabled = true
            )
        )

        repository.deleteSchedule(id)

        assertEquals(id, cancelledAlarmId)
        assertTrue(!schedules.containsKey(id))
    }
}
