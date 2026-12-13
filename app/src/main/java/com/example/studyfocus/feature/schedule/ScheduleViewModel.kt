package com.example.studyfocus.feature.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfocus.domain.model.FocusSchedule
import com.example.studyfocus.domain.repository.ScheduleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val scheduleRepository: ScheduleRepository
) : ViewModel() {

    val schedules: StateFlow<List<FocusSchedule>> = scheduleRepository.getAllSchedules()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addSampleSchedule() {
        viewModelScope.launch {
            scheduleRepository.saveSchedule(
                FocusSchedule(
                    title = "Daily Study Session",
                    startHour = 9,
                    startMinute = 0,
                    durationMinutes = 45,
                    daysDescription = "Mon, Tue, Wed, Thu, Fri",
                    isEnabled = true
                )
            )
        }
    }

    fun toggleSchedule(id: Long, isEnabled: Boolean) {
        viewModelScope.launch {
            scheduleRepository.toggleScheduleEnabled(id, isEnabled)
        }
    }

    fun deleteSchedule(id: Long) {
        viewModelScope.launch {
            scheduleRepository.deleteSchedule(id)
        }
    }
}
