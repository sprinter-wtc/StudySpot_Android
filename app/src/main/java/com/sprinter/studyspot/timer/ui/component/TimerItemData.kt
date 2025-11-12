package com.sprinter.studyspot.timer.ui.component

import androidx.compose.ui.graphics.Color
import java.util.UUID

data class TimerItemData(
    val id: String = UUID.randomUUID().toString(), // ✅ 고유 식별자 추가
    val title: String,
    val color: Color,
    val hour: Int,
    val minute: Int,
    val second: Int,
)
