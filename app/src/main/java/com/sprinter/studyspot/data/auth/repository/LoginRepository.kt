package com.sprinter.studyspot.data.auth.repository

import com.sprinter.studyspot.data.RetrofitClient
import com.sprinter.studyspot.data.auth.dto.LoginRequestDto
import com.sprinter.studyspot.data.auth.dto.LoginResponseDto
import com.sprinter.studyspot.data.auth.service.LoginService

class LoginRepository {

    private val service = RetrofitClient.retrofit.create(LoginService::class.java)

    suspend fun login(ssaid: String): Result<String> {
        return try {
            val response = service.login(LoginRequestDto(ssaid))

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.status == "success") {
                    Result.success(body.data.accessToken)
                } else {
                    Result.failure(Exception("Login failed: invalid response"))
                }
            } else {
                Result.failure(Exception("HTTP ${response.code()}"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
