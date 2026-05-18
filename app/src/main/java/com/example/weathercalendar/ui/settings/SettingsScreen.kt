package com.example.weathercalendar.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.weathercalendar.data.local.AppSettings
import com.example.weathercalendar.data.local.SettingsDataStore
import com.example.weathercalendar.worker.WorkManagerScheduler
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    settingsDataStore: SettingsDataStore
) {
    val context = LocalContext.current
    val settings by settingsDataStore.settingsFlow.collectAsState(initial = AppSettings())
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var cityName by remember(settings.cityName) { mutableStateOf(settings.cityName) }
    var latitude by remember(settings.latitude) { mutableStateOf(settings.latitude.toString()) }
    var longitude by remember(settings.longitude) { mutableStateOf(settings.longitude.toString()) }
    var autoRecord by remember(settings.autoRecord) { mutableStateOf(settings.autoRecord) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 默认城市设置
            CitySetting(
                city = cityName,
                onCityChange = { cityName = it }
            )

            HorizontalDivider()

            // 经纬度设置
            LocationSetting(
                latitude = latitude,
                longitude = longitude,
                onLatitudeChange = { latitude = it },
                onLongitudeChange = { longitude = it }
            )

            HorizontalDivider()

            // 自动记录开关
            AutoRecordSetting(
                enabled = autoRecord,
                onToggle = { autoRecord = it }
            )

            HorizontalDivider()

            // 保存按钮
            Button(
                onClick = {
                    scope.launch {
                        val lat = latitude.toDoubleOrNull()
                        val lon = longitude.toDoubleOrNull()
                        if (lat == null || lon == null) {
                            snackbarHostState.showSnackbar("请输入有效的经纬度")
                            return@launch
                        }
                        settingsDataStore.updateLocation(lat, lon, cityName)
                        settingsDataStore.updateAutoRecord(autoRecord)

                        // 根据开关状态调度或取消 WorkManager
                        if (autoRecord) {
                            WorkManagerScheduler.scheduleDailyWeatherSync(context)
                        } else {
                            WorkManagerScheduler.cancelDailyWeatherSync(context)
                        }

                        snackbarHostState.showSnackbar("设置已保存")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("保存设置")
            }

            // 数据来源说明
            DataSourceInfo()
        }
    }
}

@Composable
private fun CitySetting(
    city: String,
    onCityChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "默认城市",
            style = MaterialTheme.typography.titleMedium
        )
        OutlinedTextField(
            value = city,
            onValueChange = onCityChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("城市名称") },
            singleLine = true
        )
    }
}

@Composable
private fun LocationSetting(
    latitude: String,
    longitude: String,
    onLatitudeChange: (String) -> Unit,
    onLongitudeChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "位置坐标",
            style = MaterialTheme.typography.titleMedium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = latitude,
                onValueChange = onLatitudeChange,
                modifier = Modifier.weight(1f),
                label = { Text("纬度") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )
            OutlinedTextField(
                value = longitude,
                onValueChange = onLongitudeChange,
                modifier = Modifier.weight(1f),
                label = { Text("经度") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )
        }
        Text(
            text = "默认: Tokyo (35.6762, 139.6503)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AutoRecordSetting(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "自动记录天气",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "每天自动记录当日天气数据",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = enabled,
            onCheckedChange = onToggle
        )
    }
}

@Composable
private fun DataSourceInfo() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "数据来源",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "天气数据由 Open-Meteo API 提供，支持全球历史和预报天气数据。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "版本：1.0.0",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
