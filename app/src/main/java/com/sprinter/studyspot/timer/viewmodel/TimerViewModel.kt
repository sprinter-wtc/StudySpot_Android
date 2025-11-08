package com.sprinter.studyspot.timer.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.sprinter.studyspot.timer.ui.component.TimerItemData

class TimerViewModel : ViewModel() {
    private val _timers = mutableStateListOf<TimerItemData>()
    val timers: List<TimerItemData> get() = _timers

    fun addTimer(timer: TimerItemData) {
        _timers.add(timer)
    }

    fun deleteTimer(title: String) {
        _timers.removeAll { it.title == title }
    }

    fun updateTimer(updated: TimerItemData) {
        val idx = _timers.indexOfFirst { it.id == updated.id }
        if (idx != -1) _timers[idx] = updated
        else _timers.add(updated)
    }
}
