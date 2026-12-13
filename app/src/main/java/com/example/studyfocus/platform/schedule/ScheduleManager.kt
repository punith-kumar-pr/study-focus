package com.example.studyfocus.platform.schedule

import com.example.studyfocus.domain.model.FocusSchedule

interface ScheduleManager {
    fun scheduleSession(schedule: FocusSchedule)
    fun cancelScheduledSession(scheduleId: Long)
}
