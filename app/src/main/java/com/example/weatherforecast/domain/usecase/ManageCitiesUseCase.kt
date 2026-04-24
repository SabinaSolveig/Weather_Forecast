package com.example.weatherforecast.domain.usecase

import com.example.weatherforecast.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow

class GetSavedCitiesUseCase(private val repository: CityRepository) {
    operator fun invoke(): Flow<List<String>> = repository.savedCities
}

class SaveCityUseCase(private val repository: CityRepository) {
    suspend operator fun invoke(city: String) = repository.addCity(city)
}

class RemoveCityUseCase(private val repository: CityRepository) {
    suspend operator fun invoke(city: String) = repository.removeCity(city)
}