package com.example.quiz

import androidx.lifecycle.ViewModel

// ViewModel хранит данные экрана. Она переживает поворот: Android не создаёт её заново
class QuizViewModel : ViewModel() {
    private val questions = listOf(
        Question("Какой язык мы изучаем на этом курсе?", listOf("Java", "Kotlin", "Python", "C++"), 1),
        Question("В каком файле описывают внешний вид экрана?", listOf("Kotlin- файл", "Gradle", "XML-макет", "Манифест"), 2),
        Question("Что выведет 7 / 2 в Kotlin?", listOf("3.5", "3", "4", "Ошибка"),
            1),
        Question("Какой элемент показывает длинные списки?", listOf("ScrollView",
            "Spinner", "RecyclerView", "TextView"), 2),
        Question("Что делает finish()?", listOf("Закрывает экран", "Удаляет приложение", "Сохраняет данные", "Перезапускает экран"), 0)
    )

    var currentIndex = 0
        private set // читать можно отовсюду, менять — только внутри ViewModel
    var score = 0
        private set
    var answered = false // ответили ли на текущий вопрос
        private set
    var lastAnswerCorrect = false
        private set
    val totalQuestions: Int
        get() = questions.size
    val isFinished: Boolean
        get() = currentIndex >= questions.size
    fun currentQuestion(): Question = questions[currentIndex]
    fun answer(index: Int) {
        if (answered) return // на один вопрос — один ответ
        answered = true
        lastAnswerCorrect = index == currentQuestion().correctIndex
        if (lastAnswerCorrect) score++
    }
    fun next() {
        currentIndex++
        answered = false
    }
    fun restart() {
        currentIndex = 0
        score = 0
        answered = false
    }
}