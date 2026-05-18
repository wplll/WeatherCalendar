# WeatherCalendar - 天气日历

基于 Expo + React Native + TypeScript 的天气日历应用，可查看每天的天气记录并添加备注。

## 功能列表

- 月历显示，周一起始
- 月份切换
- 今天日期高亮
- 备注标记（小圆点）
- 点击日期查看详情
- 天气详情展示（温度、湿度、风速、气压等）
- 历史天气查询（过去日期，走 Open-Meteo Historical API）
- 天气预报查询（今天及未来，走 Open-Meteo Forecast API）
- 备注保存到本地 SQLite
- 刷新天气时保留已有备注
- 设置页面（城市、经纬度、自动记录开关）
- AsyncStorage 持久化设置
- 后台天气同步（expo-background-fetch + expo-task-manager）

## 技术栈

| 技术 | 用途 |
|------|------|
| TypeScript | 开发语言 |
| Expo SDK 53 | 框架 |
| React Native | UI 框架 |
| Expo Router | 页面导航 |
| expo-sqlite | 本地数据库 |
| @react-native-async-storage/async-storage | 键值对存储 |
| fetch | 网络请求 |
| date-fns | 日期处理 |
| expo-background-fetch + expo-task-manager | 后台任务 |
| Jest + ts-jest | 测试 |

## 项目结构

```
WeatherCalendar/
├── app/                          # Expo Router 页面
│   ├── _layout.tsx               # 根布局
│   ├── index.tsx                 # 月历页
│   ├── settings.tsx              # 设置页
│   └── detail/
│       └── [date].tsx            # 天气详情页
├── src/
│   ├── domain/
│   │   └── models/
│   │       └── weather.ts        # 领域模型
│   ├── data/
│   │   ├── local/
│   │   │   ├── database.ts       # SQLite 数据库
│   │   │   └── settings.ts       # AsyncStorage 设置
│   │   ├── remote/
│   │   │   ├── weatherApi.ts     # Open-Meteo API 客户端
│   │   │   └── weatherCodeMapper.ts  # 天气代码映射
│   │   └── repositories/
│   │       └── weatherRepository.ts  # Repository 实现
│   ├── features/
│   │   └── background-sync/
│   │       └── index.ts          # 后台同步
│   └── shared/
│       ├── theme/
│       │   └── colors.ts         # 颜色定义
│       └── utils/
│           └── dateUtils.ts      # 日期工具函数
├── __tests__/                    # 单元测试
│   ├── weatherCodeMapper.test.ts
│   ├── dateUtils.test.ts
│   └── refreshWeather.test.ts
├── docs/                         # 原始设计文档（保留）
│   ├── architecture.md
│   ├── database_design.md
│   ├── api_design.md
│   └── expo_migration_plan.md
├── app.json
├── eas.json
├── package.json
└── tsconfig.json
```

## 天气数据来源

使用 [Open-Meteo API](https://open-meteo.com/)，免费开源天气 API。

- **Forecast API**: 获取今天及未来的天气预报
- **Historical API**: 获取过去日期的历史天气
- 无需 API Key，全球覆盖

## 如何运行

### 环境要求

- Node.js 18+
- npm 或 yarn
- Expo CLI (`npx expo`)

### 运行步骤

```bash
# 安装依赖
npm install

# 启动开发服务器
npx expo start

# 运行测试
npm test
```

### 首次运行

应用会自动请求 Open-Meteo API 获取天气数据，请确保设备有网络连接。

## 如何修改默认城市

### 方式一：应用内设置

1. 打开应用
2. 点击右上角"设置"按钮
3. 修改城市名称、经纬度
4. 点击"保存设置"

### 方式二：修改代码默认值

修改 `src/domain/models/weather.ts`:

```typescript
export const DEFAULT_SETTINGS: AppSettings = {
  cityName: 'Tokyo',      // 修改这里
  latitude: 35.6762,      // 修改这里
  longitude: 139.6503,    // 修改这里
  autoRecord: true,
};
```

## 如何导出 APK

### 使用 EAS Build

```bash
# 安装 EAS CLI
npm install -g eas-cli

# 登录 Expo 账号
eas login

# 构建 APK (preview profile)
eas build -p android --profile preview
```

构建完成后会提供 APK 下载链接。

### 本地构建（需要 Android SDK）

```bash
# 生成原生项目
npx expo prebuild -p android

# 本地构建 APK
cd android && ./gradlew assembleRelease
```

## 后台同步说明

### 当前实现

- 使用 `expo-background-fetch` + `expo-task-manager` 实现后台天气同步
- 系统会尝试每隔约 1 小时执行一次同步
- 应用启动时会自动执行一次同步（作为后台同步的补充）

### 与原生 WorkManager 的差异

| 能力 | 原生 WorkManager | expo-background-fetch |
|------|------------------|----------------------|
| 执行频率 | 每天准点执行 | 系统决定，不保证精确 |
| 电池优化 | 系统级豁免 | 受系统电池优化限制 |
| 可靠性 | 高 | 中等 |

**限制**: `expo-background-fetch` 无法完全等价替代原生 `WorkManager` 的每日准点执行能力。后台同步采用"尽力而为"策略，应用启动时的补同步确保每天至少有一次记录。

### 替代方案

如果需要更可靠的每日同步：
1. 使用 `npx expo prebuild` 生成原生项目后，在 Android 原生代码中集成 WorkManager
2. 或者接受"启动时补同步"的行为

## 保留的原始文件

以下目录包含原始 Android 原生项目的源码，仅作为迁移参考保留：

- `app/src/` - Kotlin 源码
- `build.gradle.kts` - Gradle 配置
- `gradle/` - Gradle wrapper

这些文件不再参与构建，可在确认迁移完成后手动删除。

## 开发文档

- [架构设计](docs/architecture.md)
- [数据库设计](docs/database_design.md)
- [API 设计](docs/api_design.md)
- [Expo 迁移计划](docs/expo_migration_plan.md)

## 许可证

MIT License
