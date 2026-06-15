package com.skincare.tracker.data.repository

import com.skincare.tracker.data.local.ProgressPhoto
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/** Time ranges offered by the Progress screen's segmented filter, relative to "today". */
enum class ProgressTimeRange(val months: Long? = null, val days: Long? = null) {
    ONE_MONTH(days = 30),
    THREE_MONTHS(months = 3),
    SIX_MONTHS(months = 6),
    ONE_YEAR(months = 12)
}

/** A month's worth of [ProgressPhoto]s, with a display label like "May 2024". */
data class ProgressPhotoGroup(
    val yearMonth: YearMonth,
    val label: String,
    val photos: List<ProgressPhoto>
)

/** Keeps only photos dated on/after the start of [range], measured back from [today]. */
fun filterPhotosByRange(photos: List<ProgressPhoto>, range: ProgressTimeRange, today: LocalDate): List<ProgressPhoto> {
    val earliestDate = when {
        range.days != null -> today.minusDays(range.days)
        range.months != null -> today.minusMonths(range.months)
        else -> today
    }
    return photos.filter { !it.date.isBefore(earliestDate) }
}

/** Groups [photos] by month, newest month first, with photos within each group newest first. */
fun groupPhotosByMonth(photos: List<ProgressPhoto>): List<ProgressPhotoGroup> =
    photos
        .sortedByDescending { it.date }
        .groupBy { YearMonth.from(it.date) }
        .toSortedMap(compareByDescending { it })
        .map { (yearMonth, photosInMonth) ->
            ProgressPhotoGroup(
                yearMonth = yearMonth,
                label = monthLabel(yearMonth),
                photos = photosInMonth
            )
        }

private fun monthLabel(yearMonth: YearMonth): String {
    val monthName = yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
    return "$monthName ${yearMonth.year}"
}
