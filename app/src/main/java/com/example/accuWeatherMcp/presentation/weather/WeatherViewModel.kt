package com.example.accuWeatherMcp.presentation.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.accuWeatherMcp.domain.model.CurrentCondition
import com.example.accuWeatherMcp.domain.model.WeatherDay
import com.example.accuWeatherMcp.domain.usecase.GetWeatherUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val cityName: String = "",
    val country: String = "",
    val current: CurrentCondition? = null,
    val forecast: List<WeatherDay> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class WeatherViewModel(
    private val getWeatherUseCase: GetWeatherUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun fetchWeather(city: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = getWeatherUseCase.execute(city)
                _uiState.update {
                    it.copy(
                        cityName = result.location.cityName,
                        country = result.location.country,
                        current = result.current,
                        forecast = result.forecast,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Unknown Error") }
            }
        }
    }
}
