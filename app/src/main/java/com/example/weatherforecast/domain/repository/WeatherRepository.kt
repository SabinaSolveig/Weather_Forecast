package com.example.weatherforecast.domain.repository

import com.example.weatherforecast.domain.model.CityWeather

interface WeatherRepository {
    suspend fun getWeatherForCity(cityName: String): Result<CityWeather>
}