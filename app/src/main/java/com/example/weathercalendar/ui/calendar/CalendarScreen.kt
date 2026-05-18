package com.example.weathercalendar.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weathercalendar.ui.theme.SelectedBackground
import com.example.weathercalendar.ui.theme.SelectedBorder
import com.example.weathercalendar.ui.theme.TodayBackground
import com.example.weathercalendar.ui.theme.TodayBorder
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onDateClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: CalendarViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val yearMonth = uiState.yearMonth
    val titleFormatter = DateTimeFormatter.ofPattern("yyyy年MM月")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("天气日历") },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "设置")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 8.dp)
        ) {
            MonthHeader(
                title = yearMonth.format(titleFormatter),
                onPrevious = { viewModel.previousMonth() },
                onNext = { viewModel.nextMonth() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            WeekdayHeader()

            Spacer(modifier = Modifier.height(4.dp))

            uiState.error?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.days) { dayItem ->
                        DayCell(
                            dayItem = dayItem,
                            onClick = {
                                dayItem.date?.let { date ->
                                    viewModel.selectDate(date)
                                    onDateClick(date.toString())
                                }
                            }
                        )
                    }
                }

                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthHeader(
    title: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "上个月")
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "下个月")
        }
    }
}

@Composable
private fun WeekdayHeader() {
    val weekdays = listOf("一", "二", "三", "四", "五", "六", "日")
    Row(modifier = Modifier.fillMaxWidth()) {
        weekdays.forEach { day ->
            Text(
                text = day,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DayCell(
    dayItem: DayItem,
    onClick: () -> Unit
) {
    val date = dayItem.date

    val backgroundColor = when {
        dayItem.isSelected -> SelectedBackground
        dayItem.isToday -> TodayBackground
        else -> Color.Transparent
    }
    val borderModifier = when {
        dayItem.isSelected -> Modifier.border(2.dp, SelectedBorder, MaterialTheme.shapes.small)
        dayItem.isToday -> Modifier.border(1.dp, TodayBorder, MaterialTheme.shapes.small)
        else -> Modifier
    }

    Box(
        modifier = Modifier
            .aspectRatio(0.75f)
            .padding(2.dp)
            .then(borderModifier)
            .background(backgroundColor, MaterialTheme.shapes.small)
            .clickable(enabled = date != null, onClick = onClick),
        contentAlignment = Alignment.TopCenter
    ) {
        if (date != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(2.dp)
            ) {
                Text(
                    text = date.dayOfMonth.toString(),
                    fontSize = 14.sp,
                    fontWeight = if (dayItem.isToday) FontWeight.Bold else FontWeight.Normal
                )

                dayItem.weatherRecord?.let { record ->
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = record.weatherText,
                        fontSize = 8.sp,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (record.temperatureMax != null && record.temperatureMin != null) {
                        Text(
                            text = "${record.temperatureMax.toInt()}/${record.temperatureMin.toInt()}°",
                            fontSize = 7.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                // 备注标记
                if (dayItem.hasNote) {
                    Icon(
                        imageVector = Icons.Default.Circle,
                        contentDescription = "有备注",
                        modifier = Modifier
                            .size(4.dp)
                            .align(Alignment.End),
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    }
}
