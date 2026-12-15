package com.thomas.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

interface WeatherApi {

    @GET("v1/forecast?latitude=4.7110&longitude=-74.0721&current_weather=true&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max&timezone=America%2FBogota")
    suspend fun getForecast(): WeatherResponse

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"

        private val json = Json { ignoreUnknownKeys = true }

        fun create(baseUrl: String = BASE_URL): WeatherApi =
            Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(WeatherApi::class.java)
    }
}
