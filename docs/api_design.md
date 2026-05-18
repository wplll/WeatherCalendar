# API 设计

## 数据来源

使用 [Open-Meteo API](https://open-meteo.com/)，免费开源天气 API。

## API 端点

### 1. Forecast API (天气预报)

```
GET https://api.open-meteo.com/v1/forecast
```

用于获取今天及未来的天气数据。

**参数:**
- `latitude`: 纬度
- `longitude`: 经度
- `daily`: 需要的天气字段
- `timezone`: 时区 (auto)
- `start_date`: 开始日期
- `end_date`: 结束日期

### 2. Historical Weather API (历史天气)

```
GET https://api.open-meteo.com/v1/archive
```

用于获取过去日期的天气数据。

**参数:** 同 Forecast API

## 日期判断逻辑

```kotlin
val today = LocalDate.now()
val targetDate = LocalDate.parse(date)

if (targetDate.isBefore(today)) {
    // 使用 Historical API
} else {
    // 使用 Forecast API
}
```

## 返回字段

| 字段 | 说明 |
|------|------|
| weather_code | WMO 天气代码 |
| temperature_2m_max | 最高温度 |
| temperature_2m_min | 最低温度 |
| temperature_2m_mean | 平均温度 |
| precipitation_sum | 降水量 |
| relative_humidity_2m_mean | 湿度 |
| wind_speed_10m_max | 最大风速 |
| surface_pressure_mean | 平均气压 |

## WMO 天气代码

| 代码 | 描述 |
|------|------|
| 0 | 晴 |
| 1-3 | 少云到多云 |
| 45, 48 | 雾 |
| 51-55 | 毛毛雨 |
| 61-65 | 雨 |
| 71-75 | 雪 |
| 80-82 | 阵雨 |
| 95 | 雷暴 |

完整映射见 `WeatherCodeMapper.kt`。
