package com.example.studyfocus.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(session: FocusSessionEntity): Long

    @Update
    fun update(session: FocusSessionEntity)

    @Query("SELECT * FROM focus_sessions ORDER BY startTimeMillis DESC")
    fun getAllSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions WHERE id = :id")
    fun getSessionById(id: Long): FocusSessionEntity?

    @Query("SELECT * FROM focus_sessions WHERE isCompleted = 0 ORDER BY startTimeMillis DESC LIMIT 1")
    fun getActiveSession(): FocusSessionEntity?

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE startTimeMillis >= :startOfDayMillis AND isCompleted = 1")
    fun getTodayCompletedCount(startOfDayMillis: Long): Flow<Int>

    @Query("SELECT SUM(actualDurationMinutes) FROM focus_sessions WHERE startTimeMillis >= :startOfDayMillis")
    fun getTodayTotalMinutes(startOfDayMillis: Long): Flow<Int?>
}
