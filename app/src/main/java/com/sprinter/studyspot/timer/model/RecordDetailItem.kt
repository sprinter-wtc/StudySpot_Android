package com.sprinter.studyspot.timer.model

import androidx.compose.ui.graphics.Color

data class RecordDetailItem(
    val title: String,                     // 타이머명
    val color: Color,                      // 컬러
    val totalTimeFormatted: String,        // "00:20:00"
    val records: List<RecordDetailRowData> // 시작/종료/집중 세부 기록
)
