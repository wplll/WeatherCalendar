package com.example.weathercalendar.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.weathercalendar.WeatherCalendarApp
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class DailyWeatherSyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): androidx.work.Result {
        val app = applicationContext as WeatherCalendarApp
        val container = app.appContainer

        return try {
            val settings = container.settingsDataStore.settingsFlow.first()

            if (!settings.autoRecord) {
                Log.d(TAG, "Auto record is disabled, skipping sync")
                return androidx.work.Result.success()
            }

            val today = LocalDate.now().toString()
            val result = container.weatherRepository.refreshWeatherByDate(
                date = today,
                latitude = settings.latitude,
                longitude = settings.longitude,
                cityName = settings.cityName
            )

            when (result) {
                is com.example.weathercalendar.domain.repository.Result.Success -> {
                    Log.d(TAG, "Weather sync successful for $today")
                    androidx.work.Result.success()
                }
                is com.example.weathercalendar.domain.repository.Result.Error -> {
                    Log.e(TAG, "Weather sync failed: ${result.message}")
                    androidx.work.Result.retry()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Weather sync exception", e)
            if (runAttemptCount < MAX_RETRY_COUNT) {
                androidx.work.Result.retry()
            } else {
                androidx.work.Result.failure()
            }
        }
    }

    companion object {
        private const val TAG = "DailyWeatherSync"
        const val WORK_NAME = "daily_weather_sync"
        private const val MAX_RETRY_COUNT = 3
    }
}
