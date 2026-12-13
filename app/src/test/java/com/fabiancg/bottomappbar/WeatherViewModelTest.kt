package com.fabiancg.bottomappbar

import com.fabiancg.bottomappbar.data.CurrentWeather
import com.fabiancg.bottomappbar.data.WeatherApi
import com.fabiancg.bottomappbar.data.WeatherResponse
import com.fabiancg.bottomappbar.ui.WeatherViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    @Before
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun muestra_la_temperatura() {
        val api = object : WeatherApi {
            override suspend fun getCurrent() = WeatherResponse(CurrentWeather(18.5))
        }
        assertEquals("San Bernardo: 18.5 °C", WeatherViewModel(api).text.value)
    }

    @Test
    fun avisa_si_la_api_falla() {
        val api = object : WeatherApi {
            override suspend fun getCurrent(): WeatherResponse = throw RuntimeException("sin red")
        }
        assertEquals("Clima no disponible", WeatherViewModel(api).text.value)
    }
}