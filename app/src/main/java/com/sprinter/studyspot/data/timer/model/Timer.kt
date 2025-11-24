package com.sprinter.studyspot.timer.model

import androidx.compose.ui.graphics.Color

data class Timer(
    val id: Int,
    val name: String,
    val color: Color,
    val duration: Int,
    val hour: Int,
    val minute: Int,
    val second: Int
)
