package com.example.passwords

import java.security.SecureRandom
object PasswordGenerator {
    // Без похожих символов: нет l, I, O, 0, 1
    private const val LETTERS =
        "abcdefghijkmnopqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ"
    private const val DIGITS = "23456789"
    private const val SYMBOLS = "!@#%^&*-_=+?"
    // SecureRandom — «настоящая» случайность, которую нельзя угадать
    private val random = SecureRandom()
    fun generate(length: Int, digits: Boolean, symbols: Boolean): String {
        var chars = LETTERS
        if (digits) chars += DIGITS
        if (symbols) chars += SYMBOLS
        return buildString {
            repeat(length) {
                append(chars[random.nextInt(chars.length)])
            }
        }
    }

    fun strength(password: String): Int {
        var score = 0
        if (password.length >= 8) score++
        if (password.length >= 12) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { it.isUpperCase() } && password.any
            { it.isLowerCase() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        return when (score) {
            in 0..2 -> 0
            3, 4 -> 1
            else -> 2
        }
    }
}