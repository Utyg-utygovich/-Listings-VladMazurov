package com.example.passwords

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.passwords.databinding.ActivityAddPasswordBinding
import kotlinx.coroutines.launch

class AddPasswordActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddPasswordBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    or WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right,
                systemBars.bottom)
            insets
        }
        binding.tvLength.text = "Длина: ${binding.slLength.value.toInt()}"
        binding.slLength.addOnChangeListener { _, value, _ ->
            binding.tvLength.text = "Длина: ${value.toInt()}"
        }
        binding.btnGenerate.setOnClickListener {
            val password = PasswordGenerator.generate(
                length = binding.slLength.value.toInt(),
                digits = binding.cbDigits.isChecked,
                symbols = binding.cbSymbols.isChecked
            )
            binding.etPassword.setText(password)
        }
        binding.etSite.doAfterTextChanged { binding.tilSite.error = null }
        binding.etPassword.doAfterTextChanged {
            binding.tilPassword.error = null
            showStrength(it.toString())
        }

        binding.btnSave.setOnClickListener {
            val site = binding.etSite.text.toString().trim()
            val login = binding.etLogin.text.toString().trim()
            val password = binding.etPassword.text.toString()
            if (site.isEmpty()) {
                binding.tilSite.error = "Укажи сайт или приложение"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                binding.tilPassword.error = "Введи или сгенерируй пароль"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                binding.tilPassword.error = "Введи или сгенерируй пароль"
                return@setOnClickListener
            }
            val entry = PasswordEntry(site = site, login = login, encrypted =
                Crypto.encrypt(password))
            lifecycleScope.launch {
                AppDatabase.getInstance(this@AddPasswordActivity).passwordDao().insert(entry)
                finish()
            }
        }
    }
    private fun showStrength(password: String) {
        if (password.isEmpty()) {
            binding.tvStrength.text = ""
            return
        }
        val strength = PasswordGenerator.strength(password)
        binding.tvStrength.text = when (strength) {
            0 -> "Слабый пароль"
            1 -> "Средний пароль"
            else -> "Надёжный пароль"
        }
        val color = when (strength) {
            0 -> R.color.strength_weak
            1 -> R.color.strength_medium
            else -> R.color.strength_strong
        }
        binding.tvStrength.setTextColor(getColor(color))
    }
}
