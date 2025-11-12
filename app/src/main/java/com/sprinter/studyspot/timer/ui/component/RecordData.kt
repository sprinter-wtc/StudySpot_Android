package com.sprinter.studyspot.timer.ui.component

import androidx.compose.ui.graphics.Color

data class RecordData(
    val id: String,
    val title: String,
    val color: Color,
    val totalTime: String,
    val dayCounts: Map<Int, Int>,
)
