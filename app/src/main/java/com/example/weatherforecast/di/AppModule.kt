package com.example.weatherforecast.di

import android.app.Application
import com.example.weatherforecast.data.local.CityStorage
import com.example.weatherforecast.data.repository.CityRepositoryImpl
import com.example.weatherforecast.data.repository.WeatherRepositoryImpl
import com.example.weatherforecast.domain.repository.CityRepository
import com.example.weatherforecast.domain.repository.WeatherRepository
import com.example.weatherforecast.domain.usecase.*

object AppModule {

    private var application: Application? = null

    fun init(app: Application) {
        application = app
    }

    private fun getApplication(): Application {
        return application ?: throw IllegalStateException("AppModule не инициализирован. Вызови AppModule.init() в Application.onCreate()")
    }

    fun provideWeatherRepository(): WeatherRepository {
        return WeatherRepositoryImpl(getApplication().applicationContext)
    }

    fun provideCityRepository(): CityRepository {
        return CityRepositoryImpl(getApplication().applicationContext)
    }

    fun provideCityStorage(): CityStorage {
        return CityStorage(getApplication().applicationContext)
    }

    fun provideGetWeatherUseCase(): GetWeatherUseCase {
        return GetWeatherUseCase(provideWeatherRepository())
    }

    fun provideGetSavedCitiesUseCase(): GetSavedCitiesUseCase {
        return GetSavedCitiesUseCase(provideCityRepository())
    }

    fun provideSaveCityUseCase(): SaveCityUseCase {
        return SaveCityUseCase(provideCityRepository())
    }

    fun provideRemoveCityUseCase(): RemoveCityUseCase {
        return RemoveCityUseCase(provideCityRepository())
    }
}