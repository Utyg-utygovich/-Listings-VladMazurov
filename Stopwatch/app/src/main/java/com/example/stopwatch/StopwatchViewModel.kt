package com.example.stopwatch

import android.os.SystemClock
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class StopwatchViewModel : ViewModel() {

    // Изменяемые данные — только внутри ViewModel (с подчёркиванием)
    private val _time = MutableLiveData(0L)
    private val _running = MutableLiveData(false)
    private val _laps = MutableLiveData<List<String>>(emptyList())

    // Снаружи — только для чтения и подписки
    val time: LiveData<Long> = _time
    val running: LiveData<Boolean> = _running
    val laps: LiveData<List<String>> = _laps

    private var job: Job? = null // фоновая задача, которая «тикает»
    private var startedAt = 0L // когда последний раз нажали «Старт»
    private var accumulated = 0L // сколько набежало до последней паузы

    fun start() {
        if (job != null) return
        startedAt = SystemClock.elapsedRealtime()
        _running.value = true

        // Каждые 30 мс обновляем время. Подробно про launch и delay — на занятии 26
        job = viewModelScope.launch {
            while (true) {
                _time.value = accumulated + (SystemClock.elapsedRealtime() - startedAt)
                delay(30)
            }
        }
    }

    fun pause() {
        if (job == null) return
        job?.cancel()
        job = null
        accumulated += SystemClock.elapsedRealtime() - startedAt
        _time.value = accumulated
        _running.value = false
    }

    fun reset() {
        job?.cancel()
        job = null
        accumulated = 0L
        _time.value = 0L
        _running.value = false
        _laps.value = emptyList()
    }

    fun lap() {
        val current = _time.value ?: 0L
        val oldLaps = _laps.value ?: emptyList()
        _laps.value = oldLaps + "Круг ${oldLaps.size + 1}: ${formatTime(current)}"
    }
}