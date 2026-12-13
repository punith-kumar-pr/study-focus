package com.example.studyfocus.feature.launcher

import android.content.Intent
import com.example.studyfocus.domain.model.AppInfo
import com.example.studyfocus.domain.model.FocusSession
import com.example.studyfocus.domain.model.FocusSessionState
import com.example.studyfocus.domain.repository.AppRepository
import com.example.studyfocus.domain.repository.FocusRepository
import com.example.studyfocus.platform.launcher.LauncherManager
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
class LauncherViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeAppsFlow = MutableStateFlow<List<AppInfo>>(emptyList())
    private val fakeSessionStateFlow = MutableStateFlow<FocusSessionState>(
        FocusSessionState.Active(
            sessionId = 1L,
            profileName = "Deep Focus",
            remainingSeconds = 1500L,
            totalSeconds = 1500L,
            progress = 1.0f
        )
    )

    private val fakeRepository = object : AppRepository {
        override fun getInstalledApps(): Flow<List<AppInfo>> = fakeAppsFlow
        override suspend fun setAppAllowed(packageName: String, isAllowed: Boolean) {}
    }

    private val fakeFocusRepository = object : FocusRepository {
        override val sessionState: StateFlow<FocusSessionState> = fakeSessionStateFlow
        override fun getAllSessions(): Flow<List<FocusSession>> = MutableStateFlow(emptyList())
        override fun getTodayCompletedCount(): Flow<Int> = MutableStateFlow(0)
        override fun getTodayTotalMinutes(): Flow<Int> = MutableStateFlow(0)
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

    private val fakeLauncherManager = object : LauncherManager {
        var isDefault = false
        override fun isDefaultLauncher(): Boolean = isDefault
        override fun createRequestDefaultLauncherIntent(): Intent = Intent()
        override fun launchApp(packageName: String): Boolean = true
        override fun enableLauncherComponent(enabled: Boolean) {}
        override fun isLauncherComponentEnabled(): Boolean = false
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
    fun `uiState filters allowed apps correctly`() = runTest {
        val sampleApps = listOf(
            AppInfo("com.calc", "Calculator", null, true),
            AppInfo("com.game", "Game", null, false)
        )
        fakeAppsFlow.value = sampleApps

        val viewModel = LauncherViewModel(fakeRepository, fakeLauncherManager, fakeFocusRepository)
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.allowedApps.size)
        assertEquals("Calculator", state.allowedApps.first().name)
        assertEquals("25:00", state.remainingTimeFormatted)

        collectJob.cancel()
    }

    @Test
    fun `search query filters allApps correctly`() = runTest {
        val sampleApps = listOf(
            AppInfo("com.calc", "Calculator", null, true),
            AppInfo("com.calendar", "Calendar", null, false),
            AppInfo("com.notes", "Notes", null, false)
        )
        fakeAppsFlow.value = sampleApps

        val viewModel = LauncherViewModel(fakeRepository, fakeLauncherManager, fakeFocusRepository)
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onSearchQueryChange("Cal")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.allApps.size)

        collectJob.cancel()
    }
}
