package com.example.weatherforecast.data.repository

import android.content.Context
import com.example.weatherforecast.R
import com.example.weatherforecast.data.remote.RetrofitInstance
import com.example.weatherforecast.domain.model.CityWeather
import com.example.weatherforecast.domain.model.DayForecast
import com.example.weatherforecast.domain.model.HourlyForecast
import com.example.weatherforecast.domain.repository.WeatherRepository

class WeatherRepositoryImpl(val context: Context) : WeatherRepository {

    val cityService = RetrofitInstance.cityService
    val weatherService = RetrofitInstance.weatherService

    override suspend fun getWeatherForCity(cityName: String): Result<CityWeather> {
        return try {
            val cities = cityService.getCityCoordinates(cityName)

            if (cities.isEmpty()) {
                val errorMsg = context.getString(R.string.city_not_found, cityName)
                return Result.failure(Exception(errorMsg))
            }

            val city = cities.first()
            val lat = city.latitude
            val lon = city.longitude

            val weatherData = weatherService.getWeatherForecast(
                latitude = lat,
                longitude = lon,
                hourlyParams = "temperature_2m,weather_code,relative_humidity_2m,apparent_temperature,wind_speed_10m,pressure_msl",
                dailyParams = "temperature_2m_max,temperature_2m_min,weather_code",
                forecastDays = 7
            )

            val hourlyByDay = linkedMapOf<String, MutableList<HourlyForecast>>()
            val allHourly = mutableListOf<HourlyForecast>()

            weatherData.hourly?.let { hourly ->
                hourly.time.forEachIndexed { index, timeStr ->
                    val date = timeStr.substring(0, 10)

                    val temp = hourly.temperature2m.getOrElse(index) { 0.0 }
                    val code = if (hourly.weatherCode != null && index < hourly.weatherCode.size) {
                        hourly.weatherCode[index]
                    } else {
                        0
                    }
                    val humidity = hourly.relativeHumidity2m?.getOrElse(index) { 0 } ?: 0
                    val apparentTemp = hourly.apparentTemperature?.getOrElse(index) { temp } ?: temp
                    val windSpeed = hourly.windSpeed10m?.getOrElse(index) { 0.0 } ?: 0.0
                    val pressure = hourly.pressureMsl?.getOrElse(index) { 0.0 } ?: 0.0

                    val hourForecast = HourlyForecast(
                        time = timeStr,
                        temperature = temp,
                        weatherCode = code,
                        humidity = humidity,
                        apparentTemperature = apparentTemp,
                        windSpeed = windSpeed,
                        pressure = pressure
                    )

                    allHourly.add(hourForecast)
                    hourlyByDay.getOrPut(date) { mutableListOf() }.add(hourForecast)
                }
            }

            val dailyForecast = weatherData.daily?.let { daily ->
                daily.time.indices.map { i ->
                    val date = daily.time[i]
                    val hourlyDataForDay = hourlyByDay[date] ?: emptyList()

                    DayForecast(
                        date = date,
                        maxTemp = daily.temperature2mMax.getOrElse(i) { 0.0 },
                        minTemp = daily.temperature2mMin.getOrElse(i) { 0.0 },
                        weatherDescription = mapWeatherCode(daily.weatherCode.getOrElse(i) { 0 }),
                        weatherCode = daily.weatherCode.getOrElse(i) { 0 },
                        hourlyData = hourlyDataForDay
                    )
                }
            } ?: emptyList()

            val cityWeather = CityWeather(
                cityName = city.name,
                country = city.country,
                latitude = lat,
                longitude = lon,
                hourlyTemperatures = allHourly,
                days = dailyForecast
            )

            Result.success(cityWeather)

        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    private fun mapWeatherCode(code: Int): String {
        return when (code) {
            0 -> context.getString(R.string.weather_clear)
            1, 2, 3 -> context.getString(R.string.weather_partly_cloudy)
            45, 48 -> context.getString(R.string.weather_fog)
            51, 53, 55 -> context.getString(R.string.weather_drizzle)
            56, 57 -> context.getString(R.string.weather_freezing_drizzle)
            61, 63, 65 -> context.getString(R.string.weather_rain)
            66, 67 -> context.getString(R.string.weather_freezing_rain)
            71, 73, 75 -> context.getString(R.string.weather_snow)
            77 -> context.getString(R.string.weather_snow_grains)
            80, 81, 82 -> context.getString(R.string.weather_showers)
            85, 86 -> context.getString(R.string.weather_snowfall)
            95 -> context.getString(R.string.weather_thunderstorm)
            96, 99 -> context.getString(R.string.weather_thunderstorm_hail)
            else -> context.getString(R.string.weather_unknown, code)
        }
    }
}