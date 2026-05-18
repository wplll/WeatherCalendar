# WeatherCalendar - 天气日历

一个 Android 原生天气日历应用，可以查看每天的天气记录并添加备注。

## 功能列表

### 已完成功能

- 月历显示，周一起始
- 月份切换
- 今天日期高亮
- 选中日期高亮
- 备注标记（小圆点）
- 点击日期查看详情
- 天气详情展示（温度、湿度、风速、气压等）
- 历史天气查询（过去日期）
- 天气预报查询（今天及未来）
- 备注保存到本地数据库
- 刷新天气时保留备注
- 设置页面（城市、经纬度、自动记录开关）
- DataStore 持久化设置
- WorkManager 每日自动同步天气
- 错误处理（网络失败、API 异常）
- Material 3 风格 UI

## 技术栈

| 技术 | 用途 |
|------|------|
| Kotlin | 开发语言 |
| Jetpack Compose | UI 框架 |
| Material 3 | 设计系统 |
| Navigation Compose | 页面导航 |
| Room | 本地数据库 |
| Retrofit + OkHttp | 网络请求 |
| Kotlinx Serialization | JSON 解析 |
| DataStore | 键值对存储 |
| WorkManager | 后台任务 |
| Coroutines | 异步处理 |
| MVVM | 架构模式 |

## 项目结构

```
app/src/main/java/com/example/weathercalendar/
├── MainActivity.kt
├── WeatherCalendarApp.kt      # Application 类
├── AppContainer.kt             # 依赖注入容器
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt     # Room 数据库
│   │   ├── WeatherDao.kt      # 数据访问对象
│   │   ├── WeatherRecordEntity.kt  # 数据库实体
│   │   └── SettingsDataStore.kt    # 设置存储
│   ├── remote/
│   │   ├── WeatherApiService.kt    # Retrofit 接口
│   │   ├── ForecastDto.kt         # API 响应模型
│   │   └── WeatherCodeMapper.kt   # 天气代码映射
│   └── repository/
│       └── WeatherRepositoryImpl.kt # Repository 实现
├── domain/
│   ├── model/
│   │   └── WeatherRecord.kt   # 领域模型
│   ├── repository/
│   │   └── WeatherRepository.kt    # Repository 接口
│   └── usecase/
│       ├── GetWeatherByDateUseCase.kt
│       ├── GetMonthlyWeatherUseCase.kt
│       ├── RefreshWeatherUseCase.kt
│       └── SaveWeatherNoteUseCase.kt
├── ui/
│   ├── calendar/
│   │   ├── CalendarScreen.kt
│   │   └── CalendarViewModel.kt
│   ├── detail/
│   │   ├── DetailScreen.kt
│   │   └── DetailViewModel.kt
│   ├── settings/
│   │   └── SettingsScreen.kt
│   ├── navigation/
│   │   ├── NavGraph.kt
│   │   └── Screen.kt
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
└── worker/
    ├── DailyWeatherSyncWorker.kt  # 每日同步任务
    └── WorkManagerScheduler.kt    # 任务调度器
```

## 天气数据来源

使用 [Open-Meteo API](https://open-meteo.com/)，免费开源天气 API。

- **Forecast API**: 获取今天及未来的天气预报
- **Historical API**: 获取过去日期的历史天气
- 无需 API Key，全球覆盖

## 如何运行

### 环境要求

- Android Studio Hedgehog (2023.1.1) 或更高版本
- Android SDK 35
- JDK 11+

### 运行步骤

1. 克隆或下载项目
2. 用 Android Studio 打开 `WeatherCalendar` 目录
3. 等待 Gradle 同步完成
4. 连接 Android 设备或启动模拟器
5. 点击 Run 按钮运行

### 首次运行

应用会自动请求 Open-Meteo API 获取天气数据，请确保设备有网络连接。

## 如何修改默认城市

### 方式一：应用内设置

1. 打开应用
2. 点击右上角齿轮图标进入设置
3. 修改城市名称、经纬度
4. 点击"保存设置"

### 方式二：修改代码默认值

修改 `data/local/SettingsDataStore.kt`:

```kotlin
data class AppSettings(
    val cityName: String = DEFAULT_CITY,
    val latitude: Double = DEFAULT_LAT,
    val longitude: Double = DEFAULT_LON,
    val autoRecord: Boolean = true
) {
    companion object {
        const val DEFAULT_CITY = "Tokyo"      // 修改这里
        const val DEFAULT_LAT = 35.6762       // 修改这里
        const val DEFAULT_LON = 139.6503      // 修改这里
    }
}
```

## 当前已完成功能

| 功能 | 状态 |
|------|------|
| 月历显示 | ✅ 完成 |
| 月份切换 | ✅ 完成 |
| 今天高亮 | ✅ 完成 |
| 选中高亮 | ✅ 完成 |
| 备注标记 | ✅ 完成 |
| 点击进入详情 | ✅ 完成 |
| 天气详情展示 | ✅ 完成 |
| 历史天气查询 | ✅ 完成 |
| 天气预报查询 | ✅ 完成 |
| 备注保存 | ✅ 完成 |
| 刷新天气 | ✅ 完成 |
| 保留备注 | ✅ 完成 |
| 设置持久化 | ✅ 完成 |
| 自动同步 | ✅ 完成 |
| 错误处理 | ✅ 完成 |

## 后续可扩展方向

- 多城市支持
- 天气图标/动画
- 温度折线图
- 天气预警通知
- 小组件 (Widget)
- 深色模式优化
- 多语言支持
- 数据导出
- 天气分享

## 开发文档

- [数据库设计](docs/database_design.md)
- [API 设计](docs/api_design.md)
- [架构设计](docs/architecture.md)

## 许可证

MIT License
