package com.example.weatherforecast.ui.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weatherforecast.ui.screen.DayDetailScreen
import com.example.weatherforecast.ui.screen.WeatherScreen
import com.example.weatherforecast.ui.viewmodel.WeatherViewModel

sealed class Screen(val route: String) {
    data object Main : Screen("main")
    data object DayDetail : Screen("day_detail/{cityName}/{date}") {
        fun createRoute(cityName: String, date: String): String =
            "day_detail/$cityName/$date"
    }
}

@Composable
fun WeatherNavGraph(
    viewModel: WeatherViewModel = viewModel(
        factory = WeatherViewModel.Factory(
            LocalContext.current.applicationContext as Application
        )
    )
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Main.route) {

        composable(Screen.Main.route) {
            WeatherScreen(
                viewModel = viewModel,
                onDayClick = { cityName, date, _, _, _, _ ->
                    navController.navigate(
                        Screen.DayDetail.createRoute(cityName, date)
                    )
                }
            )
        }

        composable(
            route = Screen.DayDetail.route,
            arguments = listOf(
                navArgument("cityName") { type = NavType.StringType },
                navArgument("date") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val cityName = backStackEntry.arguments?.getString("cityName") ?: ""
            val date = backStackEntry.arguments?.getString("date") ?: ""

            val cityWeather by viewModel.currentCityWeather.collectAsState()
            val day = cityWeather?.days?.find { it.date == date }

            if (day != null) {
                DayDetailScreen(
                    dayForecast = day,
                    cityName = cityName,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}