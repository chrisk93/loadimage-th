package com.thomas.data.remote

import com.thomas.data.WeatherRepository
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

class WeatherApiTest {

    private lateinit var server: MockWebServer
    private lateinit var api: WeatherApi

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        api = WeatherApi.create(server.url("/").toString())
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun getForecast_requestsExactSpecUrl() = runTest {
        server.enqueue(MockResponse().setBody(SAMPLE_RESPONSE))

        api.getForecast()

        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals(
            "/v1/forecast?latitude=4.7110&longitude=-74.0721&current_weather=true" +
                "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max" +
                "&timezone=America%2FBogota",
            request.path
        )
    }

    @Test
    fun getCurrentTemperature_parsesTemperatureIgnoringOtherFields() = runTest {
        server.enqueue(MockResponse().setBody(SAMPLE_RESPONSE))

        val temperature = WeatherRepository(api).getCurrentTemperature()

        assertEquals(13.9, temperature, 0.0)
    }

    @Test
    fun getForecast_serverError_throwsHttpException() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        try {
            api.getForecast()
            fail("Expected HttpException")
        } catch (e: HttpException) {
            assertEquals(500, e.code())
        }
    }

    @Test
    fun getForecast_missingCurrentWeather_throwsSerializationException() = runTest {
        server.enqueue(MockResponse().setBody("""{"latitude":4.7,"longitude":-74.0}"""))

        try {
            api.getForecast()
            fail("Expected SerializationException")
        } catch (e: SerializationException) {
            // expected
        }
    }

    private companion object {
        const val SAMPLE_RESPONSE = """
            {
              "latitude": 4.7,
              "longitude": -74.07,
              "generationtime_ms": 0.05,
              "utc_offset_seconds": -18000,
              "timezone": "America/Bogota",
              "timezone_abbreviation": "GMT-5",
              "elevation": 2582.0,
              "current_weather_units": {
                "time": "iso8601",
                "interval": "seconds",
                "temperature": "°C",
                "windspeed": "km/h",
                "winddirection": "°",
                "is_day": "",
                "weathercode": "wmo code"
              },
              "current_weather": {
                "time": "2026-12-15T10:00",
                "interval": 900,
                "temperature": 13.9,
                "windspeed": 5.2,
                "winddirection": 120,
                "is_day": 1,
                "weathercode": 3
              },
              "daily_units": {
                "time": "iso8601",
                "temperature_2m_max": "°C",
                "temperature_2m_min": "°C",
                "precipitation_probability_max": "%"
              },
              "daily": {
                "time": ["2026-12-15", "2026-12-16"],
                "temperature_2m_max": [19.1, 18.7],
                "temperature_2m_min": [8.4, 8.9],
                "precipitation_probability_max": [65, 40]
              }
            }
        """
    }
}
