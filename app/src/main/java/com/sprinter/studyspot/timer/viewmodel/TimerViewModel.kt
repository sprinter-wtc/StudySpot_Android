package com.sprinter.studyspot.timer.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.sprinter.studyspot.timer.ui.component.RecordData
import com.sprinter.studyspot.timer.ui.component.TimerItemData

class TimerViewModel : ViewModel() {
    private val _timers = mutableStateListOf<TimerItemData>()
    val timers: List<TimerItemData> get() = _timers

    // ✅ 기록 데이터
    val records =
        listOf(
            RecordData(
                id = "0",
                title = "전체 시간",
                color = Color(0xFFFFFFFF),
                totalTime = "02:10",
                dayCounts = mapOf(2 to 1, 3 to 3, 4 to 5),
            ),
            RecordData(
                id = "1",
                title = "자바스크립트",
                color = Color(0xFFFF8686),
                totalTime = "01:20",
                dayCounts = mapOf(1 to 2, 2 to 5, 3 to 6),
            ),
            RecordData(
                id = "2",
                title = "파이썬",
                color = Color(0xFFFFE382),
                totalTime = "00:45",
                dayCounts = mapOf(1 to 1, 3 to 1, 4 to 1),
            ),
        )

    fun addTimer(timer: TimerItemData) {
        _timers.add(timer)
    }

    fun deleteTimer(id: String) {
        _timers.removeAll { it.id == id }
    }

    fun updateTimer(updated: TimerItemData) {
        val idx = _timers.indexOfFirst { it.id == updated.id }
        if (idx != -1) _timers[idx] = updated else _timers.add(updated)
    }

    // ✅ recordId로 RecordData 가져오기
    fun getRecordById(id: String): RecordData? = records.find { it.id == id }
}
