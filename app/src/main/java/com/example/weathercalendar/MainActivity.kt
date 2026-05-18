package com.example.weathercalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.weathercalendar.ui.navigation.NavGraph
import com.example.weathercalendar.ui.theme.WeatherCalendarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as WeatherCalendarApp
        val appContainer = app.appContainer

        setContent {
            WeatherCalendarTheme {
                val navController = rememberNavController()
                NavGraph(
                    navController = navController,
                    appContainer = appContainer
                )
            }
        }
    }
}
