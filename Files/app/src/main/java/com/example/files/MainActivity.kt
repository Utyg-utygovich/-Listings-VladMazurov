package com.example.files

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.files.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: FilesViewModel by viewModels()

    private val adapter = FileAdapter { item ->
        if (item.isFolder) {
            viewModel.open(item.file)
            binding.etSearch.setText("")
        } else {
            Toast.makeText(
                this,
                "${item.file.name}: ${formatSize(item.size)}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Разрешение для Android 7–10
    private val requestPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { checkAccess() }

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

        binding.rvFiles.adapter = adapter

        // Подписка на StateFlow: собираем значения, пока экран виден
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    adapter.submitList(state.items)
                    binding.progress.isVisible = state.loading
                    binding.tvPath.text = pathTitle(state)
                    binding.tvStatus.text = statusText(state)
                    binding.btnUp.isEnabled =
                        state.folder != viewModel.root || state.query.isNotEmpty()
                }
            }
        }

        binding.etSearch.doAfterTextChanged { viewModel.search(it.toString().trim()) }
        binding.btnUp.setOnClickListener { viewModel.goUp() }

        // Системная кнопка «Назад» тоже ведёт на уровень выше
        onBackPressedDispatcher.addCallback(this) {
            if (!viewModel.goUp()) finish()
        }

        binding.btnGrant.setOnClickListener { askAccess() }
    }

    override fun onResume() {
        super.onResume()
        checkAccess() // вернулись из настроек – проверяем разрешение ещё раз
    }

    private fun hasAccess(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    // Показать список или экран «нужен доступ»
    private fun checkAccess() {
        val granted = hasAccess()
        binding.rvFiles.isVisible = granted
        binding.layoutNoAccess.isVisible = !granted
        binding.etSearch.isEnabled = granted
        if (granted) viewModel.open(viewModel.root)
    }

    // Попросить доступ: Android 11+ — системный экран настроек, старые — обычный диалог
    private fun askAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            } catch (e: Exception) {
                startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
        } else {
            requestPermission.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    // «Память / Download / …» — короткий путь для заголовка
    private fun pathTitle(state: FilesState): String {
        val rootPath = viewModel.root.absolutePath
        val folderPath = state.folder.absolutePath
        return if (folderPath == rootPath) "Память"
        else "Память" + folderPath.removePrefix(rootPath)
    }

    private fun statusText(state: FilesState): String {
        if (state.loading) return "Загрузка…"
        if (state.query.isNotEmpty()) return "Найдено: ${state.items.size}"
        val folders = state.items.count { it.isFolder }
        val files = state.items.size - folders
        return "Папок: $folders, файлов: $files"
    }
}