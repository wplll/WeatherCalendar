package com.example.weathercalendar.domain.usecase

import com.example.weathercalendar.domain.model.WeatherRecord
import com.example.weathercalendar.domain.repository.Result
import com.example.weathercalendar.domain.repository.WeatherRepository

class GetMonthlyWeatherUseCase(private val repository: WeatherRepository) {

    suspend operator fun invoke(year: Int, month: Int): Result<List<WeatherRecord>> {
        return repository.getMonthlyWeather(year, month)
    }
}
