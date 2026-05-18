# Expo 迁移计划

## 1. 目标

将当前基于 Kotlin + Jetpack Compose 的 Android 原生应用迁移为基于 Expo + React Native 的跨平台项目，并保留以下核心能力：

- 月历浏览与月份切换
- 按日期查看天气详情
- 历史天气与未来预报查询
- 本地备注保存
- 城市、经纬度、自动记录设置
- Android APK 构建与分发

迁移后的目标框架建议：

- Expo SDK
- React Native
- TypeScript
- Expo Router
- Zustand 或 React Context + hooks
- SQLite 持久化
- `expo-secure-store` / `@react-native-async-storage/async-storage` 保存轻量设置
- EAS Build 生成 APK

## 2. 当前项目盘点

当前项目是标准 Android 原生工程，不是 React Native 工程。

### 现有技术栈

| 当前能力 | 当前实现 |
| --- | --- |
| UI | Jetpack Compose + Material 3 |
| 导航 | Navigation Compose |
| 本地数据库 | Room |
| 网络层 | Retrofit + OkHttp |
| JSON | Kotlinx Serialization |
| 设置存储 | DataStore |
| 后台任务 | WorkManager |
| 架构 | MVVM + Clean Architecture |

### 现有模块

| 原生模块 | 迁移后对应 |
| --- | --- |
| `ui/calendar` | `app/(tabs)/calendar.tsx` + `features/calendar/*` |
| `ui/detail` | `app/detail/[date].tsx` + `features/weather-detail/*` |
| `ui/settings` | `app/settings.tsx` + `features/settings/*` |
| `domain/usecase` | `src/domain/usecases/*` |
| `data/repository` | `src/data/repositories/*` |
| `data/local/Room` | `expo-sqlite` |
| `data/local/DataStore` | `AsyncStorage` 或 `expo-secure-store` |
| `data/remote/Retrofit` | `fetch` / `axios` + DTO 映射 |
| `worker/WorkManager` | `expo-background-fetch` + `expo-task-manager`，必要时降级为前台刷新 |

## 3. 关键结论

### 可以复用的部分

- 业务规则可以复用：按日期判断走 Forecast API 还是 Historical API
- 数据模型可以复用：天气记录字段、备注保留逻辑、天气码映射逻辑
- 分层思想可以复用：`domain / data / features`
- Open-Meteo API 设计可以直接延续

### 必须重写的部分

- 全部 UI
- ViewModel 与 Compose 状态管理
- Room、DataStore、WorkManager 的平台实现
- Gradle 构建链路
- Android 原生入口与主题体系

### 需要提前确认的技术约束

1. Expo 对后台任务的能力弱于原生 Android。
   - `expo-background-fetch` 的执行频率由系统决定，不能等价替代 WorkManager 的每日准点执行。
   - 如果“每天必定自动记录”是硬性需求，需评估是否接受 `prebuild + config plugin + 原生模块`，或保留原生 Android 方案。
2. APK 导出建议走 EAS Build。
   - 本地直接 `expo export` 不能生成可安装 APK。
   - 推荐命令链路是 `eas build -p android --profile preview`。
3. 当前仓库中文文档和界面文案需要统一检查编码。
   - 现有文件内容在当前终端显示为乱码，迁移前应确认源码实际编码，并在新项目统一使用 UTF-8。

## 4. 目标目录结构

```text
WeatherCalendar/
|- app/
|  |- _layout.tsx
|  |- index.tsx
|  |- settings.tsx
|  |- detail/
|     |- [date].tsx
|- src/
|  |- domain/
|  |  |- models/
|  |  |- repositories/
|  |  |- usecases/
|  |- data/
|  |  |- local/
|  |  |- remote/
|  |  |- repositories/
|  |- features/
|  |  |- calendar/
|  |  |- weather-detail/
|  |  |- settings/
|  |- shared/
|     |- components/
|     |- theme/
|     |- utils/
|- assets/
|- app.json
|- eas.json
|- package.json
```

## 5. 分阶段实施计划

### 阶段 0：基线冻结

- 为当前原生版补充 Git 仓库基线
- 保存现有 README、架构文档、数据库设计、API 设计
- 记录当前功能清单和可接受行为
- 补充关键单元测试说明，作为迁移验收标准

