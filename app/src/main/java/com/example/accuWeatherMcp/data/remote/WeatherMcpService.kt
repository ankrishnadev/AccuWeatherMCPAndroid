package com.example.accuWeatherMcp.data.remote

import com.example.accuWeatherMcp.domain.model.CurrentCondition
import com.example.accuWeatherMcp.domain.model.LocationResponse
import com.example.accuWeatherMcp.domain.model.WeatherDay
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherMcpService {
    @GET("mcp/location")
    suspend fun getLocation(@Query("city") city: String): LocationResponse

    @GET("mcp/forecast")
    suspend fun getForecast(@Query("locationKey") key: String): List<WeatherDay>

    @GET("mcp/current")
    suspend fun getCurrentConditions(@Query("locationKey") key: String): CurrentCondition
}
