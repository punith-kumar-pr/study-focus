package com.example.studyfocus.feature.launcher

import android.content.Intent
import com.example.studyfocus.domain.model.AppInfo
import com.example.studyfocus.domain.repository.AppRepository
import com.example.studyfocus.platform.launcher.LauncherManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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

    private val fakeRepository = object : AppRepository {
        override fun getInstalledApps(): Flow<List<AppInfo>> = fakeAppsFlow
        override suspend fun setAppAllowed(packageName: String, isAllowed: Boolean) {}
    }

    private val fakeLauncherManager = object : LauncherManager {
        var isDefault = false
        override fun isDefaultLauncher(): Boolean = isDefault
        override fun createRequestDefaultLauncherIntent(): Intent = Intent()
        override fun launchApp(packageName: String): Boolean = true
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

        val viewModel = LauncherViewModel(fakeRepository, fakeLauncherManager)
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.allowedApps.size)
        assertEquals("Calculator", state.allowedApps.first().name)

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

        val viewModel = LauncherViewModel(fakeRepository, fakeLauncherManager)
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
