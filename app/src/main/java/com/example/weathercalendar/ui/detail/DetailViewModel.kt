package com.example.weathercalendar.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.weathercalendar.domain.model.WeatherRecord
import com.example.weathercalendar.domain.repository.Result
import com.example.weathercalendar.domain.usecase.GetWeatherByDateUseCase
import com.example.weathercalendar.domain.usecase.RefreshWeatherUseCase
import com.example.weathercalendar.domain.usecase.SaveWeatherNoteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailUiState(
    val date: String = "",
    val weatherRecord: WeatherRecord? = null,
    val note: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false
)

class DetailViewModel(
    private val getWeatherByDateUseCase: GetWeatherByDateUseCase,
    private val refreshWeatherUseCase: RefreshWeatherUseCase,
    private val saveWeatherNoteUseCase: SaveWeatherNoteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun loadWeather(date: String) {
        viewModelScope.launch {
            _uiState.value = DetailUiState(date = date, isLoading = true)

            when (val result = getWeatherByDateUseCase(date)) {
                is Result.Success -> {
                    _uiState.value = DetailUiState(
                        date = date,
                        weatherRecord = result.data,
                        note = result.data.userNote ?: "",
                        isLoading = false
                    )
                }
                is Result.Error -> {
                    _uiState.value = DetailUiState(
                        date = date,
                        isLoading = false,
                        error = "天气数据获取失败，请检查网络。${result.message}"
                    )
                }
            }
        }
    }

    fun refreshWeather() {
        val currentState = _uiState.value
        val date = currentState.date
        if (date.isEmpty()) return

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true, error = null)

            when (val result = refreshWeatherUseCase(date)) {
                is Result.Success -> {
                    // 刷新后保留用户备注
                    val currentNote = currentState.note
                    _uiState.value = DetailUiState(
                        date = date,
                        weatherRecord = result.data,
                        note = currentNote.ifEmpty { result.data.userNote ?: "" },
                        isLoading = false
                    )
                }
                is Result.Error -> {
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        error = "刷新天气失败，请检查网络。${result.message}"
                    )
                }
            }
        }
    }

    fun updateNote(note: String) {
        _uiState.value = _uiState.value.copy(note = note, saveSuccess = false)
    }

    fun saveNote() {
        val currentState = _uiState.value
        val date = currentState.date
        if (date.isEmpty()) return

        viewModelScope.launch {
            _uiState.value = currentState.copy(isSaving = true, saveSuccess = false)

            when (val result = saveWeatherNoteUseCase(date, currentState.note)) {
                is Result.Success -> {
                    _uiState.value = currentState.copy(
                        isSaving = false,
                        saveSuccess = true,
                        weatherRecord = currentState.weatherRecord?.copy(userNote = currentState.note)
                    )
                }
                is Result.Error -> {
                    _uiState.value = currentState.copy(
                        isSaving = false,
                        error = "保存备注失败: ${result.message}"
                    )
                }
            }
        }
    }

    class Factory(
        private val getWeatherByDateUseCase: GetWeatherByDateUseCase,
        private val refreshWeatherUseCase: RefreshWeatherUseCase,
        private val saveWeatherNoteUseCase: SaveWeatherNoteUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DetailViewModel(
                getWeatherByDateUseCase,
                refreshWeatherUseCase,
                saveWeatherNoteUseCase
            ) as T
        }
    }
}
