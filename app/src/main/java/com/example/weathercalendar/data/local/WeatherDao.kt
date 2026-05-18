package com.example.weathercalendar.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface WeatherDao {

    @Query("SELECT * FROM weather_records WHERE date = :date LIMIT 1")
    suspend fun getWeatherByDate(date: String): WeatherRecordEntity?

    @Query("SELECT * FROM weather_records WHERE date BETWEEN :startDate AND :endDate ORDER BY date")
    suspend fun getWeatherRecordsBetween(startDate: String, endDate: String): List<WeatherRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(record: WeatherRecordEntity)

    @Query("UPDATE weather_records SET userNote = :note, updatedAt = :updatedAt WHERE date = :date")
    suspend fun updateNote(date: String, note: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM weather_records WHERE date = :date")
    suspend fun deleteByDate(date: String)
}
