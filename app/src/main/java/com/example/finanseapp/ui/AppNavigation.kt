package com.example.finanseapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.finanseapp.ui.screens.BudgetsScreen
import com.example.finanseapp.ui.screens.CategoriesScreen
import com.example.finanseapp.ui.screens.DashboardScreen
import com.example.finanseapp.ui.screens.LoginScreen
import com.example.finanseapp.ui.screens.ReportsScreen
import com.example.finanseapp.ui.screens.SettingsScreen
import com.example.finanseapp.ui.screens.TransactionFormScreen
import com.example.finanseapp.ui.screens.TransactionsScreen
import com.example.finanseapp.viewmodel.AuthViewModel
import com.example.finanseapp.viewmodel.BudgetsViewModel
import com.example.finanseapp.viewmodel.CategoriesViewModel
import com.example.finanseapp.viewmodel.DashboardViewModel
import com.example.finanseapp.viewmodel.ReportsViewModel
import com.example.finanseapp.viewmodel.SettingsViewModel
import com.example.finanseapp.viewmodel.TransactionsViewModel

object Routes {
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val TRANSACTIONS = "transactions"
    const val TRANSACTION_FORM = "transaction_form?id={id}"
    const val BUDGETS = "budgets"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"
    const val CATEGORIES = "categories"

    fun transactionForm(id: Long? = null): String {
        return if (id == null) "transaction_form" else "transaction_form?id=$id"
    }
}

data class BottomItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomItems = listOf(
    BottomItem(Routes.DASHBOARD, "Pulpit", Icons.Default.Home),
    BottomItem(Routes.TRANSACTIONS, "Transakcje", Icons.AutoMirrored.Filled.List),
    BottomItem(Routes.BUDGETS, "Budżety", Icons.Default.AccountBalanceWallet),
    BottomItem(Routes.REPORTS, "Raporty", Icons.Default.PieChart),
    BottomItem(Routes.SETTINGS, "Ustawienia", Icons.Default.Settings)
)

@Composable
fun AppNavigation(settingsViewModel: SettingsViewModel) {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel()
    val transactionsViewModel: TransactionsViewModel = viewModel()
    val dashboardViewModel: DashboardViewModel = viewModel()
    val budgetsViewModel: BudgetsViewModel = viewModel()
    val reportsViewModel: ReportsViewModel = viewModel()
    val categoriesViewModel: CategoriesViewModel = viewModel()

    val authState by authViewModel.state.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomItems.any { it.route == currentRoute }

    val startDestination = remember {
        if (authState.isLoggedIn) Routes.DASHBOARD else Routes.LOGIN
    }

    LaunchedEffect(authState.isLoggedIn, currentRoute) {
        if (currentRoute == null) return@LaunchedEffect
        if (authState.isLoggedIn && currentRoute == Routes.LOGIN) {
            navController.navigate(Routes.DASHBOARD) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        } else if (!authState.isLoggedIn && currentRoute != Routes.LOGIN) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            val contentModifier = if (showBottomBar) {
                Modifier.weight(1f).consumeWindowInsets(WindowInsets.navigationBars)
            } else {
                Modifier.weight(1f)
            }

            Box(modifier = contentModifier) {
                NavHost(navController = navController, startDestination = startDestination) {

                    composable(Routes.LOGIN) {
                        LoginScreen(viewModel = authViewModel)
                    }

                    composable(Routes.DASHBOARD) {
                        DashboardScreen(
                            viewModel = dashboardViewModel,
                            onAddTransaction = { navController.navigate(Routes.transactionForm()) },
                            onEditTransaction = { id -> navController.navigate(Routes.transactionForm(id)) }
                        )
                    }

                    composable(Routes.TRANSACTIONS) {
                        TransactionsScreen(
                            viewModel = transactionsViewModel,
                            onAdd = { navController.navigate(Routes.transactionForm()) },
                            onEdit = { id -> navController.navigate(Routes.transactionForm(id)) }
                        )
                    }

                    composable(
                        route = Routes.TRANSACTION_FORM,
                        arguments = listOf(
                            navArgument("id") {
                                type = NavType.LongType
                                defaultValue = -1L
                            }
                        )
                    ) { entry ->
                        val id = entry.arguments?.getLong("id") ?: -1L
                        TransactionFormScreen(
                            viewModel = transactionsViewModel,
                            transactionId = id,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.BUDGETS) {
                        BudgetsScreen(viewModel = budgetsViewModel)
                    }

                    composable(Routes.REPORTS) {
                        ReportsScreen(viewModel = reportsViewModel)
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            settingsViewModel = settingsViewModel,
                            authViewModel = authViewModel,
                            onManageCategories = { navController.navigate(Routes.CATEGORIES) }
                        )
                    }

                    composable(Routes.CATEGORIES) {
                        CategoriesScreen(
                            viewModel = categoriesViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }

            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(Routes.DASHBOARD) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label, maxLines = 1) }
                        )
                    }
                }
            }
        }
    }
}
