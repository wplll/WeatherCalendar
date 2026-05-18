package com.example.weathercalendar.domain.usecase

import com.example.weathercalendar.data.local.SettingsDataStore
import com.example.weathercalendar.domain.model.WeatherRecord
import com.example.weathercalendar.domain.repository.Result
import com.example.weathercalendar.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.first

class GetWeatherByDateUseCase(
    private val repository: WeatherRepository,
    private val settingsDataStore: SettingsDataStore
) {

    suspend operator fun invoke(date: String): Result<WeatherRecord> {
        val settings = settingsDataStore.settingsFlow.first()
        return repository.getWeatherByDate(
            date = date,
            latitude = settings.latitude,
            longitude = settings.longitude,
            cityName = settings.cityName
        )
    }
}
