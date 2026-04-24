package com.example.weatherforecast.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.weatherforecast.di.AppModule
import com.example.weatherforecast.domain.model.CityWeather
import com.example.weatherforecast.domain.model.DayForecast
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val cityWeather: CityWeather) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val getWeatherUseCase = AppModule.provideGetWeatherUseCase()
    private val getSavedCitiesUseCase = AppModule.provideGetSavedCitiesUseCase()
    private val saveCityUseCase = AppModule.provideSaveCityUseCase()
    private val removeCityUseCase = AppModule.provideRemoveCityUseCase()

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    val savedCities: StateFlow<List<String>> = getSavedCitiesUseCase()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val currentCityWeather: StateFlow<CityWeather?> = _uiState.map { state ->
        (state as? WeatherUiState.Success)?.cityWeather
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    fun fetchWeather(cityName: String) {
        if (cityName.isBlank()) return
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            getWeatherUseCase(cityName)
                .onSuccess { cityWeather ->
                    saveCityUseCase(cityName)
                    _uiState.value = WeatherUiState.Success(cityWeather)
                }
                .onFailure { throwable ->
                    _uiState.value = WeatherUiState.Error(
                        throwable.message ?: "Неизвестная ошибка"
                    )
                }
        }
    }

    fun loadSavedCity(cityName: String) = fetchWeather(cityName)

    fun removeCity(cityName: String) {
        viewModelScope.launch { removeCityUseCase(cityName) }
    }

    fun getDayByDate(date: String): DayForecast? {
        return (currentCityWeather.value)?.days?.find { it.date == date }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
                return WeatherViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}