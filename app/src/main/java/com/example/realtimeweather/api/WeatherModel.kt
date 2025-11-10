package com.example.realtimeweather.api

data class WeatherModel(
    val name: String,
    val main: Main,
    val weather: List<Weather>,
    val wind: Wind,
    val sys: Sys,
    val dt: Long
)
data class Main(
    val temp: Double,
    val humidity: Int,
    val pressure: Int,
    val feels_like: Double,
    val temp_min: Double,
    val temp_max: Double
)
data class Weather(
    val main: String,
    val description: String,
    val icon: String
)

data class Wind(
    val speed: Double
)

data class Sys(
    val country: String,
    val sunrise: Long,
    val sunset: Long
)
