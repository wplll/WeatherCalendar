package com.example.weathercalendar.domain.model

/**
 * 天气记录领域模型 - UI 层使用此模型
 */
data class WeatherRecord(
    val date: String,
    val cityName: String,
    val weatherText: String,
    val temperatureMax: Double?,
    val temperatureMin: Double?,
    val temperatureAvg: Double?,
    val precipitation: Double?,
    val humidity: Double?,
    val windSpeed: Double?,
    val pressure: Double?,
    val userNote: String?,
    val source: String
)
