package com.example.weatherapllication

data class WeatherModel(
    val id: Int = 0,
    val location: String,
    val temperature: String,
    val condition: String,
    val humidity: String,
    val windSpeed: String
)