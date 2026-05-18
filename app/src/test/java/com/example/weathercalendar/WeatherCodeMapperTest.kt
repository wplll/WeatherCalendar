package com.example.weathercalendar

import com.example.weathercalendar.data.remote.WeatherCodeMapper
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherCodeMapperTest {

    @Test
    fun `clear sky returns 晴`() {
        assertEquals("晴", WeatherCodeMapper.toChineseText(0))
    }

    @Test
    fun `mainly clear returns 大部晴朗`() {
        assertEquals("大部晴朗", WeatherCodeMapper.toChineseText(1))
    }

    @Test
    fun `partly cloudy returns 局部多云`() {
        assertEquals("局部多云", WeatherCodeMapper.toChineseText(2))
    }

    @Test
    fun `overcast returns 多云`() {
        assertEquals("多云", WeatherCodeMapper.toChineseText(3))
    }

    @Test
    fun `fog returns 雾`() {
        assertEquals("雾", WeatherCodeMapper.toChineseText(45))
        assertEquals("雾", WeatherCodeMapper.toChineseText(48))
    }

    @Test
    fun `light rain returns 小雨`() {
        assertEquals("小雨", WeatherCodeMapper.toChineseText(61))
    }

    @Test
    fun `moderate rain returns 中雨`() {
        assertEquals("中雨", WeatherCodeMapper.toChineseText(63))
    }

    @Test
    fun `heavy rain returns 大雨`() {
        assertEquals("大雨", WeatherCodeMapper.toChineseText(65))
    }

    @Test
    fun `light snow returns 小雪`() {
        assertEquals("小雪", WeatherCodeMapper.toChineseText(71))
    }

    @Test
    fun `thunderstorm returns 雷暴`() {
        assertEquals("雷暴", WeatherCodeMapper.toChineseText(95))
    }

    @Test
    fun `unknown code returns 未知`() {
        assertEquals("未知", WeatherCodeMapper.toChineseText(999))
    }

    @Test
    fun `negative code returns 未知`() {
        assertEquals("未知", WeatherCodeMapper.toChineseText(-1))
    }
}
