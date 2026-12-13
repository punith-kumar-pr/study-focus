package com.example.studyfocus.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusScheduleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(schedule: FocusScheduleEntity): Long

    @Update
    fun update(schedule: FocusScheduleEntity)

    @Query("DELETE FROM focus_schedules WHERE id = :id")
    fun delete(id: Long)

    @Query("SELECT * FROM focus_schedules ORDER BY startHour ASC, startMinute ASC")
    fun getAllSchedules(): Flow<List<FocusScheduleEntity>>
}
