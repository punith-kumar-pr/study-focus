package com.example.studyfocus.feature.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfocus.domain.repository.FocusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class StatisticsUiState(
    val totalFocusFormatted: String = "0h 0m",
    val avgSessionFormatted: String = "0m",
    val distractionsCount: Int = 0,
    val longestSessionFormatted: String = "0m",
    val completedSessionsCount: Int = 0
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val focusRepository: FocusRepository
) : ViewModel() {

    val uiState: StateFlow<StatisticsUiState> = combine(
        focusRepository.getAllSessions(),
        focusRepository.getTodayDistractionsCount()
    ) { sessions, distractions ->
        val totalMinutes = sessions.sumOf { it.actualDurationMinutes }
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        val totalFormatted = "${hours}h ${mins}m"

        val completedSessions = sessions.filter { it.isCompleted }
        val avgMins = if (completedSessions.isNotEmpty()) {
            completedSessions.sumOf { it.actualDurationMinutes } / completedSessions.size
        } else if (sessions.isNotEmpty()) {
            totalMinutes / sessions.size
        } else 0

        val longestMins = sessions.maxOfOrNull { it.actualDurationMinutes } ?: 0

        StatisticsUiState(
            totalFocusFormatted = totalFormatted,
            avgSessionFormatted = "${avgMins}m",
            distractionsCount = distractions,
            longestSessionFormatted = "${longestMins}m",
            completedSessionsCount = completedSessions.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatisticsUiState()
    )
}
