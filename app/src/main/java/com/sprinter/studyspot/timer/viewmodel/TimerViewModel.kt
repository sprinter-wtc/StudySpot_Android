package com.sprinter.studyspot.timer.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.sprinter.studyspot.timer.model.RecordDetailItem
import com.sprinter.studyspot.timer.model.RecordDetailRowData
import com.sprinter.studyspot.timer.ui.component.DailyFocus
import com.sprinter.studyspot.timer.ui.component.RecordData
import com.sprinter.studyspot.timer.ui.component.TimerItemData

class TimerViewModel : ViewModel() {
    private val _timers = mutableStateListOf<TimerItemData>()
    val timers: List<TimerItemData> get() = _timers

    // 타이머의 총 소요시간
    fun getTotalTimerSeconds(): Long =
        timers.sumOf { timer ->
            (timer.hour * 3600L) + (timer.minute * 60L) + timer.second
        }

    // ✅ 기록 데이터 (내부 mutable, 외부는 읽기 전용으로 노출)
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

    // 테스트에서 기록을 부여하기 위한 함수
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

    // 다음 타이머 세부 내용 파악을 위한 함수
    fun getNextRecordId(currentId: String): String? {
        val index = _records.indexOfFirst { it.id == currentId }
        if (index != -1 && index < _records.lastIndex) {
            return _records[index + 1].id
        }
        return null
    }

    // 이전 타이머 세부 내용 파악을 위한 함수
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

            // 예시: count 만큼 더미 데이터 생성 (지금은 더미 → 나중에 실제 데이터 연결)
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
        // TODO: 실제 기록 DB 연동 시 교체 가능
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
