package com.fabiancg.bottomappbar.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class CurrentWeather(@SerializedName("temperature_2m") val temperature: Double)
data class WeatherResponse(val current: CurrentWeather)

interface WeatherApi {
    @GET("v1/forecast?latitude=-33.59&longitude=-70.70&current=temperature_2m")
    suspend fun getCurrent(): WeatherResponse
}

object WeatherClient {
    val api: WeatherApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }
}