package com.example.accuWeatherMcp.data.repository
import com.example.accuWeatherMcp.data.remote.WeatherMcpService
import com.example.accuWeatherMcp.domain.model.CurrentCondition
import com.example.accuWeatherMcp.domain.model.LocationResponse
import com.example.accuWeatherMcp.domain.model.WeatherDay
import com.example.accuWeatherMcp.domain.repository.WeatherRepository

class WeatherRepositoryImpl(
    private val api: WeatherMcpService
) : WeatherRepository {
    override suspend fun getLocation(city: String): LocationResponse {
        return api.getLocation(city)
    }

    override suspend fun getForecast(locationKey: String): List<WeatherDay> {
        return api.getForecast(locationKey)
    }

    override suspend fun getCurrentConditions(locationKey: String): CurrentCondition {
        return api.getCurrentConditions(locationKey)
    }
}
