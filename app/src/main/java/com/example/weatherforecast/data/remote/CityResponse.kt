package com.example.weatherforecast.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CityResponse(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    val population: Int? = null,
    @SerialName("is_capital") val isCapital: Boolean? = null
)