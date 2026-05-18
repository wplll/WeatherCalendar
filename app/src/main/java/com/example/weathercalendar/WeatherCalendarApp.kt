package com.example.weathercalendar

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.example.weathercalendar.worker.WorkManagerScheduler

class WeatherCalendarApp : Application() {
    lateinit var appContainer: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)

        // 启动时检查并注册 WorkManager
        applicationScope.launch {
            val settings = appContainer.settingsDataStore.settingsFlow.first()
            if (settings.autoRecord) {
                WorkManagerScheduler.scheduleDailyWeatherSync(this@WeatherCalendarApp)
            }
        }
    }
}
