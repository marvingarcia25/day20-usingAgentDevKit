package com.skincare.tracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * A photo logged on the Progress screen. [path] is the relative path under `filesDir` for a
 * user-selected photo, or `null` for a seeded placeholder (rendered with a bundled drawable).
 */
@Entity(tableName = "progress_photos")
data class ProgressPhoto(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: LocalDate,
    val path: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
