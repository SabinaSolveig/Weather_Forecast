package com.example.weatherforecast.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "cities")

class CityStorage(private val context: Context) {

    companion object {
        private val CITIES_KEY = stringSetPreferencesKey("saved_cities")
        const val MAX_CITIES = 3
    }

    val savedCities: Flow<List<String>> = context.dataStore.data.map { preferences ->
        preferences[CITIES_KEY]?.toList() ?: emptyList()
    }

    suspend fun addCity(city: String) {
        context.dataStore.edit { preferences ->
            val currentCities = preferences[CITIES_KEY]?.toMutableList() ?: mutableListOf()

            currentCities.remove(city)

            currentCities.add(0, city)

            if (currentCities.size > MAX_CITIES) {
                currentCities.removeAt(currentCities.lastIndex)
            }

            preferences[CITIES_KEY] = currentCities.toSet()
        }
    }

    suspend fun removeCity(city: String) {
        context.dataStore.edit { preferences ->
            val currentCities = preferences[CITIES_KEY]?.toMutableList() ?: mutableListOf()
            currentCities.remove(city)
            preferences[CITIES_KEY] = currentCities.toSet()
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { preferences ->
            preferences.remove(CITIES_KEY)
        }
    }
}