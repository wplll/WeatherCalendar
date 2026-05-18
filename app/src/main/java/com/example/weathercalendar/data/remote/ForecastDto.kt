package com.example.weathercalendar.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ForecastResponse(
    val latitude: Double,
    val longitude: Double,
    @SerialName("timezone")
    val timezone: String = "",
    @SerialName("daily")
    val daily: DailyData? = null
)

@Serializable
data class DailyData(
    val time: List<String> = emptyList(),
    @SerialName("weather_code")
    val weatherCode: List<Int?> = emptyList(),
    @SerialName("temperature_2m_max")
    val temperatureMax: List<Double?> = emptyList(),
    @SerialName("temperature_2m_min")
    val temperatureMin: List<Double?> = emptyList(),
    @SerialName("temperature_2m_mean")
    val temperatureMean: List<Double?> = emptyList(),
    @SerialName("precipitation_sum")
    val precipitationSum: List<Double?> = emptyList(),
    @SerialName("relative_humidity_2m_mean")
    val humidityMean: List<Double?> = emptyList(),
    @SerialName("wind_speed_10m_max")
    val windSpeedMax: List<Double?> = emptyList(),
    @SerialName("surface_pressure_mean")
    val pressureMean: List<Double?> = emptyList()
)
