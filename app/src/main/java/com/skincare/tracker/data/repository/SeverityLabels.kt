package com.skincare.tracker.data.repository

private val IRRITATION_LABELS = listOf("None", "Very Mild", "Mild", "Moderate", "Strong", "Severe")
private val BREAKOUT_LABELS = listOf("None", "Minimal", "Few", "Some", "Many", "Severe")

/** Renders an irritation [value] (0..5) as e.g. "Mild (2/5)". */
fun irritationLabel(value: Int): String = severityLabel(IRRITATION_LABELS, value)

/** Renders a breakout [value] (0..5) as e.g. "Few (2/5)". */
fun breakoutLabel(value: Int): String = severityLabel(BREAKOUT_LABELS, value)

private fun severityLabel(labels: List<String>, value: Int): String {
    val clamped = clampSeverity(value)
    return "${labels[clamped]} ($clamped/$SEVERITY_MAX)"
}
