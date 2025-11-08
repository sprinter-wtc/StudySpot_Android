package com.sprinter.studyspot.timer.ui.component

import androidx.compose.ui.graphics.Color

data class TimerItemData(
    val title: String,
    val color: Color,
    val hour: Int,
    val minute: Int,
    val second: Int
)
