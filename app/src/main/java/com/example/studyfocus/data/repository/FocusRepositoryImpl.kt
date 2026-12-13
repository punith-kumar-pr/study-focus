package com.example.studyfocus.data.repository

import com.example.studyfocus.core.database.FocusEventDao
import com.example.studyfocus.core.database.FocusSessionDao
import com.example.studyfocus.core.database.FocusSessionEntity
import com.example.studyfocus.domain.model.FocusSession
import com.example.studyfocus.domain.model.FocusSessionState
import com.example.studyfocus.domain.repository.FocusRepository
import com.example.studyfocus.platform.focus.FocusSessionEngine
import com.example.studyfocus.platform.notifications.DndManager
import com.example.studyfocus.platform.usage.DistractionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

import com.example.studyfocus.platform.launcher.LauncherManager

@Singleton
class FocusRepositoryImpl @Inject constructor(
    private val focusSessionDao: FocusSessionDao,
    private val focusEventDao: FocusEventDao,
    private val sessionEngine: FocusSessionEngine,
    private val dndManager: DndManager,
    private val distractionMonitor: DistractionManager,
    private val launcherManager: LauncherManager
) : FocusRepository {

    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        repoScope.launch {
            val activeSession = focusSessionDao.getActiveSession()
            if (activeSession != null) {
                // Calculate elapsed time based on absolute start time
                val now = System.currentTimeMillis()
                val totalMillis = activeSession.plannedDurationMinutes * 60 * 1000L
                val elapsedMillis = now - activeSession.startTimeMillis
                val remainingMillis = totalMillis - elapsedMillis

                if (remainingMillis > 0) {
                    // Restore active session
                    launcherManager.enableLauncherComponent(true)
                    if (activeSession.dndEnabled) {
                        dndManager.enableDnd()
                    }
                    if (activeSession.distractionMonitoringEnabled) {
                        distractionMonitor.startMonitoring(activeSession.id)
                    }
                    sessionEngine.restore(
                        sessionId = activeSession.id,
                        remainingSeconds = remainingMillis / 1000L,
                        totalSeconds = activeSession.plannedDurationMinutes * 60L,
                        profileName = activeSession.profileName
                    )
                } else {
                    // It finished while we were dead
                    launcherManager.enableLauncherComponent(false)
                    val updated = activeSession.copy(
                        actualDurationMinutes = activeSession.plannedDurationMinutes,
                        isCompleted = true
                    )
                    focusSessionDao.update(updated)
                }
            } else {
                launcherManager.enableLauncherComponent(false)
            }
        }
    }

    override val sessionState: StateFlow<FocusSessionState> = sessionEngine.sessionState

    override fun getAllSessions(): Flow<List<FocusSession>> {
        return focusSessionDao.getAllSessions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getTodayCompletedCount(): Flow<Int> {
        val startOfDay = getStartOfDayMillis()
        return focusSessionDao.getTodayCompletedCount(startOfDay)
    }

    override fun getTodayTotalMinutes(): Flow<Int> {
        val startOfDay = getStartOfDayMillis()
        return focusSessionDao.getTodayTotalMinutes(startOfDay).map { it ?: 0 }
    }

    override fun getTodayDistractionsCount(): Flow<Int> {
        val startOfDay = getStartOfDayMillis()
        return focusEventDao.getTodayDistractionCount(startOfDay)
    }

    override suspend fun startSession(
        durationMinutes: Int,
        profileName: String,
        dndEnabled: Boolean,
        distractionMonitoring: Boolean
    ): Long = withContext(Dispatchers.IO) {
        val entity = FocusSessionEntity(
            startTimeMillis = System.currentTimeMillis(),
            plannedDurationMinutes = durationMinutes,
            profileName = profileName,
            dndEnabled = dndEnabled,
            distractionMonitoringEnabled = distractionMonitoring
        )
        val id = focusSessionDao.insert(entity)
        launcherManager.enableLauncherComponent(true)
        if (dndEnabled) {
            dndManager.enableDnd()
        }
        if (distractionMonitoring) {
            distractionMonitor.startMonitoring(id)
        }
        sessionEngine.start(
            sessionId = id,
            durationMinutes = durationMinutes,
            profileName = profileName
        )
        id
    }

    override suspend fun endSessionEarly(): FocusSession? = withContext(Dispatchers.IO) {
        val state = sessionEngine.sessionState.value
        if (state is FocusSessionState.Active) {
            val elapsedSecs = sessionEngine.stop()
            dndManager.disableDnd()
            distractionMonitor.stopMonitoring()
            launcherManager.enableLauncherComponent(false)
            val actualMins = (elapsedSecs / 60L).toInt()
            val entity = focusSessionDao.getSessionById(state.sessionId)
            if (entity != null) {
                val updated = entity.copy(
                    actualDurationMinutes = actualMins,
                    isCompleted = false
                )
                focusSessionDao.update(updated)
                return@withContext updated.toDomain()
            }
        }
        null
    }

    override suspend fun completeSession(): FocusSession? = withContext(Dispatchers.IO) {
        val state = sessionEngine.sessionState.value
        if (state is FocusSessionState.Completed) {
            sessionEngine.complete()
            dndManager.disableDnd()
            distractionMonitor.stopMonitoring()
            launcherManager.enableLauncherComponent(false)
            val entity = focusSessionDao.getSessionById(state.sessionId)
            if (entity != null) {
                val updated = entity.copy(
                    actualDurationMinutes = state.durationMinutes,
                    isCompleted = true
                )
                focusSessionDao.update(updated)
                return@withContext updated.toDomain()
            }
        }
        null
    }

    private fun getStartOfDayMillis(): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun FocusSessionEntity.toDomain() = FocusSession(
        id = id,
        startTimeMillis = startTimeMillis,
        plannedDurationMinutes = plannedDurationMinutes,
        actualDurationMinutes = actualDurationMinutes,
        profileName = profileName,
        isCompleted = isCompleted,
        dndEnabled = dndEnabled,
        distractionMonitoringEnabled = distractionMonitoringEnabled
    )
}
