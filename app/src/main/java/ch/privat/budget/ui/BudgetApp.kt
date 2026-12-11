package ch.privat.budget.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ch.privat.budget.ui.screens.EditBookingScreen
import ch.privat.budget.ui.screens.BookingsScreen
import ch.privat.budget.ui.screens.OverviewScreen
import ch.privat.budget.ui.screens.SavingsScreen

private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    Overview("overview", "Übersicht", AppIcons.Overview),
    Bookings("bookings", "Buchungen", AppIcons.Bookings),
    Savings("savings", "Sparen", AppIcons.Savings),
}

@Composable
fun BudgetApp() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination
    val vm: BudgetViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val onMainTab = Tab.entries.any { tab -> current?.hierarchy?.any { it.route == tab.route } == true }
    fun openBooking(id: Long?) = navController.navigate(if (id == null) "edit" else "edit?id=$id")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (onMainTab) FloatingActionButton(
                onClick = { openBooking(null) },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            ) {
                Icon(AppIcons.Add, contentDescription = "Buchung erfassen")
            }
        },
        bottomBar = {
            if (onMainTab) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                Tab.entries.forEach { tab ->
                    val selected = current?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Tab.Overview.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(Tab.Overview.route) {
                OverviewScreen(
                    state = state,
                    onSetOpeningBalance = vm::setOpeningBalance,
                    onOpenBooking = { openBooking(it) },
                    onShowAll = {
                        navController.navigate(Tab.Bookings.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
            composable(Tab.Bookings.route) { BookingsScreen(state) { openBooking(it) } }
            composable(Tab.Savings.route) { SavingsScreen() }
            composable(
                "edit?id={id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L }),
            ) { entry ->
                val id = entry.arguments?.getLong("id")?.takeIf { it > 0 }
                EditBookingScreen(
                    bookingId = id,
                    categories = state.categories,
                    vm = vm,
                    onClose = { navController.popBackStack() },
                )
            }
        }
    }
}
