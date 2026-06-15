package com.skincare.tracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface DailyLogDao {

    /** Inserts a new log, or replaces the existing one for the same [DailyLog.date]. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(dailyLog: DailyLog)

    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: LocalDate): DailyLog?

    @Query("SELECT * FROM daily_logs ORDER BY date DESC")
    fun getAll(): Flow<List<DailyLog>>
}
