package com.om.project.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.om.project.ui.screens.addedit.AddEditAlarmScreen
import com.om.project.ui.screens.home.HomeScreen

/**
 * Defines all navigation routes in the app.
 */
sealed class Screen(val route: String) {
    object Home     : Screen("home")
    object AddAlarm : Screen("add_alarm")
    object EditAlarm : Screen("edit_alarm/{alarmId}") {
        fun createRoute(alarmId: Int) = "edit_alarm/$alarmId"
    }
}

/**
 * Root navigation graph for the app.
 * AlarmRingingActivity is launched imperatively (not via compose navigation).
 */
@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController  = navController,
        startDestination = Screen.Home.route
    ) {
        // ── Home Screen ─────────────────────────────────────────
        composable(Screen.Home.route) {
            HomeScreen(
                onAddAlarm   = { navController.navigate(Screen.AddAlarm.route) },
                onEditAlarm  = { alarmId ->
                    navController.navigate(Screen.EditAlarm.createRoute(alarmId))
                }
            )
        }

        // ── Add Alarm Screen ─────────────────────────────────────
        composable(Screen.AddAlarm.route) {
            AddEditAlarmScreen(
                alarmId  = null,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ── Edit Alarm Screen ────────────────────────────────────
        composable(
            route     = Screen.EditAlarm.route,
            arguments = listOf(navArgument("alarmId") { type = NavType.IntType })
        ) { backStackEntry ->
            val alarmId = backStackEntry.arguments?.getInt("alarmId")
            AddEditAlarmScreen(
                alarmId        = alarmId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
