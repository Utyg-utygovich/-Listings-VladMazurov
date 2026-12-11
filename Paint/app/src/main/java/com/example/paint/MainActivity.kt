package com.example.paint

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.drawToBitmap
import androidx.lifecycle.lifecycleScope
import com.example.paint.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: PaintViewModel by viewModels()

    private lateinit var palette: Map<View, Int>

    private val requestWrite = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val text = if (granted) "Готово! Нажми «Сохранить» ещё раз" else "Без разрешения сохранить не получится"
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }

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

        binding.drawingView.strokes = viewModel.strokes
        binding.drawingView.onChanged = { updateButtons() }
        updateButtons()
        palette = mapOf(
            binding.colorBlack to R.color.paint_black,
            binding.colorRed to R.color.paint_red,
            binding.colorOrange to R.color.paint_orange,
            binding.colorYellow to R.color.paint_yellow,
            binding.colorGreen to R.color.paint_green,
            binding.colorBlue to R.color.paint_blue,
            binding.colorPurple to R.color.paint_purple,
            binding.colorEraser to R.color.white // ластик — это белая кисть
        )
        for ((view, colorRes) in palette) {
            view.setOnClickListener { selectColor(colorRes) }
        }
        selectColor(viewModel.colorRes)

        binding.slSize.value = viewModel.brushWidth
        showBrushWidth(viewModel.brushWidth)
        binding.slSize.addOnChangeListener { _, value, _ ->
showBrushWidth(value) }
        binding.btnUndo.setOnClickListener { binding.drawingView.undo() }
        binding.btnClear.setOnClickListener { confirmClear() }
        binding.btnSave.setOnClickListener { save(share = false) }
        binding.btnShare.setOnClickListener { save(share = true) }
    }
    private fun selectColor(colorRes: Int) {
        viewModel.colorRes = colorRes
        binding.drawingView.brushColor = getColor(colorRes)
// Выбранный кружок — крупнее остальных
        for ((view, res) in palette) {
            val scale = if (res == colorRes) 1.35f else 1f
            view.animate().scaleX(scale).scaleY(scale).setDuration(150).start()
        }
    }
    private fun showBrushWidth(width: Float) {
        viewModel.brushWidth = width
        binding.drawingView.brushWidth = width
        binding.tvSize.text = "Кисть: ${width.toInt()}"
    }
    private fun updateButtons() {
        val hasDrawing = viewModel.strokes.isNotEmpty()
        binding.btnUndo.isEnabled = hasDrawing
        binding.btnClear.isEnabled = hasDrawing
        binding.btnSave.isEnabled = hasDrawing
        binding.btnShare.isEnabled = hasDrawing
    }
    private fun confirmClear() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Очистить холст?")
            .setMessage("Рисунок нельзя будет вернуть")
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Очистить") { _, _ -> binding.drawingView.clear() }
            .show()
    }
    private fun save(share: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestWrite.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            return
        }
        val bitmap = binding.drawingView.drawToBitmap() // «снимок» холста
        lifecycleScope.launch {
            val uri = saveToGallery(bitmap)
            if (uri == null) {
                Toast.makeText(this@MainActivity, "Не удалось сохранить рисунок",
                    Toast.LENGTH_SHORT).show()
            } else if (share) {
                val intent = Intent(Intent.ACTION_SEND)
                intent.type = "image/png"
                intent.putExtra(Intent.EXTRA_STREAM, uri)
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                startActivity(Intent.createChooser(intent, "Поделиться рисунком"))
            } else {
                Toast.makeText(this@MainActivity, "Сохранено в Галерею:  Pictures/Paint", Toast.LENGTH_SHORT).show()
            }
        }
    }
    // Запись картинки в общую папку Pictures/Paint через MediaStore
    private suspend fun saveToGallery(bitmap: Bitmap): Uri? =
withContext(Dispatchers.IO) {
            val time = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val values = ContentValues()
            values.put(MediaStore.Images.Media.DISPLAY_NAME, "Paint_$time.png")
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.put(MediaStore.Images.Media.RELATIVE_PATH,
Environment.DIRECTORY_PICTURES + "/Paint")
            }
            val uri =
                contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext null
contentResolver.openOutputStream(uri)?.use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            uri
        }
}