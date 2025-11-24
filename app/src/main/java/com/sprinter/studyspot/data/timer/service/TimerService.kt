package com.sprinter.studyspot.data.timer.service

import com.sprinter.studyspot.data.timer.dto.TimerResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

interface TimerService {

    // GET /api/timers
    @GET("timers")
    suspend fun getTimers(
        @Header("Authorization") token: String
    ): Response<TimerResponseDto>
}
