package com.example.passwords

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class PasswordsViewModel(application: Application) : AndroidViewModel(application)
{
    private val dao = AppDatabase.getInstance(application).passwordDao()
    val passwords: LiveData<List<PasswordEntry>> = dao.getAll().asLiveData()
    fun delete(entry: PasswordEntry) {
        viewModelScope.launch {
            dao.delete(entry)
        }
    }
}