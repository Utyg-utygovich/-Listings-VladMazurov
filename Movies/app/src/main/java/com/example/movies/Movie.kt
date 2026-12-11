package com.example.movies

data class Movie(
    val id: Int,
    val title: String,
    val year: Int,
    val genre: String,
    val rating: Double,
    val description: String,
    val emoji: String
)
