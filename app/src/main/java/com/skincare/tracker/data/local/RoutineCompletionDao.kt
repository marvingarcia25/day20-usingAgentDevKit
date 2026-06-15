package com.skincare.tracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface RoutineCompletionDao {

    /** Marks [productId] as done for [date]. Re-marking an already-done product is a no-op. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun setDone(completion: RoutineCompletion)

    @Query("DELETE FROM routine_completions WHERE productId = :productId AND date = :date")
    suspend fun setUndone(productId: Long, date: LocalDate)

    @Query("SELECT productId FROM routine_completions WHERE date = :date")
    fun completedProductIdsForDate(date: LocalDate): Flow<List<Long>>
}
