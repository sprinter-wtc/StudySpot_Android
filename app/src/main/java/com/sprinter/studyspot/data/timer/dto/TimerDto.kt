package com.sprinter.studyspot.data.timer.dto

import android.graphics.Color.parseColor
import androidx.compose.ui.graphics.Color
import com.sprinter.studyspot.timer.model.Timer

data class TimerDto(
    val id: Int,
    val name: String,
    val color: String,
    val duration: Int // 초 단위
)

fun TimerDto.toDomain(): Timer {
    val durationSec = this.duration

    return Timer(
        id = this.id,
        name = this.name,
        color = Color(parseColor(this.color)),  // "#AABBCC" → Color
        duration = durationSec,
        hour = durationSec / 3600,
        minute = (durationSec % 3600) / 60,
        second = durationSec % 60
    )
}

