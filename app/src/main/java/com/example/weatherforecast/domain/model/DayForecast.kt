package com.example.weatherforecast.domain.model

data class DayForecast(
    val date: String,
    val maxTemp: Double,
    val minTemp: Double,
    val weatherDescription: String,
    val weatherCode: Int,
    val hourlyData: List<HourlyForecast>
)