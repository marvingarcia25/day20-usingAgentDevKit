package com.skincare.tracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface ProgressPhotoDao {

    @Insert
    suspend fun insert(photo: ProgressPhoto): Long

    @Query("SELECT * FROM progress_photos ORDER BY date DESC")
    fun getAll(): Flow<List<ProgressPhoto>>

    @Query("SELECT * FROM progress_photos WHERE date >= :sinceDate ORDER BY date DESC")
    fun getSince(sinceDate: LocalDate): Flow<List<ProgressPhoto>>
}
