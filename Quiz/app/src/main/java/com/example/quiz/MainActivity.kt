package com.example.quiz

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.quiz.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    // Получаем ViewModel. При повороте экрана вернётся ТА ЖЕ самая ViewModel со всеми данными
    private val viewModel: QuizViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars =
insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right,
systemBars.bottom)
            insets
        }

        val answerButtons = listOf(binding.btnAnswer0, binding.btnAnswer1,
binding.btnAnswer2, binding.btnAnswer3)
        for (i in answerButtons.indices) {
            answerButtons[i].setOnClickListener {
                viewModel.answer(i)
                render()
            }
        }

        binding.btnNext.setOnClickListener {
            if (viewModel.isFinished) {
                viewModel.restart()
            } else {
                viewModel.next()
            }
            render()
        }

        render()
    }

    // Нарисовать экран по данным из ViewModel
    private fun render() {
        val answerButtons = listOf(binding.btnAnswer0, binding.btnAnswer1,
            binding.btnAnswer2, binding.btnAnswer3)
        if (viewModel.isFinished) {
            binding.tvProgress.text = "Викторина окончена"
            binding.tvQuestion.text = "Твой результат: ${viewModel.score} из ${viewModel.totalQuestions}"
            for (button in answerButtons) button.visibility = View.GONE
            binding.tvFeedback.text = ""
            binding.btnNext.text = getString(R.string.btn_restart)
            binding.btnNext.isEnabled = true
            return
        }
        val question = viewModel.currentQuestion()
        binding.tvProgress.text =
            "Вопрос ${viewModel.currentIndex + 1} из ${viewModel.totalQuestions} ·Очки: ${viewModel.score}"
        binding.tvQuestion.text = question.text
        for (i in answerButtons.indices) {
            answerButtons[i].visibility = View.VISIBLE
            answerButtons[i].text = question.answers[i]
            answerButtons[i].isEnabled = !viewModel.answered
        }
        if (viewModel.answered) {
            if (viewModel.lastAnswerCorrect) {
                binding.tvFeedback.text = "Верно!"
                binding.tvFeedback.setTextColor(getColor(R.color.correct))
            } else {
                val correct = question.answers[question.correctIndex]
                binding.tvFeedback.text = "Неверно. Правильно: $correct"
                binding.tvFeedback.setTextColor(getColor(R.color.wrong))
            }
        } else {
            binding.tvFeedback.text = ""
        }
        binding.btnNext.text = getString(R.string.btn_next)
        binding.btnNext.isEnabled = viewModel.answered
    }
}