package com.example.lifecycle

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.lifecycle.databinding.ActivityMainBinding

// Метка для сообщений в Logcat: по ней удобно фильтровать
private const val TAG = "Lifecycle"

// Ключ, под которым сохраняем счётчик при повороте экрана
private const val KEY_COUNT = "count"

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var count = 0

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

        // Если экран пересоздан (например, после поворота) – достаём сохранённое значение
        count = savedInstanceState?.getInt(KEY_COUNT) ?: 0
        binding.tvCount.text = count.toString()

        binding.btnClick.setOnClickListener {
            count++
            binding.tvCount.text = count.toString()
        }

        logEvent("onCreate")
    }

    override fun onStart() {
        super.onStart()
        logEvent("onStart")
    }

    override fun onResume() {
        super.onResume()
        logEvent("onResume")
    }

    override fun onPause() {
        super.onPause()
        logEvent("onPause")
    }

    override fun onStop() {
        super.onStop()
        logEvent("onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        logEvent("onDestroy")
    }

    // Вызывается перед тем, как экран будет уничтожен с возможностью восстановления
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_COUNT, count)
        logEvent("onSaveInstanceState: count = $count")
    }

    // Записать событие и в Logcat, и на экран
    private fun logEvent(event: String) {
        Log.d(TAG, event)
        binding.tvEvents.append("$event\n")
    }
}