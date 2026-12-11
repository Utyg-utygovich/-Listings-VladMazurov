package com.example.weather

data class City(val name: String, val latitude: Double, val longitude: Double)

val cities = listOf(
    City("Москва", 55.75, 37.62),
    City("Санкт-Петербург", 59.94, 30.31),
    City("Казань", 55.79, 49.12),
    City("Новосибирск", 55.03, 82.92),
    City("Сочи", 43.60, 39.73)
)

