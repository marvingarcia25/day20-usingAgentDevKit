package com.skincare.tracker.data

import com.skincare.tracker.data.repository.breakoutLabel
import com.skincare.tracker.data.repository.irritationLabel
import org.junit.Assert.assertEquals
import org.junit.Test

class SeverityLabelsTest {

    @Test
    fun `irritation label maps each severity to its name and fraction`() {
        assertEquals("None (0/5)", irritationLabel(0))
        assertEquals("Very Mild (1/5)", irritationLabel(1))
        assertEquals("Mild (2/5)", irritationLabel(2))
        assertEquals("Moderate (3/5)", irritationLabel(3))
        assertEquals("Strong (4/5)", irritationLabel(4))
        assertEquals("Severe (5/5)", irritationLabel(5))
    }

    @Test
    fun `breakout label maps each severity to its name and fraction`() {
        assertEquals("None (0/5)", breakoutLabel(0))
        assertEquals("Minimal (1/5)", breakoutLabel(1))
        assertEquals("Few (2/5)", breakoutLabel(2))
        assertEquals("Some (3/5)", breakoutLabel(3))
        assertEquals("Many (4/5)", breakoutLabel(4))
        assertEquals("Severe (5/5)", breakoutLabel(5))
    }

    @Test
    fun `out-of-range values are clamped before labeling`() {
        assertEquals("None (0/5)", irritationLabel(-1))
        assertEquals("Severe (5/5)", irritationLabel(99))
    }
}
