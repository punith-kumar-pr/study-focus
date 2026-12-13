package com.example.studyfocus.platform.focus

import com.example.studyfocus.core.common.TimeProvider
import com.example.studyfocus.domain.model.FocusSessionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FocusSessionEngineTest {

    private var fakeElapsed = 100000L

    private val fakeTimeProvider = object : TimeProvider {
        override fun elapsedRealtime(): Long = fakeElapsed
        override fun currentTimeMillis(): Long = 1000000L
    }

    @Test
    fun `start initializes Active state with planned seconds`() {
        val engine = FocusSessionEngine(fakeTimeProvider)

        engine.start(sessionId = 1L, durationMinutes = 25, profileName = "Deep Focus")

        val state = engine.sessionState.value
        assertTrue(state is FocusSessionState.Active)
        val active = state as FocusSessionState.Active
        assertEquals(1L, active.sessionId)
        assertEquals(1500L, active.remainingSeconds)
        assertEquals(1500L, active.totalSeconds)
        assertEquals(1.0f, active.progress, 0.01f)
    }

    @Test
    fun `pause updates isPaused flag`() {
        val engine = FocusSessionEngine(fakeTimeProvider)
        engine.start(sessionId = 1L, durationMinutes = 25, profileName = "Deep Focus")

        fakeElapsed += 300000L // 5 minutes elapsed

        engine.pause()

        val state = engine.sessionState.value
        assertTrue(state is FocusSessionState.Active)
        val active = state as FocusSessionState.Active
        assertTrue(active.isPaused)
        assertEquals(1200L, active.remainingSeconds)
    }

    @Test
    fun `stop returns elapsed seconds and resets to Idle`() {
        val engine = FocusSessionEngine(fakeTimeProvider)
        engine.start(sessionId = 1L, durationMinutes = 25, profileName = "Deep Focus")

        fakeElapsed += 600000L // 10 minutes elapsed

        val elapsed = engine.stop()

        assertEquals(600L, elapsed)
        assertEquals(FocusSessionState.Idle, engine.sessionState.value)
    }
}
