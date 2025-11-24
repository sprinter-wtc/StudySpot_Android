package com.sprinter.studyspot.timer.ui.component

data class DailyFocus(
    val timerTitle: String,
    val color: androidx.compose.ui.graphics.Color,
    val start: String,
    val end: String,
    val duration: String,
)
