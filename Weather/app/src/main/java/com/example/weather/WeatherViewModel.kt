package com.example.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class WeatherUiState(
    val loading: Boolean = false,
    val current: String = "",
    val forecast: String = "",
    val error: String? = null
)

class WeatherViewModel : ViewModel() {

    private val _state = MutableStateFlow(WeatherUiState())
    val state: StateFlow<WeatherUiState> = _state

    fun load(city: City) {
        viewModelScope.launch {
            _state.value = WeatherUiState(loading = true)
            try {
                val response = RetrofitClient.api.getForecast(city.latitude,
city.longitude)
                _state.value = WeatherUiState(
                    current = formatCurrent(city, response.current),
                    forecast = formatForecast(response.daily)
                )
            } catch (e: Exception) {
                _state.value = WeatherUiState(error = "Не удалось загрузить погоду.\nПроверь интернет и попробуй ещё раз.")
            }
        }
    }

    private fun formatCurrent(city: City, current: CurrentWeather): String {
        return "${city.name}\n" +
                "${current.temperature.toInt()}°C\n" +
                "${weatherDescription(current.weatherCode)}\n" +
                "Ветер ${current.windSpeed} км/ч"
    }

    private fun formatForecast(daily: DailyWeather): String {
        var result = ""
        for (i in daily.time.indices) {
            val date = daily.time[i].substring(5) // «2026-10-31» → «10-31»
            val min = daily.minTemperatures[i].toInt()
            val max = daily.maxTemperatures[i].toInt()
            result += "$date $min…$max°C ${weatherDescription(daily.weatherCodes[i])}\n"
        }
        return result
    }
}