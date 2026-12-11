package com.example.stopwatch

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.stopwatch.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: StopwatchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Подписываемся на данные: при каждом изменении экран обновится сам
        viewModel.time.observe(this) { millis ->
            binding.tvTime.text = formatTime(millis)
        }

        viewModel.running.observe(this) { isRunning ->
            binding.btnStartPause.text = getString(if (isRunning) R.string.btn_pause else R.string.btn_start)
            binding.btnLap.isEnabled = isRunning
        }

        viewModel.laps.observe(this) { laps ->
            // Последний круг – сверху
            binding.tvLaps.text = laps.reversed().joinToString("\n")
        }

        // Кнопки только сообщают ViewModel, что произошло
        binding.btnStartPause.setOnClickListener {
            if (viewModel.running.value == true) viewModel.pause() else viewModel.start()
        }

        binding.btnLap.setOnClickListener { viewModel.lap() }
        binding.btnReset.setOnClickListener { viewModel.reset() }
    }
}