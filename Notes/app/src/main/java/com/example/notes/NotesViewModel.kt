package com.example.notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

// AndroidViewModel - ViewModel, которой доступен контекст приложения (нужен, чтобы открыть базу)
class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).noteDao()

    // Список заметок из базы: обновляется сам при каждом изменении
    val notes: LiveData<List<Note>> = dao.getAll().asLiveData()

    fun add(text: String) {
        // Работа с базой - в фоне, чтобы не замораживать экран
        viewModelScope.launch {
            dao.insert(Note(text = text, createdAt = System.currentTimeMillis()))
        }
    }

    fun delete(note: Note) {
        viewModelScope.launch {
            dao.delete(note)
        }
    }
}