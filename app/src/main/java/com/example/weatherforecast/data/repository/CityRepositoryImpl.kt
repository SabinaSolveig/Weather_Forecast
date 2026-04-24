package com.example.weatherforecast.data.repository

import android.content.Context
import com.example.weatherforecast.data.local.CityStorage
import com.example.weatherforecast.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow

class CityRepositoryImpl(context: Context) : CityRepository {
    private val storage = CityStorage(context)

    override val savedCities: Flow<List<String>> = storage.savedCities
    override suspend fun addCity(city: String) = storage.addCity(city)
    override suspend fun removeCity(city: String) = storage.removeCity(city)
}