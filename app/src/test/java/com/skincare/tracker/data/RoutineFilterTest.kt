package com.skincare.tracker.data

import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.local.ProductType
import com.skincare.tracker.data.local.TimeOfDay
import com.skincare.tracker.data.repository.productsForTimeOfDay
import org.junit.Assert.assertEquals
import org.junit.Test

class RoutineFilterTest {

    private val morningOnly = Product(id = 1, name = "Niacinamide Serum", type = ProductType.SERUM, timeOfDay = TimeOfDay.MORNING)
    private val eveningOnly = Product(id = 2, name = "Retinol Treatment", type = ProductType.TREATMENT, timeOfDay = TimeOfDay.EVENING)
    private val both = Product(id = 3, name = "Hydrating Cleanser", type = ProductType.CLEANSER, timeOfDay = TimeOfDay.BOTH)

    private val products = listOf(morningOnly, eveningOnly, both)

    @Test
    fun `morning tab includes morning-only and both products`() {
        val result = productsForTimeOfDay(products, TimeOfDay.MORNING)

        assertEquals(listOf(morningOnly, both), result)
    }

    @Test
    fun `evening tab includes evening-only and both products`() {
        val result = productsForTimeOfDay(products, TimeOfDay.EVENING)

        assertEquals(listOf(eveningOnly, both), result)
    }
}
