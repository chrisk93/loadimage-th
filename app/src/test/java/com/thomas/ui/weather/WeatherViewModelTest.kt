package com.thomas.ui.weather

import com.thomas.data.WeatherRepository
import com.thomas.data.remote.CurrentWeather
import com.thomas.data.remote.WeatherApi
import com.thomas.data.remote.WeatherResponse
import com.thomas.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeWeatherApi(private val responses: MutableList<() -> WeatherResponse>) : WeatherApi {
        override suspend fun getForecast(): WeatherResponse = responses.removeAt(0).invoke()
    }

    private fun viewModelWith(vararg responses: () -> WeatherResponse) =
        WeatherViewModel(WeatherRepository(FakeWeatherApi(responses.toMutableList())))

    private val success = { WeatherResponse(CurrentWeather(temperature = 13.9)) }

    @Test
    fun init_success_goesFromLoadingToSuccess() = runTest {
        val viewModel = viewModelWith(success)

        assertEquals(WeatherUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()
        assertEquals(WeatherUiState.Success(13.9), viewModel.uiState.value)
    }

    @Test
    fun init_serializationException_goesToError() = runTest {
        val viewModel = viewModelWith({ throw SerializationException("JSON inválido") })

        advanceUntilIdle()

        assertEquals(WeatherUiState.Error("JSON inválido"), viewModel.uiState.value)
    }

}
