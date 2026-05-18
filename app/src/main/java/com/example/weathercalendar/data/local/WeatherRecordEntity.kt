package com.example.weathercalendar.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "weather_records",
    indices = [Index(value = ["date"], unique = true)]
)
data class WeatherRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,           // yyyy-MM-dd
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val weatherCode: Int? = null,
    val weatherText: String? = null,
    val temperatureMax: Double? = null,
    val temperatureMin: Double? = null,
    val temperatureAvg: Double? = null,
    val precipitation: Double? = null,
    val humidity: Double? = null,
    val windSpeed: Double? = null,
    val pressure: Double? = null,
    val source: String,         // local / forecast / historical / manual
    val userNote: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
