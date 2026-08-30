package com.example.weatherapllication

data class WeatherResponse(
    val name: String,
    val main: MainWeather,
    val weather: List<WeatherDescription>,
    val wind: Wind
)

data class MainWeather(
    val temp: Double,
    val humidity: Int
)

data class WeatherDescription(
    val main: String,
    val description: String
)

data class Wind(
    val speed: Double
)