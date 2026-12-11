package com.example.files
import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
class FilesViewModel : ViewModel() {
    // Корень памяти телефона: /storage/emulated/0
    val root: File = Environment.getExternalStorageDirectory()
    private val _state = MutableStateFlow(FilesState(folder = root))
    val state: StateFlow<FilesState> = _state
    private var job: Job? = null // текущая задача: открытие папки или поиск
    fun open(folder: File) {
        job?.cancel() // не ждём прошлую задачу — она больше не нужна
        job = viewModelScope.launch {
            _state.value = FilesState(folder = folder, loading = true)
            val items = readFolder(folder)
            _state.value = FilesState(folder = folder, items = items)
// Размеры всех папок считаем одновременно
            val withSizes = items.map { item ->
                async { item.copy(size = item.size ?: folderSize(item.file)) }
            }.awaitAll()
            _state.value = _state.value.copy(items = withSizes)
        }
    }
    // Назад: на уровень выше. false — выше некуда
    fun goUp(): Boolean {
        val current = _state.value
        if (current.query.isNotEmpty()) {
            open(current.folder)
            return true
        }
        val parent = current.folder.parentFile
        if (current.folder == root || parent == null) return false
        open(parent)
        return true
    }
    fun search(query: String) {
        val current = _state.value
        if (query == current.query) return
        if (query.isBlank()) {
            open(current.folder)
            return
        }

        job?.cancel() // пользователь печатает дальше — прошлый поиск отменяем
        job = viewModelScope.launch {
            _state.value = current.copy(query = query)
            delay(400) // ждём, пока пользователь допечатает
            _state.value = _state.value.copy(loading = true)
            val found = findFiles(current.folder, query)
            _state.value = _state.value.copy(items = found, loading = false)
        }
    }

    private suspend fun readFolder(folder: File): List<FileItem> =
        withContext(Dispatchers.IO) {
            val files = folder.listFiles() ?: emptyArray()
            files.filter { !it.isHidden }
                .sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
                .map { FileItem(it, it.isDirectory, if (it.isDirectory) null else
                    it.length()) }
        }
    private suspend fun folderSize(folder: File): Long =
        withContext(Dispatchers.IO) {
            folder.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }
    private suspend fun findFiles(folder: File, query: String): List<FileItem> =
        withContext(Dispatchers.IO) {
            folder.walkTopDown()
                .filter { it != folder && !it.isHidden && it.name.contains(query,
                    ignoreCase = true) }
                .take(200)
                .map { FileItem(it, it.isDirectory, if (it.isDirectory) null else
                    it.length()) }
                .toList()
        }
}