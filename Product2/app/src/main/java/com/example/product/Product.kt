package com.example.product

// Товар: data class хранит данные и сам умеет сравнивать, копировать и печатать себя
data class Product(
    val name: String,
    val price: Int, // цена в рублях
    val rating: Double, // оценка от 0 до 5
    val inStock: Boolean, // есть ли на складе
    val emoji: String // картинка-эмодзи
)
