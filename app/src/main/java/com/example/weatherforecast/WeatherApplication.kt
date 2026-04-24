package com.example.weatherforecast

import android.app.Application
import com.example.weatherforecast.di.AppModule

class WeatherApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppModule.init(this)
    }
}