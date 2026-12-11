package com.example.files

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// 1536 → «1,5 КБ»
fun formatSize(bytes: Long?): String = when {
    bytes == null -> "считаю..."
    bytes < 1024 -> "$bytes Б"
    bytes < 1024 * 1024 -> String.format(Locale.getDefault(), "%.1f КБ", bytes / 1024.0)
    bytes < 1024L * 1024 * 1024 -> String.format(Locale.getDefault(), "%.1f МБ", bytes / 1024.0 / 1024)
    else -> String.format(Locale.getDefault(), "%.1f ГБ", bytes / 1024.0 / 1024 / 1024)
}

fun formatDate(millis: Long): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(millis))

// Значок по расширению файла
fun iconFor(item: FileItem): String {
    if (item.isFolder) return "📁"
    return when (item.file.extension.lowercase()) {
        "jpg", "jpeg", "png", "gif", "webp" -> "🖼️"
        "mp3", "wav", "ogg", "m4a" -> "🎵"
        "mp4", "mkv", "avi" -> "🎬"
        "pdf", "doc", "docx", "txt" -> "📄"
        "zip", "rar", "7z" -> "🗜️"
        "apk" -> "📦"
        else -> "📄"
    }
}

