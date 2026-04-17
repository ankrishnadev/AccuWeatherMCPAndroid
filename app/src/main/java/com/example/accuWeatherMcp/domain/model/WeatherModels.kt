package com.example.accuWeatherMcp.domain.model

data class LocationResponse(
    val locationKey: String,
    val cityName: String,
    val country: String
)

data class WeatherDay(
    val Date: String,
    val Temperature: Temperature,
    val Day: DayCondition,
    val Night: NightCondition,
    val AirAndPollen: List<AirAndPollen>?
)

data class Temperature(
    val Maximum: TempValue,
    val Minimum: TempValue
)

data class TempValue(
    val Value: Float,
    val Unit: String
)

data class DayCondition(
    val Icon: Int,
    val IconPhrase: String,
    val PrecipitationProbability: Int?
)

data class NightCondition(
    val Icon: Int,
    val IconPhrase: String,
    val PrecipitationProbability: Int?
)

data class AirAndPollen(
    val Name: String,
    val Value: Int,
    val Category: String
)

data class CurrentCondition(
    val WeatherText: String,
    val WeatherIcon: Int,
    val Temperature: CurrentTemp,
    val RelativeHumidity: Int?,
    val Wind: Wind?
)

data class CurrentTemp(val Metric: TempValue)

data class Wind(val Speed: WindSpeed)
data class WindSpeed(val Metric: TempValue)
