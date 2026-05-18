package com.example.weathercalendar

import android.content.Context
import com.example.weathercalendar.data.local.AppDatabase
import com.example.weathercalendar.data.local.SettingsDataStore
import com.example.weathercalendar.data.remote.WeatherApiService
import com.example.weathercalendar.data.repository.WeatherRepositoryImpl
import com.example.weathercalendar.domain.repository.WeatherRepository
import com.example.weathercalendar.domain.usecase.GetWeatherByDateUseCase
import com.example.weathercalendar.domain.usecase.GetMonthlyWeatherUseCase
import com.example.weathercalendar.domain.usecase.RefreshWeatherUseCase
import com.example.weathercalendar.domain.usecase.SaveWeatherNoteUseCase
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit
import okhttp3.MediaType.Companion.toMediaType

class AppContainer(context: Context) {

    private val database = AppDatabase.getInstance(context)
    private val weatherDao = database.weatherDao()

    val settingsDataStore = SettingsDataStore(context)

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val weatherApiService: WeatherApiService = retrofit.create(WeatherApiService::class.java)

    val weatherRepository: WeatherRepository = WeatherRepositoryImpl(weatherDao, weatherApiService)

    val getWeatherByDateUseCase = GetWeatherByDateUseCase(weatherRepository, settingsDataStore)
    val getMonthlyWeatherUseCase = GetMonthlyWeatherUseCase(weatherRepository)
    val refreshWeatherUseCase = RefreshWeatherUseCase(weatherRepository, settingsDataStore)
    val saveWeatherNoteUseCase = SaveWeatherNoteUseCase(weatherRepository)
}
