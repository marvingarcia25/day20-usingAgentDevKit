package com.skincare.tracker.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/** A single day's skin check-in. [date] is unique so each day has at most one log. */
@Entity(tableName = "daily_logs", indices = [Index(value = ["date"], unique = true)])
data class DailyLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: LocalDate,
    val irritation: Int,
    val breakout: Int,
    val notes: String? = null,
    val activeIngredients: List<String> = emptyList()
)
