package com.example.weathercalendar.data.repository

import com.example.weathercalendar.data.local.WeatherDao
import com.example.weathercalendar.data.local.WeatherRecordEntity
import com.example.weathercalendar.data.remote.WeatherApiService
import com.example.weathercalendar.data.remote.WeatherCodeMapper
import com.example.weathercalendar.domain.model.WeatherRecord
import com.example.weathercalendar.domain.repository.Result
import com.example.weathercalendar.domain.repository.WeatherRepository
import java.time.LocalDate
import java.time.YearMonth

class WeatherRepositoryImpl(
    private val weatherDao: WeatherDao,
    private val weatherApiService: WeatherApiService
) : WeatherRepository {

    override suspend fun getWeatherByDate(
        date: String,
        latitude: Double,
        longitude: Double,
        cityName: String
    ): Result<WeatherRecord> {
        return try {
            val localRecord = weatherDao.getWeatherByDate(date)
            if (localRecord != null) {
                return Result.Success(localRecord.toDomain())
            }
            refreshWeatherByDate(date, latitude, longitude, cityName)
        } catch (e: Exception) {
            Result.Error("获取天气数据失败: ${e.message}", e)
        }
    }

    override suspend fun getMonthlyWeather(year: Int, month: Int): Result<List<WeatherRecord>> {
        return try {
            val yearMonth = YearMonth.of(year, month)
            val startDate = yearMonth.atDay(1).toString()
            val endDate = yearMonth.atEndOfMonth().toString()
            val records = weatherDao.getWeatherRecordsBetween(startDate, endDate)
            Result.Success(records.map { it.toDomain() })
        } catch (e: Exception) {
            Result.Error("获取月度数据失败: ${e.message}", e)
        }
    }

    override suspend fun refreshWeatherByDate(
        date: String,
        latitude: Double,
        longitude: Double,
        cityName: String
    ): Result<WeatherRecord> {
        return try {
            val localDate = LocalDate.parse(date)
            val today = LocalDate.now()

            val response = if (localDate.isBefore(today)) {
                weatherApiService.getHistoricalWeather(
                    latitude = latitude,
                    longitude = longitude,
                    startDate = date,
                    endDate = date
                )
            } else {
                weatherApiService.getForecast(
                    latitude = latitude,
                    longitude = longitude,
                    startDate = date,
                    endDate = date
                )
            }

            val daily = response.daily
            if (daily == null || daily.time.isEmpty()) {
                return Result.Error("API 返回数据为空")
            }

            // 保留原有备注
            val existingRecord = weatherDao.getWeatherByDate(date)
            val existingNote = existingRecord?.userNote

            val entity = WeatherRecordEntity(
                id = existingRecord?.id ?: 0,
                date = date,
                latitude = latitude,
                longitude = longitude,
                cityName = cityName,
                weatherCode = daily.weatherCode.firstOrNull(),
                weatherText = daily.weatherCode.firstOrNull()?.let { WeatherCodeMapper.toChineseText(it) },
                temperatureMax = daily.temperatureMax.firstOrNull(),
                temperatureMin = daily.temperatureMin.firstOrNull(),
                temperatureAvg = daily.temperatureMean.firstOrNull(),
                precipitation = daily.precipitationSum.firstOrNull(),
                humidity = daily.humidityMean.firstOrNull(),
                windSpeed = daily.windSpeedMax.firstOrNull(),
                pressure = daily.pressureMean.firstOrNull(),
                source = if (localDate.isBefore(today)) "historical" else "forecast",
                userNote = existingNote,
                createdAt = existingRecord?.createdAt ?: System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            weatherDao.insertOrUpdate(entity)
            Result.Success(entity.toDomain())
        } catch (e: Exception) {
            Result.Error("获取天气数据失败: ${e.message}", e)
        }
    }

    override suspend fun saveNote(date: String, note: String): Result<Unit> {
        return try {
            weatherDao.updateNote(date, note)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error("保存备注失败: ${e.message}", e)
        }
    }
}

private fun WeatherRecordEntity.toDomain(): WeatherRecord {
    return WeatherRecord(
        date = date,
        cityName = cityName,
        weatherText = weatherText ?: "未知",
        temperatureMax = temperatureMax,
        temperatureMin = temperatureMin,
        temperatureAvg = temperatureAvg,
        precipitation = precipitation,
        humidity = humidity,
        windSpeed = windSpeed,
        pressure = pressure,
        userNote = userNote,
        source = source
    )
}
