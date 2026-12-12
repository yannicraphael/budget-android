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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation.navArgument
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ch.privat.budget.ui.screens.EditBookingScreen
import ch.privat.budget.ui.screens.BookingsScreen
import ch.privat.budget.ui.screens.OverviewScreen
import ch.privat.budget.ui.screens.SavingsScreen
import ch.privat.budget.ui.screens.CategoriesScreen
import ch.privat.budget.ui.screens.SettingsScreen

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
    val lastBackup by vm.lastBackup.collectAsStateWithLifecycle()
    val monthPrices by vm.monthPrices.collectAsStateWithLifecycle()
    val onMainTab = Tab.entries.any { tab -> current?.hierarchy?.any { it.route == tab.route } == true }
    fun openNew(btc: Boolean = false) = navController.navigate(if (btc) "edit?newBtc=true" else "edit")
    fun openEntry(e: Entry) = navController.navigate(if (e.type == EntryType.BTC) "edit?btc=${e.id}" else "edit?id=${e.id}")

    // Bitcoin-Kurs nur holen, wenn die App sichtbar wird (nie im Hintergrund)
    LifecycleEventEffect(Lifecycle.Event.ON_START) { vm.refreshPrice() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (onMainTab) FloatingActionButton(
                onClick = { openNew() },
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
                    onOpen = { openEntry(it) },
                    onAddBtc = { openNew(btc = true) },
                    onRefreshPrice = { vm.refreshPrice(force = true) },
                    onSaveBtcOpening = vm::saveBtcOpening,
                    onOpenSettings = { navController.navigate("settings") },
                    lastBackup = lastBackup,
                    onShowAll = {
                        navController.navigate(Tab.Bookings.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
            composable(Tab.Bookings.route) { BookingsScreen(state) { openEntry(it) } }
            composable(Tab.Savings.route) { SavingsScreen(state, monthPrices) { navController.navigate("categories") } }
            composable("categories") { CategoriesScreen(state, vm) { navController.popBackStack() } }
            composable("settings") { SettingsScreen(vm) { navController.popBackStack() } }
            composable(
                "edit?id={id}&btc={btc}&newBtc={newBtc}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("btc") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("newBtc") { type = NavType.BoolType; defaultValue = false },
                ),
            ) { entry ->
                val args = entry.arguments
                EditBookingScreen(
                    bookingId = args?.getLong("id")?.takeIf { it > 0 },
                    btcId = args?.getLong("btc")?.takeIf { it > 0 },
                    startWithBtc = args?.getBoolean("newBtc") ?: false,
                    state = state,
                    vm = vm,
                    onClose = { navController.popBackStack() },
                )
            }
        }
    }
}
