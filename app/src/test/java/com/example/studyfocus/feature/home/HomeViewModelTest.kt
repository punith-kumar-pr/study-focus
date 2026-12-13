package com.example.studyfocus.feature.home

import com.example.studyfocus.domain.model.FocusSession
import com.example.studyfocus.domain.model.FocusSessionState
import com.example.studyfocus.domain.repository.FocusRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val totalMinutesFlow = MutableStateFlow(135)
    private val completedCountFlow = MutableStateFlow(3)
    private val sessionStateFlow = MutableStateFlow<FocusSessionState>(FocusSessionState.Idle)

    private val fakeRepository = object : FocusRepository {
        override val sessionState: StateFlow<FocusSessionState> = sessionStateFlow
        override fun getAllSessions(): Flow<List<FocusSession>> = MutableStateFlow(emptyList())
        override fun getTodayCompletedCount(): Flow<Int> = completedCountFlow
        override fun getTodayTotalMinutes(): Flow<Int> = totalMinutesFlow
        override fun getTodayDistractionsCount(): Flow<Int> = MutableStateFlow(0)
        override suspend fun startSession(
            durationMinutes: Int,
            profileName: String,
            dndEnabled: Boolean,
            distractionMonitoring: Boolean
        ): Long = 1L
        override suspend fun endSessionEarly(): FocusSession? = null
        override suspend fun completeSession(): FocusSession? = null
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState formats total focus time and sessions count correctly`() = runTest {
        val viewModel = HomeViewModel(fakeRepository)
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("2h 15m", state.totalFocusTimeFormatted)
        assertEquals(3, state.completedSessionsCount)
        assertFalse(state.isSessionActive)

        collectJob.cancel()
    }
}
