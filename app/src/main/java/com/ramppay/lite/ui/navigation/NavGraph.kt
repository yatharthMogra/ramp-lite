package com.ramppay.lite.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ramppay.lite.di.AppContainer
import com.ramppay.lite.ui.auth.AuthScreen
import com.ramppay.lite.ui.auth.AuthViewModel
import com.ramppay.lite.ui.budget.detail.BudgetDetailScreen
import com.ramppay.lite.ui.budget.detail.BudgetDetailViewModel
import com.ramppay.lite.ui.budget.list.BudgetListScreen
import com.ramppay.lite.ui.budget.list.BudgetListViewModel
import com.ramppay.lite.ui.settings.SettingsScreen
import kotlinx.coroutines.launch

private object Routes {
    const val BudgetList = "budget_list"
    const val BudgetDetail = "budget_detail/{budgetId}"
    const val Settings = "settings"
}

@Composable
fun RampPayNavHost(container: AppContainer) {
    val session by container.authRepository.observeSession().collectAsStateWithLifecycle(initialValue = null)
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val uiScope = rememberCoroutineScope()

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        if (session == null) {
            val vm: AuthViewModel = viewModel(factory = AuthViewModel.factory(container.authRepository))
            AuthScreen(
                viewModel = vm,
                onLoginSuccess = {},
                showMessage = { message ->
                    uiScope.launch {
                        snackbarHostState.showSnackbar(message)
                    }
                }
            )
        } else {
            NavHost(
                navController = navController,
                startDestination = Routes.BudgetList,
                modifier = Modifier.padding(padding)
            ) {
                composable(Routes.BudgetList) {
                    val vm: BudgetListViewModel = viewModel(
                        factory = BudgetListViewModel.factory(container.budgetRepository)
                    )
                    BudgetListScreen(
                        viewModel = vm,
                        onBudgetClick = { budgetId ->
                            navController.navigate("budget_detail/$budgetId")
                        },
                        onSettingsClick = { navController.navigate(Routes.Settings) },
                        showMessage = { message ->
                            uiScope.launch {
                                snackbarHostState.showSnackbar(message)
                            }
                        }
                    )
                }

                composable(
                    route = Routes.BudgetDetail,
                    arguments = listOf(navArgument("budgetId") { type = NavType.StringType })
                ) { entry ->
                    val budgetId = entry.arguments?.getString("budgetId").orEmpty()
                    val vm: BudgetDetailViewModel = viewModel(
                        key = "budget_detail_$budgetId",
                        factory = BudgetDetailViewModel.factory(
                            budgetId = budgetId,
                            budgetRepository = container.budgetRepository
                        )
                    )
                    BudgetDetailScreen(
                        viewModel = vm,
                        onBack = { navController.popBackStack() },
                        showMessage = { message ->
                            uiScope.launch {
                                snackbarHostState.showSnackbar(message)
                            }
                        }
                    )
                }

                composable(Routes.Settings) {
                    SettingsScreen(
                        onBack = { navController.popBackStack() },
                        onSyncNow = {
                            uiScope.launch {
                                container.budgetRepository.enqueueSync()
                            }
                            container.syncScheduler.scheduleSync()
                        },
                        onLogout = {
                            uiScope.launch {
                                container.authRepository.logout()
                            }
                        }
                    )
                }
            }
        }
    }
}
