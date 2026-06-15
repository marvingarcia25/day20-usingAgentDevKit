package com.skincare.tracker.data.repository

/** Smallest valid value for irritation/breakout severity sliders. */
const val SEVERITY_MIN = 0

/** Largest valid value for irritation/breakout severity sliders. */
const val SEVERITY_MAX = 5

/** A product name must be non-blank to be saved. */
fun isValidProductName(name: String): Boolean = name.isNotBlank()

/** Clamps a severity value (irritation/breakout) into the valid [SEVERITY_MIN]..[SEVERITY_MAX] range. */
fun clampSeverity(value: Int): Int = value.coerceIn(SEVERITY_MIN, SEVERITY_MAX)
