package com.example.weatherforecast.domain.repository

import kotlinx.coroutines.flow.Flow

interface CityRepository {
    val savedCities: Flow<List<String>>
    suspend fun addCity(city: String)
    suspend fun removeCity(city: String)
}