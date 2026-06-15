package com.skincare.tracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SkincareColorScheme = lightColorScheme(
    primary = DustyRose,
    onPrimary = CardSurface,
    primaryContainer = RoseContainer,
    onPrimaryContainer = RoseContainerText,
    secondaryContainer = SageContainer,
    onSecondaryContainer = SageContainerText,
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = CreamBackground,
    onSurfaceVariant = TextSecondary
)

/** App-wide Material 3 theme: rose/sage/cream skincare palette, serif headers, rounded shapes. */
@Composable
fun SkincareTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SkincareColorScheme,
        typography = SkincareTypography,
        shapes = SkincareShapes,
        content = content
    )
}