### 阶段 1：创建 Expo 工程骨架

- 使用 TypeScript 模板创建 Expo 项目
- 接入 Expo Router
- 建立 `src/domain`、`src/data`、`src/features` 结构
- 配置 ESLint、Prettier、路径别名
- 配置 `app.json`、Android 包名、图标、启动图

### 阶段 2：迁移领域层

- 迁移 `WeatherRecord`
- 迁移天气码映射
- 迁移以下 use case：
  - `GetWeatherByDate`
  - `GetMonthlyWeather`
  - `RefreshWeather`
  - `SaveWeatherNote`
- 使用 TypeScript 单元测试锁定业务规则

### 阶段 3：迁移数据层

- 用 `expo-sqlite` 建立 `weather_records`
- 用 `AsyncStorage` 保存城市、经纬度、自动记录设置
- 用 `fetch` 或 `axios` 实现 Open-Meteo 客户端
- 保留“刷新天气时不覆盖备注”的现有逻辑
- 增加数据库初始化和迁移脚本

### 阶段 4：迁移界面与导航

- 月历页
- 详情页
- 设置页
- 加载态、错误态、刷新态
- 保持现有功能等价后，再做视觉优化

### 阶段 5：处理后台同步

- 首选方案：`expo-background-fetch` + `expo-task-manager`
- 若系统调度不满足产品要求：
  - 方案 A：接受“尽力而为”的后台刷新
  - 方案 B：改成应用启动时补采集
  - 方案 C：改用 Expo prebuild 后接入原生 Android WorkManager
- 在 README 中明确能力边界

### 阶段 6：构建与发布

- 配置 `eas.json`
- 准备 `preview` 与 `production` 两套 profile
- 通过 EAS Build 生成 APK
- 在真机验证：
  - 安装
  - 冷启动
  - 网络异常
  - 设置持久化
  - 备注保存
  - 月份切换
  - 历史天气和未来天气查询

## 6. 推荐依赖

| 用途 | 建议依赖 |
| --- | --- |
| 路由 | `expo-router` |
| 本地数据库 | `expo-sqlite` |
| 设置存储 | `@react-native-async-storage/async-storage` |
| 网络请求 | 原生 `fetch` 或 `axios` |
| 状态管理 | `zustand` |
| 日期处理 | `date-fns` |
| 后台任务 | `expo-background-fetch`, `expo-task-manager` |
| 测试 | `jest`, `@testing-library/react-native` |

## 7. 主要风险

| 风险 | 影响 | 应对 |
| --- | --- | --- |
| 后台任务能力不等价 | 自动记录行为可能退化 | 尽早做 PoC，先决定产品接受哪种级别 |
| UI 需要完全重写 | 工期高于普通升级 | 按页面逐步替换，不在早期做视觉重构 |
| SQLite 迁移逻辑写错 | 备注或历史数据异常 | 先补领域层和仓储层测试 |
| 中文编码问题 | 文案乱码、文档不可读 | 全仓统一 UTF-8，并在迁移时修正文案 |

## 8. 建议里程碑

1. 第 1 个里程碑：Expo 项目可启动，完成路由、主题、领域模型
2. 第 2 个里程碑：天气查询与本地存储跑通
3. 第 3 个里程碑：三个主要页面功能对齐原生版
4. 第 4 个里程碑：后台同步策略定稿，APK 成功导出
5. 第 5 个里程碑：真机回归通过，原生仓库进入维护冻结

## 9. 验收标准

- 能通过 EAS Build 生成可安装 APK
- 能查看月历并切换月份
- 能查看任意日期天气详情
- 能保存并读取备注
- 能修改城市、经纬度与自动记录设置
- 能区分历史天气与未来预报
- 数据库重启后仍可读取已有记录
- 后台同步行为与文档描述一致

## 10. 推荐执行顺序

如果目标是尽快得到可安装 APK，而不是长期并行维护两套客户端，建议按以下顺序推进：

1. 先保留当前原生版作为功能基线
2. 在同仓库新建 Expo 应用骨架
3. 先迁移领域层和数据层
4. 再迁移 UI
5. 最后决定后台同步是否需要原生扩展

这样可以最早暴露 Expo 的真实限制，也能避免在 UI 已经重写后才发现核心行为无法满足预期。
