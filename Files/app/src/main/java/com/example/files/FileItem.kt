package com.example.files

import java.io.File

// Одна строка списка. size == null - размер папки ещё считается
data class FileItem(
    val file: File,
    val isFolder: Boolean,
    val size: Long?
)

// Всё, что показывает экран
data class FilesState(
    val folder: File,
    val items: List<FileItem> = emptyList(),
    val loading: Boolean = false,
    val query: String = ""
)
