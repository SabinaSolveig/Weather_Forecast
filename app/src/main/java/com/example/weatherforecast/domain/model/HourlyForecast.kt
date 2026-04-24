package com.example.weatherforecast.domain.model

data class HourlyForecast(
    val time: String,
    val temperature: Double,
    val weatherCode: Int = 0,
    val humidity: Int = 0,
    val apparentTemperature: Double = 0.0,
    val windSpeed: Double = 0.0,
    val pressure: Double = 0.0
)