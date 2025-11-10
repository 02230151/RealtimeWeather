package com.example.realtimeweather.api


import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {
    @GET("data/2.5/weather")
    suspend fun getWeather(
        @Query("appid") apiKey: String,
        @Query("q") city : String,
        @Query("units") units: String = "metric"

    ):Response<WeatherModel>
    @GET("data/2.5/weather")
    suspend fun getWeatherByCoordinates(
        @Query("lat") lat: Double,                   // e.g., 26.857
        @Query("lon") lon: Double,                   // e.g., 89.387
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): Response<WeatherModel>
}