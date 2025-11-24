package com.sprinter.studyspot.timer.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sprinter.studyspot.data.timer.repository.TimerRepository
import com.sprinter.studyspot.timer.model.RecordDetailItem
import com.sprinter.studyspot.timer.model.RecordDetailRowData
import com.sprinter.studyspot.timer.model.Timer
import com.sprinter.studyspot.timer.ui.component.DailyFocus
import com.sprinter.studyspot.timer.ui.component.RecordData
import com.sprinter.studyspot.timer.ui.component.TimerItemData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TimerViewModel : ViewModel() {

    private val timerRepository = TimerRepository()

    // 🟢 핵심 수정: MutableList<Timer> 를 StateFlow 로 관리
    private val _timers: MutableStateFlow<MutableList<Timer>> =
        MutableStateFlow(mutableListOf())
    val timers: StateFlow<MutableList<Timer>> = _timers

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // 🔥 타이머 전체 조회
    fun loadTimers(token: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = timerRepository.getTimers(token)

            result.onSuccess { list ->
                android.util.Log.d("TimerViewModel", "🔥 API 성공! timers = $list")
                _timers.value = list.toMutableList()   // 🟢 서버 데이터로 교체
            }.onFailure { e ->
                android.util.Log.e("TimerViewModel", "❌ API 실패: ${e.message}", e)
                _error.value = e.message ?: "Unknown error"
            }

            _loading.value = false
        }
    }

    // 타이머의 총 소요시간
    fun getTotalTimerSeconds(): Long =
        _timers.value.sumOf { timer ->
            (timer.hour * 3600L) + (timer.minute * 60L) + timer.second
        }

    // ---------------------------------------------------------
    // 기록 데이터 (기존 코드 그대로 유지)
    // ---------------------------------------------------------
    private val _records =
        mutableStateListOf(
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
    val records: List<RecordData> get() = _records

    // 🟢 addTimer 수정 (TimerItemData → Timer 로 바꾸는 게 맞음)
    fun addTimer(timer: Timer) {
        val list = _timers.value
        list.add(timer)
        _timers.value = list
    }

    // 🟢 deleteTimer 수정
    fun deleteTimer(id: Int) {
        val list = _timers.value
        list.removeAll { it.id == id }
        _timers.value = list
    }

    // 🟢 updateTimer 수정
    fun updateTimer(updated: Timer) {
        val list = _timers.value
        val idx = list.indexOfFirst { it.id == updated.id }

        if (idx != -1) {
            list[idx] = updated
        } else {
            list.add(updated)
        }

        _timers.value = list
    }

    // ---------------------------------------------------------
    // 기록 상세 관련 함수들 (기존 코드 그대로 유지)
    // ---------------------------------------------------------
    fun getRecordById(id: String): RecordData? = records.find { it.id == id }

    fun addRecordForTest(
        title: String,
        color: Color,
        totalTime: String,
        dayCounts: Map<Int, Int>,
    ) {
        _records.add(
            RecordData(
                id = System.currentTimeMillis().toString(),
                title = title,
                color = color,
                totalTime = totalTime,
                dayCounts = dayCounts,
            ),
        )
    }

    var selectedTab by mutableStateOf(0)
        private set

    fun updateSelectedTab(tabIndex: Int) {
        selectedTab = tabIndex
    }

    fun getNextRecordId(currentId: String): String? {
        val index = _records.indexOfFirst { it.id == currentId }
        if (index != -1 && index < _records.lastIndex) {
            return _records[index + 1].id
        }
        return null
    }

    fun getPrevRecordId(currentId: String): String? {
        val index = _records.indexOfFirst { it.id == currentId }
        if (index > 0) {
            return _records[index - 1].id
        }
        return null
    }

    fun getDailyGroupedRecords(day: Int): Map<String, List<DailyFocus>> {
        val result = mutableMapOf<String, MutableList<DailyFocus>>()

        records.filter { it.id != "0" }.forEach { record ->
            val count = record.dayCounts[day] ?: return@forEach

            repeat(count) {
                val item =
                    DailyFocus(
                        timerTitle = record.title,
                        color = record.color,
                        start = "13:00:00",
                        end = "13:10:00",
                        duration = "00:10:00",
                    )
                result.getOrPut(record.title) { mutableListOf() }.add(item)
            }
        }
        return result
    }

    fun getRecordDetailByDay(day: Int): List<RecordDetailItem> {
        val example =
            listOf(
                RecordDetailItem(
                    title = "자바스크립트",
                    color = Color(0xFFFF8686),
                    totalTimeFormatted = "00:20:00",
                    records =
                        listOf(
                            RecordDetailRowData("13:00:00", "13:10:00", "00:10:00"),
                            RecordDetailRowData("14:00:00", "14:10:00", "00:10:00"),
                        ),
                ),
                RecordDetailItem(
                    title = "파이썬",
                    color = Color(0xFFFFE382),
                    totalTimeFormatted = "00:10:00",
                    records =
                        listOf(
                            RecordDetailRowData("13:00:00", "13:10:00", "00:10:00"),
                        ),
                ),
            )
        return example
    }
}
