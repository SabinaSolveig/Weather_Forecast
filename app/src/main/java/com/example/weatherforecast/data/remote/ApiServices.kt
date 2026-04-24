package com.example.weatherforecast.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface CityService {
    @GET("v1/city")
    suspend fun getCityCoordinates(
        @Query("name") cityName: String
    ): List<CityResponse>
}

interface WeatherService {
    @GET("v1/forecast")
    suspend fun getWeatherForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("hourly") hourlyParams: String = "temperature_2m,weather_code,relative_humidity_2m,apparent_temperature,wind_speed_10m,pressure_msl",
        @Query("daily") dailyParams: String = "temperature_2m_max,temperature_2m_min,weather_code",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7
    ): WeatherResponse
}