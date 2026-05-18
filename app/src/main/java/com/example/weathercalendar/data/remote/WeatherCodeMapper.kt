package com.example.weathercalendar.data.remote

/**
 * WMO 天气代码转中文描述
 * 参考: https://open-meteo.com/en/docs
 */
object WeatherCodeMapper {

    fun toChineseText(code: Int): String = when (code) {
        0 -> "晴"
        1 -> "大部晴朗"
        2 -> "局部多云"
        3 -> "多云"
        45, 48 -> "雾"
        51 -> "小毛毛雨"
        53 -> "中毛毛雨"
        55 -> "大毛毛雨"
        56, 57 -> "冻毛毛雨"
        61 -> "小雨"
        63 -> "中雨"
        65 -> "大雨"
        66, 67 -> "冻雨"
        71 -> "小雪"
        73 -> "中雪"
        75 -> "大雪"
        77 -> "雪粒"
        80 -> "小阵雨"
        81 -> "中阵雨"
        82 -> "大阵雨"
        85 -> "小阵雪"
        86 -> "大阵雪"
        95 -> "雷暴"
        96, 99 -> "雷暴伴冰雹"
        else -> "未知"
    }
}
