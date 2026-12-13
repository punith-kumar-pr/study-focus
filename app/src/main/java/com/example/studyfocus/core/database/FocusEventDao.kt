package com.example.studyfocus.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusEventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(event: FocusEventEntity): Long

    @Query("SELECT * FROM focus_events WHERE sessionId = :sessionId ORDER BY timestampMillis ASC")
    fun getEventsForSession(sessionId: Long): Flow<List<FocusEventEntity>>

    @Query("SELECT COUNT(*) FROM focus_events WHERE timestampMillis >= :startOfDayMillis")
    fun getTodayDistractionCount(startOfDayMillis: Long): Flow<Int>
}
