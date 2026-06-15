package com.skincare.tracker.data

import com.skincare.tracker.data.repository.SEVERITY_MAX
import com.skincare.tracker.data.repository.SEVERITY_MIN
import com.skincare.tracker.data.repository.clampSeverity
import com.skincare.tracker.data.repository.isValidProductName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationTest {

    @Test
    fun `blank product name is rejected`() {
        assertFalse(isValidProductName(""))
        assertFalse(isValidProductName("   "))
    }

    @Test
    fun `non-blank product name is accepted`() {
        assertTrue(isValidProductName("CeraVe Cleanser"))
    }

    @Test
    fun `severity below minimum is clamped up`() {
        assertEquals(SEVERITY_MIN, clampSeverity(-3))
    }

    @Test
    fun `severity above maximum is clamped down`() {
        assertEquals(SEVERITY_MAX, clampSeverity(99))
    }

    @Test
    fun `severity within range is unchanged`() {
        assertEquals(3, clampSeverity(3))
    }
}
