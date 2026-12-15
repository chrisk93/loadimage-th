package com.thomas.data

import com.thomas.data.remote.WeatherApi

class WeatherRepository(private val api: WeatherApi) {

    suspend fun getCurrentTemperature(): Double = api.getForecast().currentWeather.temperature
}
