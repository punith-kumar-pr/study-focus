package com.example.studyfocus.domain.repository

import com.example.studyfocus.domain.model.FocusSession
import com.example.studyfocus.domain.model.FocusSessionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface FocusRepository {
    val sessionState: StateFlow<FocusSessionState>

    fun getAllSessions(): Flow<List<FocusSession>>
    fun getTodayCompletedCount(): Flow<Int>
    fun getTodayTotalMinutes(): Flow<Int>
    fun getTodayDistractionsCount(): Flow<Int>

    suspend fun startSession(
        durationMinutes: Int,
        profileName: String,
        dndEnabled: Boolean,
        distractionMonitoring: Boolean
    ): Long

    suspend fun endSessionEarly(): FocusSession?
    suspend fun completeSession(): FocusSession?
}
