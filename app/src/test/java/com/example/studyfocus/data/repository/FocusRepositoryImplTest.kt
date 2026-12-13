package com.example.studyfocus.data.repository

import android.content.Intent
import com.example.studyfocus.core.database.FocusEventDao
import com.example.studyfocus.core.database.FocusEventEntity
import com.example.studyfocus.core.database.FocusSessionDao
import com.example.studyfocus.core.database.FocusSessionEntity
import com.example.studyfocus.platform.focus.FocusSessionEngine
import com.example.studyfocus.platform.notifications.DndManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FocusRepositoryImplTest {

    private val sessions = mutableMapOf<Long, FocusSessionEntity>()
    private var nextId = 1L

    private val fakeDao = object : FocusSessionDao {
        override fun insert(session: FocusSessionEntity): Long {
            val id = nextId++
            sessions[id] = session.copy(id = id)
            return id
        }

        override fun update(session: FocusSessionEntity) {
            sessions[session.id] = session
        }

        override fun getAllSessions(): Flow<List<FocusSessionEntity>> = MutableStateFlow(sessions.values.toList())
        override fun getSessionById(id: Long): FocusSessionEntity? = sessions[id]
        override fun getTodayCompletedCount(startOfDayMillis: Long): Flow<Int> = MutableStateFlow(0)
        override fun getTodayTotalMinutes(startOfDayMillis: Long): Flow<Int?> = MutableStateFlow(0)
        override fun getActiveSession(): FocusSessionEntity? = sessions.values.firstOrNull { !it.isCompleted }
    }

    private val fakeEventDao = object : FocusEventDao {
        override fun insert(event: FocusEventEntity): Long = 1L
        override fun getEventsForSession(sessionId: Long): Flow<List<FocusEventEntity>> = MutableStateFlow(emptyList())
        override fun getTodayDistractionCount(startOfDayMillis: Long): Flow<Int> = MutableStateFlow(2)
    }

    private var fakeElapsed = 100000L
    private val fakeTimeProvider = object : com.example.studyfocus.core.common.TimeProvider {
        override fun elapsedRealtime(): Long = fakeElapsed
        override fun currentTimeMillis(): Long = 1000000L
    }

    private val fakeEngine = FocusSessionEngine(fakeTimeProvider)

    private var dndEnabledCalled = false
    private var dndDisabledCalled = false

    private val fakeDndManager = object : DndManager {
        override fun hasNotificationPolicyAccess(): Boolean = true
        override fun createNotificationPolicyAccessIntent(): Intent = Intent()
        override suspend fun enableDnd(): Boolean {
            dndEnabledCalled = true
            return true
        }
        override suspend fun disableDnd(): Boolean {
            dndDisabledCalled = true
            return true
        }
    }

    private var startMonitoringCalled = false
    private var stopMonitoringCalled = false

    private val fakeDistractionManager = object : com.example.studyfocus.platform.usage.DistractionManager {
        override fun startMonitoring(sessionId: Long) {
            startMonitoringCalled = true
        }
        override fun stopMonitoring() {
            stopMonitoringCalled = true
        }
    }

    private var launcherEnabledCalled = false
    private var launcherDisabledCalled = false

    private val fakeLauncherManager = object : com.example.studyfocus.platform.launcher.LauncherManager {
        override fun isDefaultLauncher(): Boolean = false
        override fun createRequestDefaultLauncherIntent(): Intent = Intent()
        override fun launchApp(packageName: String): Boolean = true
        override fun enableLauncherComponent(enabled: Boolean) {
            if (enabled) launcherEnabledCalled = true else launcherDisabledCalled = true
        }
        override fun isLauncherComponentEnabled(): Boolean = launcherEnabledCalled
    }

    @Test
    fun `startSession enables DND when requested and inserts session`() = runTest {
        val repository = FocusRepositoryImpl(
            fakeDao,
            fakeEventDao,
            fakeEngine,
            fakeDndManager,
            fakeDistractionManager,
            fakeLauncherManager
        )

        val sessionId = repository.startSession(
            durationMinutes = 25,
            profileName = "Study",
            dndEnabled = true,
            distractionMonitoring = false
        )

        assertTrue(dndEnabledCalled)
        assertEquals(1L, sessionId)
        assertEquals("Study", sessions[1L]?.profileName)
    }

    @Test
    fun `endSessionEarly disables DND and updates session record`() = runTest {
        val repository = FocusRepositoryImpl(
            fakeDao,
            fakeEventDao,
            fakeEngine,
            fakeDndManager,
            fakeDistractionManager,
            fakeLauncherManager
        )

        repository.startSession(
            durationMinutes = 25,
            profileName = "Study",
            dndEnabled = true,
            distractionMonitoring = true
        )

        val session = repository.endSessionEarly()
        assertTrue(dndDisabledCalled)
        assertTrue(stopMonitoringCalled)
        assertTrue(launcherDisabledCalled)
        assertEquals(false, session?.isCompleted)
    }
}
