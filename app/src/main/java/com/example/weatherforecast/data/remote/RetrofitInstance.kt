package com.example.weatherforecast.data.remote

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

object RetrofitInstance {

    private const val API_NINJAS_KEY = "4i9vVcq4MJQodQAZEYcz2QWElqa3SU7M44zKbEgM"

    private const val NINJAS_BASE_URL = "https://api.api-ninjas.com/"
    private const val WEATHER_BASE_URL = "https://api.open-meteo.com/"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val ninjasInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("X-Api-Key", API_NINJAS_KEY)
            .build()
        chain.proceed(request)
    }

    private val ninjasOkHttpClient = OkHttpClient.Builder()
        .addInterceptor(ninjasInterceptor)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val weatherOkHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val ninjasRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl(NINJAS_BASE_URL)
        .client(ninjasOkHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val weatherRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl(WEATHER_BASE_URL)
        .client(weatherOkHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val cityService: CityService by lazy {
        ninjasRetrofit.create(CityService::class.java)
    }

    val weatherService: WeatherService by lazy {
        weatherRetrofit.create(WeatherService::class.java)
    }
}