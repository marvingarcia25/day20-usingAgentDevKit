package com.skincare.tracker.ui.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.skincare.tracker.ui.ViewModelFactory
import com.skincare.tracker.ui.checkin.CheckinScreen
import com.skincare.tracker.ui.checkin.CheckinViewModel
import com.skincare.tracker.ui.products.AddEditProductScreen
import com.skincare.tracker.ui.products.ProductsScreen
import com.skincare.tracker.ui.products.ProductsViewModel
import com.skincare.tracker.ui.timeline.TimelineScreen
import com.skincare.tracker.ui.timeline.TimelineViewModel

/** Root scaffold: bottom navigation bar + nav graph for all screens. */
@Composable
fun SkincareNavHost(viewModelFactory: ViewModelFactory) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { SkincareBottomBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destinations.TIMELINE,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Destinations.TIMELINE) {
                val viewModel: TimelineViewModel = viewModel(factory = viewModelFactory)
                TimelineScreen(
                    viewModel = viewModel,
                    onAddCheckin = { navController.navigate(Destinations.CHECKIN) }
                )
            }
            composable(Destinations.PRODUCTS) {
                val viewModel: ProductsViewModel = viewModel(factory = viewModelFactory)
                ProductsScreen(
                    viewModel = viewModel,
                    onAddProduct = {
                        navController.navigate("${Destinations.ADD_EDIT_PRODUCT}?${Destinations.ARG_ID}=${Destinations.NEW_ID}")
                    },
                    onEditProduct = { productId ->
                        navController.navigate("${Destinations.ADD_EDIT_PRODUCT}?${Destinations.ARG_ID}=$productId")
                    }
                )
            }
            composable(Destinations.CHECKIN) {
                val viewModel: CheckinViewModel = viewModel(factory = viewModelFactory)
                CheckinScreen(
                    viewModel = viewModel,
                    onDone = { navController.popBackStack() }
                )
            }
            composable(
                route = Destinations.ADD_EDIT_PRODUCT_ROUTE,
                arguments = listOf(
                    navArgument(Destinations.ARG_ID) {
                        type = NavType.LongType
                        defaultValue = Destinations.NEW_ID
                    }
                )
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getLong(Destinations.ARG_ID) ?: Destinations.NEW_ID
                val viewModel: ProductsViewModel = viewModel(factory = viewModelFactory)
                AddEditProductScreen(
                    productId = productId,
                    viewModel = viewModel,
                    onDone = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun SkincareBottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        BottomNavItem.entries.forEach { item ->
            val isSelected = currentDestination?.hierarchy?.any { it.route == item.route } == true
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}
