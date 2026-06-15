package com.skincare.tracker.ui.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.List
import androidx.compose.ui.graphics.vector.ImageVector

/** Entries shown in the bottom navigation bar. */
enum class BottomNavItem(val route: String, val label: String, val icon: ImageVector) {
    TIMELINE(Destinations.TIMELINE, "Timeline", Icons.Filled.List),
    PRODUCTS(Destinations.PRODUCTS, "Products", Icons.Filled.Face)
}
