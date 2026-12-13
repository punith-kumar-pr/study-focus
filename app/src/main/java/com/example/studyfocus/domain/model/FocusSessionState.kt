package com.example.studyfocus.domain.model

sealed interface FocusSessionState {
    data object Idle : FocusSessionState

    data class Active(
        val sessionId: Long,
        val profileName: String,
        val remainingSeconds: Long,
        val totalSeconds: Long,
        val progress: Float,
        val isPaused: Boolean = false
    ) : FocusSessionState

    data class Completed(
        val sessionId: Long,
        val durationMinutes: Int
    ) : FocusSessionState
}
