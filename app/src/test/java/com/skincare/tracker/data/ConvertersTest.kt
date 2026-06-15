package com.skincare.tracker.data

import com.skincare.tracker.data.local.Converters
import com.skincare.tracker.data.local.ProductType
import com.skincare.tracker.data.local.TimeOfDay
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun `ingredient list round trip preserves order`() {
        val ingredients = listOf("Niacinamide", "Retinol", "Vitamin C")

        val stored = converters.fromIngredientList(ingredients)
        val restored = converters.toIngredientList(stored)

        assertEquals(ingredients, restored)
    }

    @Test
    fun `empty ingredient list round trips to empty list`() {
        val stored = converters.fromIngredientList(emptyList())
        val restored = converters.toIngredientList(stored)

        assertEquals(emptyList<String>(), restored)
    }

    @Test
    fun `local date round trips through ISO string`() {
        val date = LocalDate.of(2026, 6, 15)

        val stored = converters.fromLocalDate(date)
        val restored = converters.toLocalDate(stored)

        assertEquals(date, restored)
    }

    @Test
    fun `product type round trips through its enum name`() {
        ProductType.entries.forEach { type ->
            assertEquals(type, converters.toProductType(converters.fromProductType(type)))
        }
    }

    @Test
    fun `time of day round trips through its enum name`() {
        TimeOfDay.entries.forEach { timeOfDay ->
            assertEquals(timeOfDay, converters.toTimeOfDay(converters.fromTimeOfDay(timeOfDay)))
        }
    }
}
