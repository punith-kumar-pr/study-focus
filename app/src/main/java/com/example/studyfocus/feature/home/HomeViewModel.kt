package com.example.studyfocus.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfocus.domain.model.FocusSessionState
import com.example.studyfocus.domain.repository.FocusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class HomeUiState(
    val formattedDate: String = "",
    val totalFocusTimeFormatted: String = "0h 0m",
    val completedSessionsCount: Int = 0,
    val isSessionActive: Boolean = false,
    val activeSessionTimeRemaining: String = ""
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val focusRepository: FocusRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        focusRepository.getTodayTotalMinutes(),
        focusRepository.getTodayCompletedCount(),
        focusRepository.sessionState
    ) { totalMinutes, completedCount, sessionState ->
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        val totalFormatted = "${hours}h ${mins}m"

        val dateFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        val isActive = sessionState is FocusSessionState.Active
        val activeRemaining = if (sessionState is FocusSessionState.Active) {
            val m = sessionState.remainingSeconds / 60
            val s = sessionState.remainingSeconds % 60
            String.format(Locale.getDefault(), "%02d:%02d", m, s)
        } else ""

        HomeUiState(
            formattedDate = currentDate,
            totalFocusTimeFormatted = totalFormatted,
            completedSessionsCount = completedCount,
            isSessionActive = isActive,
            activeSessionTimeRemaining = activeRemaining
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )
}
