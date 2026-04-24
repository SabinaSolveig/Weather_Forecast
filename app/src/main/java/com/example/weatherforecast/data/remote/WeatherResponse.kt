package com.example.weatherforecast.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    @SerialName("generationtime_ms") val generationTimeMs: Double,
    @SerialName("utc_offset_seconds") val utcOffsetSeconds: Int,
    val timezone: String,
    @SerialName("timezone_abbreviation") val timezoneAbbreviation: String,
    val elevation: Double,
    @SerialName("hourly_units") val hourlyUnits: HourlyUnits? = null,
    val hourly: HourlyData? = null,
    @SerialName("daily_units") val dailyUnits: DailyUnits? = null,
    val daily: DailyData? = null
)

@Serializable
data class HourlyUnits(
    val time: String? = null,
    @SerialName("temperature_2m") val temperature2m: String? = null,
    @SerialName("weather_code") val weatherCode: String? = null,
    @SerialName("relative_humidity_2m") val relativeHumidity2m: String? = null,
    @SerialName("apparent_temperature") val apparentTemperature: String? = null,
    @SerialName("wind_speed_10m") val windSpeed10m: String? = null,
    @SerialName("pressure_msl") val pressureMsl: String? = null
)

@Serializable
data class HourlyData(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m") val temperature2m: List<Double> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int>? = null,
    @SerialName("relative_humidity_2m") val relativeHumidity2m: List<Int>? = null,
    @SerialName("apparent_temperature") val apparentTemperature: List<Double>? = null,
    @SerialName("wind_speed_10m") val windSpeed10m: List<Double>? = null,
    @SerialName("pressure_msl") val pressureMsl: List<Double>? = null
)

@Serializable
data class DailyUnits(
    val time: String? = null,
    @SerialName("temperature_2m_max") val temperature2mMax: String? = null,
    @SerialName("temperature_2m_min") val temperature2mMin: String? = null,
    @SerialName("weather_code") val weatherCode: String? = null
)

@Serializable
data class DailyData(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m_max") val temperature2mMax: List<Double> = emptyList(),
    @SerialName("temperature_2m_min") val temperature2mMin: List<Double> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int> = emptyList()
)