package com.example.weathercalendar.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.weathercalendar.domain.model.WeatherRecord
import com.example.weathercalendar.domain.usecase.GetMonthlyWeatherUseCase
import com.example.weathercalendar.domain.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

data class CalendarUiState(
    val yearMonth: YearMonth = YearMonth.now(),
    val days: List<DayItem> = emptyList(),
    val selectedDate: LocalDate? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class DayItem(
    val date: LocalDate?,
    val isToday: Boolean = false,
    val isSelected: Boolean = false,
    val weatherRecord: WeatherRecord? = null
) {
    val hasNote: Boolean get() = !weatherRecord?.userNote.isNullOrBlank()
}

class CalendarViewModel(
    private val getMonthlyWeatherUseCase: GetMonthlyWeatherUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        loadMonth(YearMonth.now())
    }

    fun previousMonth() {
        val current = _uiState.value.yearMonth
        loadMonth(current.minusMonths(1))
    }

    fun nextMonth() {
        val current = _uiState.value.yearMonth
        loadMonth(current.plusMonths(1))
    }

    fun selectDate(date: LocalDate) {
        val currentState = _uiState.value
        val updatedDays = currentState.days.map { dayItem ->
            dayItem.copy(isSelected = dayItem.date == date)
        }
        _uiState.value = currentState.copy(
            days = updatedDays,
            selectedDate = date
        )
    }

    private fun loadMonth(yearMonth: YearMonth) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val today = LocalDate.now()
            val firstDayOfMonth = yearMonth.atDay(1)
            val daysInMonth = yearMonth.lengthOfMonth()

            // 周一起始：Monday=0, Sunday=6
            val dayOfWeek = (firstDayOfMonth.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7

            // 从本地数据库获取月度数据
            val weatherMap = mutableMapOf<String, WeatherRecord>()
            when (val result = getMonthlyWeatherUseCase(yearMonth.year, yearMonth.monthValue)) {
                is Result.Success -> {
                    result.data.forEach { record ->
                        weatherMap[record.date] = record
                    }
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(error = result.message)
                }
            }

            val selectedDate = _uiState.value.selectedDate
            val days = mutableListOf<DayItem>()

            // 前置空白占位
            repeat(dayOfWeek) {
                days.add(DayItem(date = null))
            }

            // 填充日期
            for (day in 1..daysInMonth) {
                val date = yearMonth.atDay(day)
                days.add(
                    DayItem(
                        date = date,
                        isToday = date == today,
                        isSelected = date == selectedDate,
                        weatherRecord = weatherMap[date.toString()]
                    )
                )
            }

            _uiState.value = CalendarUiState(
                yearMonth = yearMonth,
                days = days,
                selectedDate = selectedDate,
                isLoading = false
            )
        }
    }

    class Factory(
        private val getMonthlyWeatherUseCase: GetMonthlyWeatherUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalendarViewModel(getMonthlyWeatherUseCase) as T
        }
    }
}
