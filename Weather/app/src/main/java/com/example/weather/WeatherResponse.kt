package com.example.weather

import com.google.gson.annotations.SerializedName

// Классы повторяют структуру JSON-ответа сервера.
// @SerializedName – как поле называется в JSON, если имя в Kotlin другое
data class WeatherResponse(
    val current: CurrentWeather,
    val daily: DailyWeather
)

data class CurrentWeather(
    @SerializedName("temperature_2m") val temperature: Double,
    @SerializedName("wind_speed_10m") val windSpeed: Double,
    @SerializedName("weather_code") val weatherCode: Int
)

data class DailyWeather(
    val time: List<String>,
    @SerializedName("temperature_2m_max") val maxTemperatures: List<Double>,
    @SerializedName("temperature_2m_min") val minTemperatures: List<Double>,
    @SerializedName("weather_code") val weatherCodes: List<Int>
)