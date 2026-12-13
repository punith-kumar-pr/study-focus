package com.example.studyfocus.platform.focus

import com.example.studyfocus.core.common.TimeProvider
import com.example.studyfocus.domain.model.FocusSessionState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FocusSessionEngine @Inject constructor(
    private val timeProvider: TimeProvider
) {

    private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickerJob: Job? = null

    private val _sessionState = MutableStateFlow<FocusSessionState>(FocusSessionState.Idle)
    val sessionState: StateFlow<FocusSessionState> = _sessionState.asStateFlow()

    private var activeSessionId: Long = 0
    private var activeProfileName: String = "Deep Focus"
    private var totalDurationSeconds: Long = 0
    private var targetElapsedRealtime: Long = 0
    private var isPaused: Boolean = false
    private var remainingSecondsOnPause: Long = 0

    fun start(
        sessionId: Long,
        durationMinutes: Int,
        profileName: String
    ) {
        activeSessionId = sessionId
        activeProfileName = profileName
        totalDurationSeconds = durationMinutes * 60L
        val totalDurationMillis = totalDurationSeconds * 1000L
        targetElapsedRealtime = timeProvider.elapsedRealtime() + totalDurationMillis
        isPaused = false

        _sessionState.value = FocusSessionState.Active(
            sessionId = sessionId,
            profileName = profileName,
            remainingSeconds = totalDurationSeconds,
            totalSeconds = totalDurationSeconds,
            progress = 1.0f,
            isPaused = false
        )

        startTicker()
    }

    fun restore(
        sessionId: Long,
        remainingSeconds: Long,
        totalSeconds: Long,
        profileName: String
    ) {
        activeSessionId = sessionId
        activeProfileName = profileName
        totalDurationSeconds = totalSeconds
        val remainingMillis = remainingSeconds * 1000L
        targetElapsedRealtime = timeProvider.elapsedRealtime() + remainingMillis
        isPaused = false

        _sessionState.value = FocusSessionState.Active(
            sessionId = sessionId,
            profileName = profileName,
            remainingSeconds = remainingSeconds,
            totalSeconds = totalSeconds,
            progress = remainingSeconds.toFloat() / totalSeconds.toFloat(),
            isPaused = false
        )

        startTicker()
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = engineScope.launch {
            while (isActive) {
                delay(1000L)
                if (!isPaused) {
                    val remainingMillis = targetElapsedRealtime - timeProvider.elapsedRealtime()
                    val remainingSecs = (remainingMillis / 1000L).coerceAtLeast(0L)
                    val progress = if (totalDurationSeconds > 0) {
                        remainingSecs.toFloat() / totalDurationSeconds.toFloat()
                    } else 0f

                    if (remainingSecs <= 0L) {
                        val durationMins = (totalDurationSeconds / 60L).toInt()
                        _sessionState.value = FocusSessionState.Completed(
                            sessionId = activeSessionId,
                            durationMinutes = durationMins
                        )
                        break
                    } else {
                        _sessionState.value = FocusSessionState.Active(
                            sessionId = activeSessionId,
                            profileName = activeProfileName,
                            remainingSeconds = remainingSecs,
                            totalSeconds = totalDurationSeconds,
                            progress = progress,
                            isPaused = false
                        )
                    }
                }
            }
        }
    }

    fun pause() {
        if (isPaused) return
        val remainingMillis = targetElapsedRealtime - timeProvider.elapsedRealtime()
        remainingSecondsOnPause = (remainingMillis / 1000L).coerceAtLeast(0L)
        isPaused = true

        val progress = if (totalDurationSeconds > 0) {
            remainingSecondsOnPause.toFloat() / totalDurationSeconds.toFloat()
        } else 0f

        _sessionState.value = FocusSessionState.Active(
            sessionId = activeSessionId,
            profileName = activeProfileName,
            remainingSeconds = remainingSecondsOnPause,
            totalSeconds = totalDurationSeconds,
            progress = progress,
            isPaused = true
        )
    }

    fun resume() {
        if (!isPaused) return
        targetElapsedRealtime = timeProvider.elapsedRealtime() + (remainingSecondsOnPause * 1000L)
        isPaused = false
    }

    fun stop(): Long {
        tickerJob?.cancel()
        val elapsedSecs = if (totalDurationSeconds > 0) {
            val remainingMillis = targetElapsedRealtime - timeProvider.elapsedRealtime()
            val remainingSecs = (remainingMillis / 1000L).coerceAtLeast(0L)
            (totalDurationSeconds - remainingSecs).coerceAtLeast(0L)
        } else 0L

        _sessionState.value = FocusSessionState.Idle
        return elapsedSecs
    }

    fun complete() {
        tickerJob?.cancel()
        _sessionState.value = FocusSessionState.Idle
    }
}
