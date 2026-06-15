package com.skincare.tracker.data

import com.skincare.tracker.data.local.ProgressPhoto
import com.skincare.tracker.data.repository.ProgressTimeRange
import com.skincare.tracker.data.repository.filterPhotosByRange
import com.skincare.tracker.data.repository.groupPhotosByMonth
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class ProgressPhotoGroupingTest {

    private val today = LocalDate.of(2024, 5, 18)

    @Test
    fun `groups photos by month in date-desc order`() {
        val photos = listOf(
            ProgressPhoto(id = 1, date = LocalDate.of(2024, 5, 4)),
            ProgressPhoto(id = 2, date = LocalDate.of(2024, 5, 11)),
            ProgressPhoto(id = 3, date = LocalDate.of(2024, 4, 20))
        )

        val groups = groupPhotosByMonth(photos)

        assertEquals(2, groups.size)
        assertEquals(YearMonth.of(2024, 5), groups[0].yearMonth)
        assertEquals("May 2024", groups[0].label)
        assertEquals(listOf(photos[1], photos[0]), groups[0].photos)

        assertEquals(YearMonth.of(2024, 4), groups[1].yearMonth)
        assertEquals("April 2024", groups[1].label)
        assertEquals(listOf(photos[2]), groups[1].photos)
    }

    @Test
    fun `one month range keeps only photos within the last 30 days`() {
        val photos = listOf(
            ProgressPhoto(id = 1, date = today),
            ProgressPhoto(id = 2, date = today.minusDays(29)),
            ProgressPhoto(id = 3, date = today.minusDays(31))
        )

        val filtered = filterPhotosByRange(photos, ProgressTimeRange.ONE_MONTH, today)

        assertEquals(listOf(photos[0], photos[1]), filtered)
    }

    @Test
    fun `three month range keeps photos within the last 3 months`() {
        val photos = listOf(
            ProgressPhoto(id = 1, date = today.minusMonths(2)),
            ProgressPhoto(id = 2, date = today.minusMonths(3)),
            ProgressPhoto(id = 3, date = today.minusMonths(4))
        )

        val filtered = filterPhotosByRange(photos, ProgressTimeRange.THREE_MONTHS, today)

        assertEquals(listOf(photos[0], photos[1]), filtered)
    }

    @Test
    fun `one year range keeps photos within the last 12 months`() {
        val photos = listOf(
            ProgressPhoto(id = 1, date = today.minusMonths(11)),
            ProgressPhoto(id = 2, date = today.minusMonths(12)),
            ProgressPhoto(id = 3, date = today.minusMonths(13))
        )

        val filtered = filterPhotosByRange(photos, ProgressTimeRange.ONE_YEAR, today)

        assertEquals(listOf(photos[0], photos[1]), filtered)
    }
}
