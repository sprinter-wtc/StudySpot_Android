package com.sprinter.studyspot.data.timer.dto

data class TimerResponseDto(
    val data: TimerDataDto,
    // 데이터 받아오기 성공 유무
    val status: String
)