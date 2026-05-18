# 架构设计

## 整体架构

采用 MVVM + Clean Architecture 分层架构。

```
┌─────────────────────────────────────────────┐
│                   UI Layer                  │
│  Screen (Compose) ← ViewModel ← UiState    │
└─────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────┐
│               Domain Layer                  │
│  UseCase ← Repository Interface             │
└─────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────┐
│                Data Layer                   │
│  Repository Impl ← DAO / ApiService         │
│  Room Database    ← Retrofit + OkHttp       │
│  DataStore                                  │
└─────────────────────────────────────────────┘
```

## 分层职责

### UI Layer

- **Screen**: Compose UI，只负责展示和用户交互
- **ViewModel**: 管理 UI 状态，调用 UseCase
- **UiState**: 数据类，表示 UI 状态 (Loading/Success/Error)

### Domain Layer

- **UseCase**: 封装单一业务逻辑，被 ViewModel 调用
- **Repository Interface**: 定义数据访问契约
- **Model**: 领域模型，供 UI 使用

### Data Layer

- **Repository Implementation**: 实现数据获取逻辑
- **Room**: 本地数据库
- **Retrofit**: 网络请求
- **DataStore**: 键值对存储 (设置)

## 依赖注入

使用手动依赖注入 (AppContainer)，避免引入 Hilt/Koin 等大型库。

```kotlin
class AppContainer(context: Context) {
    val settingsDataStore = SettingsDataStore(context)
    val weatherRepository: WeatherRepository = WeatherRepositoryImpl(...)
    val getWeatherByDateUseCase = GetWeatherByDateUseCase(...)
    // ...
}
```

## 状态管理

ViewModel 使用 StateFlow 管理状态：

```kotlin
data class CalendarUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val data: List<DayItem> = emptyList()
)
```

## 后台任务

使用 WorkManager 实现每日天气同步：

- **DailyWeatherSyncWorker**: 执行同步任务
- **WorkManagerScheduler**: 管理任务调度
- **Constraints**: 需要网络连接

## 数据流

```
用户操作 → Screen → ViewModel → UseCase → Repository → DAO/API
                                                      ↓
                                          Room (本地缓存)
                                          Open-Meteo (远程)
```

## 关键决策

1. **不使用 Hilt**: 项目规模小，手动注入足够
2. **DataStore 替代 SharedPreferences**: 更现代的 API
3. **Kotlinx Serialization**: 替代 Gson，与 Kotlin 协程更好配合
4. **Open-Meteo API**: 免费、无需 API Key
