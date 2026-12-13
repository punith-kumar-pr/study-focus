package com.example.studyfocus.feature.apps

import com.example.studyfocus.domain.model.AppInfo
import com.example.studyfocus.domain.repository.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppManagerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeAppsFlow = MutableStateFlow<List<AppInfo>>(emptyList())
    private val allowedMap = mutableMapOf<String, Boolean>()

    private val fakeRepository = object : AppRepository {
        override fun getInstalledApps(): Flow<List<AppInfo>> = fakeAppsFlow

        override suspend fun setAppAllowed(packageName: String, isAllowed: Boolean) {
            allowedMap[packageName] = isAllowed
        }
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
    fun `initial state emits Success when repository emits apps`() = runTest {
        val sampleApps = listOf(
            AppInfo("com.example.app1", "App 1", null, false),
            AppInfo("com.example.app2", "App 2", null, true)
        )
        fakeAppsFlow.value = sampleApps

        val viewModel = AppManagerViewModel(fakeRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is AppManagerUiState.Success)
        assertEquals(sampleApps, (state as AppManagerUiState.Success).apps)
    }

    @Test
    fun `toggleAppAllowed invokes repository with correct values`() = runTest {
        val viewModel = AppManagerViewModel(fakeRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.toggleAppAllowed("com.example.app1", true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(true, allowedMap["com.example.app1"])
    }
}
