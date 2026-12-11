package com.example.settings
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.settings.databinding.ActivityMainBinding
// Ключи настроек — по ним значения сохраняются и читаются
private const val PREFS_NAME = "settings"
private const val KEY_NAME = "name"
private const val KEY_TEXT_SIZE = "text_size"
private const val KEY_DARK = "dark_theme"
private const val KEY_NOTIFICATIONS = "notifications"
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: SharedPreferences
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

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
// 1. Читаем сохранённые значения (или значения по умолчанию)
        binding.etName.setText(prefs.getString(KEY_NAME, ""))
        binding.sliderSize.value = prefs.getFloat(KEY_TEXT_SIZE, 18f)
        binding.swDark.isChecked = prefs.getBoolean(KEY_DARK, false)
        binding.swNotifications.isChecked = prefs.getBoolean(KEY_NOTIFICATIONS,
            true)
        updatePreview()
// 2. Сохраняем при каждом изменении
        binding.etName.doAfterTextChanged { text ->
            prefs.edit { putString(KEY_NAME, text.toString()) }
            updatePreview()
        }
        binding.sliderSize.addOnChangeListener { _, value, _ ->
            prefs.edit { putFloat(KEY_TEXT_SIZE, value) }
            updatePreview()
        }
        binding.swNotifications.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit { putBoolean(KEY_NOTIFICATIONS, isChecked) }
        }

        binding.swDark.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit { putBoolean(KEY_DARK, isChecked) }
            applyTheme(isChecked)
        }
    }
    private fun updatePreview() {
        val name = binding.etName.text.toString().ifEmpty { "незнакомец" }
        binding.tvPreview.text = "Привет, $name!"
        binding.tvPreview.textSize = binding.sliderSize.value
    }
    // Включить или выключить тёмную тему для всего приложения
    private fun applyTheme(dark: Boolean) {
        val mode = if (dark) AppCompatDelegate.MODE_NIGHT_YES else
            AppCompatDelegate.MODE_NIGHT_NO
        AppCompatDelegate.setDefaultNightMode(mode)
    }
}