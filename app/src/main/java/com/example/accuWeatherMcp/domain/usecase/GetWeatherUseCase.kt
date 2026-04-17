package com.example.accuWeatherMcp.domain.usecase

import com.example.accuWeatherMcp.domain.model.CurrentCondition
import com.example.accuWeatherMcp.domain.model.LocationResponse
import com.example.accuWeatherMcp.domain.model.WeatherDay
import com.example.accuWeatherMcp.domain.repository.WeatherRepository

data class WeatherResult(
    val location: LocationResponse,
    val current: CurrentCondition,
    val forecast: List<WeatherDay>
)

class GetWeatherUseCase(
    private val repository: WeatherRepository
) {
    suspend fun execute(city: String): WeatherResult {
        val location = repository.getLocation(city)
        val current = repository.getCurrentConditions(location.locationKey)
        val forecast = repository.getForecast(location.locationKey)
        
        return WeatherResult(location, current, forecast)
    }
}
