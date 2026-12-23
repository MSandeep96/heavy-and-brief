package com.heavyandbrief.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.heavyandbrief.app.ui.dashboard.DashboardScreen
import com.heavyandbrief.app.ui.dashboard.DashboardViewModel
import com.heavyandbrief.app.ui.history.HistoryScreen
import com.heavyandbrief.app.ui.workout.WorkoutScreen
import com.heavyandbrief.app.ui.workout.WorkoutViewModel

object Routes {
    const val DASHBOARD = "dashboard"
    const val WORKOUT = "workout"
    const val HISTORY = "history"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD
    ) {
        composable(Routes.DASHBOARD) {
            val viewModel: DashboardViewModel = hiltViewModel()
            DashboardScreen(
                viewModel = viewModel,
                onStartWorkout = { navController.navigate(Routes.WORKOUT) },
                onOpenHistory = { navController.navigate(Routes.HISTORY) }
            )
        }

        composable(Routes.WORKOUT) {
            val viewModel: WorkoutViewModel = hiltViewModel()
            WorkoutScreen(
                viewModel = viewModel,
                onExit = {
                    navController.popBackStack(Routes.DASHBOARD, inclusive = false)
                }
            )
        }

        composable(Routes.HISTORY) {
            val viewModel: DashboardViewModel = hiltViewModel()
            HistoryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
