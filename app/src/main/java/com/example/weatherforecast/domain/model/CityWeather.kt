package com.example.weatherforecast.domain.model

data class CityWeather(
    val cityName: String,
    val country: String?,
    val latitude: Double,
    val longitude: Double,
    val hourlyTemperatures: List<HourlyForecast>,
    val days: List<DayForecast>
)