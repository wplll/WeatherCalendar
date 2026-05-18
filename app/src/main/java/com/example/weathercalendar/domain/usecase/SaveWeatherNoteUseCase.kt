package com.example.weathercalendar.domain.usecase

import com.example.weathercalendar.domain.repository.Result
import com.example.weathercalendar.domain.repository.WeatherRepository

class SaveWeatherNoteUseCase(private val repository: WeatherRepository) {

    suspend operator fun invoke(date: String, note: String): Result<Unit> {
        return repository.saveNote(date, note)
    }
}
