package com.example.studyfocus.feature.statistics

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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StatisticsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val sessionsFlow = MutableStateFlow<List<FocusSession>>(emptyList())
    private val distractionsFlow = MutableStateFlow(4)

    private val fakeRepository = object : FocusRepository {
        override val sessionState: StateFlow<FocusSessionState> = MutableStateFlow(FocusSessionState.Idle)
        override fun getAllSessions(): Flow<List<FocusSession>> = sessionsFlow
        override fun getTodayCompletedCount(): Flow<Int> = MutableStateFlow(0)
        override fun getTodayTotalMinutes(): Flow<Int> = MutableStateFlow(0)
        override fun getTodayDistractionsCount(): Flow<Int> = distractionsFlow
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
    fun `uiState calculates statistics correctly from sessions and distractions`() = runTest {
        val sampleSessions = listOf(
            FocusSession(
                id = 1L,
                startTimeMillis = 1000L,
                plannedDurationMinutes = 60,
                actualDurationMinutes = 60,
                isCompleted = true
            ),
            FocusSession(
                id = 2L,
                startTimeMillis = 2000L,
                plannedDurationMinutes = 40,
                actualDurationMinutes = 30,
                isCompleted = false
            ),
            FocusSession(
                id = 3L,
                startTimeMillis = 3000L,
                plannedDurationMinutes = 90,
                actualDurationMinutes = 90,
                isCompleted = true
            )
        )
        sessionsFlow.value = sampleSessions

        val viewModel = StatisticsViewModel(fakeRepository)
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        // Total minutes: 60 + 30 + 90 = 180 min = 3h 0m
        assertEquals("3h 0m", state.totalFocusFormatted)
        // Completed sessions average: (60 + 90) / 2 = 75m
        assertEquals("75m", state.avgSessionFormatted)
        // Longest session: 90m
        assertEquals("90m", state.longestSessionFormatted)
        // Distractions count: 4
        assertEquals(4, state.distractionsCount)
        assertEquals(2, state.completedSessionsCount)

        collectJob.cancel()
    }
}
