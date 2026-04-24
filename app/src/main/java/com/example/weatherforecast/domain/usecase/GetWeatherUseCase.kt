package com.example.weatherforecast.domain.usecase

import com.example.weatherforecast.domain.model.CityWeather
import com.example.weatherforecast.domain.repository.WeatherRepository

class GetWeatherUseCase(private val repository: WeatherRepository) {
    suspend operator fun invoke(cityName: String): Result<CityWeather> {
        return repository.getWeatherForCity(cityName)
    }
}