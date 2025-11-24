package com.sprinter.studyspot.data.auth.service

import com.sprinter.studyspot.data.auth.dto.LoginRequestDto
import com.sprinter.studyspot.data.auth.dto.LoginResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface LoginService {

    @POST("/auth/guests/token")
    suspend fun login(
        @Body request: LoginRequestDto
    ): Response<LoginResponseDto>
}
