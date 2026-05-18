package com.example.weathercalendar.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.weathercalendar.AppContainer
import com.example.weathercalendar.ui.calendar.CalendarScreen
import com.example.weathercalendar.ui.calendar.CalendarViewModel
import com.example.weathercalendar.ui.detail.DetailScreen
import com.example.weathercalendar.ui.detail.DetailViewModel
import com.example.weathercalendar.ui.settings.SettingsScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    appContainer: AppContainer
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Calendar.route
    ) {
        composable(Screen.Calendar.route) {
            val calendarViewModel: CalendarViewModel = viewModel(
                factory = CalendarViewModel.Factory(appContainer.getMonthlyWeatherUseCase)
            )
            CalendarScreen(
                onDateClick = { date ->
                    navController.navigate(Screen.Detail.createRoute(date))
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                },
                viewModel = calendarViewModel
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("date") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val detailViewModel: DetailViewModel = viewModel(
                factory = DetailViewModel.Factory(
                    appContainer.getWeatherByDateUseCase,
                    appContainer.refreshWeatherUseCase,
                    appContainer.saveWeatherNoteUseCase
                )
            )
            val date = backStackEntry.arguments?.getString("date") ?: ""
            DetailScreen(
                date = date,
                onBackClick = { navController.popBackStack() },
                viewModel = detailViewModel
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                settingsDataStore = appContainer.settingsDataStore
            )
        }
    }
}
