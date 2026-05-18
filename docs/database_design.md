# 数据库设计

## 概述

使用 Room 持久化天气记录和用户备注。

## 表结构

### weather_records

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键，自增 |
| date | String | 日期，格式 yyyy-MM-dd，唯一索引 |
| latitude | Double | 纬度 |
| longitude | Double | 经度 |
| cityName | String | 城市名称 |
| weatherCode | Int? | WMO 天气代码 |
| weatherText | String? | 中文天气描述 |
| temperatureMax | Double? | 最高温度 |
| temperatureMin | Double? | 最低温度 |
| temperatureAvg | Double? | 平均温度 |
| precipitation | Double? | 降水量 (mm) |
| humidity | Double? | 湿度 (%) |
| windSpeed | Double? | 风速 (km/h) |
| pressure | Double? | 气压 (hPa) |
| source | String | 数据来源: local/forecast/historical/manual |
| userNote | String? | 用户备注 |
| createdAt | Long | 创建时间戳 |
| updatedAt | Long | 更新时间戳 |

## 索引

- `date` 字段建立唯一索引，确保每天只有一条记录

## 设计决策

1. **date 作为业务主键**: 虽然有自增 id，但 date 是业务层面的唯一标识
2. **保留 userNote**: 刷新天气数据时不会覆盖用户备注
3. **source 字段**: 记录数据来源，便于调试和展示
4. **可空字段**: 天气数据可能不完整，使用可空类型
