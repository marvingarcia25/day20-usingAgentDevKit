package com.skincare.tracker.ui.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.ui.graphics.vector.ImageVector

/** Entries shown in the bottom navigation bar. */
enum class BottomNavItem(val route: String, val label: String, val icon: ImageVector) {
    ROUTINE(Destinations.ROUTINE, "Routine", Icons.Filled.CheckCircle),
    SKIN_LOG(Destinations.SKIN_LOG, "Skin Log", Icons.Filled.DateRange),
    PROGRESS(Destinations.PROGRESS, "Progress", Icons.Filled.Face),
    MORE(Destinations.MORE, "More", Icons.Filled.Info)
}
