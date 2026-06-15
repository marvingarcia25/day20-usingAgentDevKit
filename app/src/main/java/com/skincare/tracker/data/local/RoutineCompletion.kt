package com.skincare.tracker.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import java.time.LocalDate

/**
 * Marks [productId] as completed for [date] in the daily routine. Presence of a row means
 * "checked"; there is no separate boolean. Deleting the [Product] cascades to its completions.
 */
@Entity(
    tableName = "routine_completions",
    primaryKeys = ["productId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = Product::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RoutineCompletion(
    val productId: Long,
    val date: LocalDate
)
