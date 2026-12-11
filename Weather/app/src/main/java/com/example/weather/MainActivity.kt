package com.example.weather

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.weather.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: WeatherViewModel by viewModels()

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

        // Список городов для Spinner – из кода, через ArrayAdapter
        val cityNames = cities.map { it.name }
        binding.spCity.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            cityNames
        )

        // При выборе города – сразу загружаем погоду
        binding.spCity.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.load(cities[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) { }
        }

        binding.btnRefresh.setOnClickListener {
            viewModel.load(cities[binding.spCity.selectedItemPosition])
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    binding.progress.visibility = if (state.loading) View.VISIBLE else View.GONE
                    binding.tvCurrent.text = state.current
                    binding.tvForecast.text = state.forecast
                    binding.tvForecastTitle.visibility =
                        if (state.forecast.isEmpty()) View.GONE else View.VISIBLE
                    binding.tvError.visibility = if (state.error != null) View.VISIBLE else View.GONE
                    binding.tvError.text = state.error ?: ""
                }
            }
        }
    }
}