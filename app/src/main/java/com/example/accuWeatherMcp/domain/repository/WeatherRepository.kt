package com.example.accuWeatherMcp.domain.repository

import com.example.accuWeatherMcp.domain.model.CurrentCondition
import com.example.accuWeatherMcp.domain.model.LocationResponse
import com.example.accuWeatherMcp.domain.model.WeatherDay

interface WeatherRepository {
    suspend fun getLocation(city: String): LocationResponse
    suspend fun getForecast(locationKey: String): List<WeatherDay>
    suspend fun getCurrentConditions(locationKey: String): CurrentCondition
}
