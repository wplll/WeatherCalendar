package com.example.weathercalendar.domain.repository

import com.example.weathercalendar.domain.model.WeatherRecord

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val exception: Throwable? = null) : Result<Nothing>()
}

interface WeatherRepository {

    /**
     * 获取指定日期天气，优先本地缓存，无缓存则请求 API
     */
    suspend fun getWeatherByDate(
        date: String,
        latitude: Double,
        longitude: Double,
        cityName: String
    ): Result<WeatherRecord>

    /**
     * 获取指定月份所有天气记录
     */
    suspend fun getMonthlyWeather(year: Int, month: Int): Result<List<WeatherRecord>>

    /**
     * 强制刷新指定日期天气（从 API 获取）
     */
    suspend fun refreshWeatherByDate(
        date: String,
        latitude: Double,
        longitude: Double,
        cityName: String
    ): Result<WeatherRecord>

    /**
     * 保存用户备注
     */
    suspend fun saveNote(date: String, note: String): Result<Unit>
}
