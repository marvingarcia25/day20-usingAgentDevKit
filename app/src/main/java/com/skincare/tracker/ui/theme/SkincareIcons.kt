package com.skincare.tracker.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Sun icon for the morning routine context: a filled circle with eight short rays.
 * Hand-drawn because `material-icons-extended` (which provides `WbSunny`) isn't a
 * dependency of this app.
 */
val SunIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Sun",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Center disc
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 7f)
            arcToRelative(5f, 5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = 10f)
            arcToRelative(5f, 5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = -10f)
            close()
        }
        // Eight rays as short rectangles around the disc
        val rays = listOf(
            11f to 1f, 11f to 20f, // top, bottom
            1f to 11f, 20f to 11f, // left, right
            3.5f to 3.5f, 18.5f to 3.5f, // top-left, top-right
            3.5f to 18.5f, 18.5f to 18.5f // bottom-left, bottom-right
        )
        val rayWidth = 2f
        val rayHeight = 2.5f
        rays.forEach { (x, y) ->
            path(fill = SolidColor(Color.Black)) {
                moveTo(x, y)
                lineTo(x + rayWidth, y)
                lineTo(x + rayWidth, y + rayHeight)
                lineTo(x, y + rayHeight)
                close()
            }
        }
    }.build()
}

/**
 * Crescent moon icon for the evening routine context. Hand-drawn because
 * `material-icons-extended` (which provides `Brightness2`) isn't a dependency of this app.
 */
val MoonIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Moon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            // Outer circle with an offset inner cutout, drawn as a single crescent outline
            moveTo(20f, 12f)
            arcToRelative(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -8f, dy1 = -8f)
            arcToRelative(6.5f, 6.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, dx1 = 0f, dy1 = 13f)
            arcToRelative(6.5f, 6.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, dx1 = 8f, dy1 = -5f)
            close()
        }
    }.build()
}
