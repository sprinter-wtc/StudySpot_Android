package com.sprinter.studyspot.data.timer.repository

import com.sprinter.studyspot.data.RetrofitClient
import com.sprinter.studyspot.data.timer.dto.toDomain
import com.sprinter.studyspot.data.timer.service.TimerService
import com.sprinter.studyspot.timer.model.Timer

class TimerRepository {

    private val service = RetrofitClient.retrofit.create(TimerService::class.java)

    suspend fun getTimers(token: String): Result<List<Timer>> {
        return try {
            val response = service.getTimers("Bearer $token")

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.data?.timers != null && body.status == "success") {

                    val domainList = body.data.timers.map { dto ->
                        dto.toDomain()
                    }

                    Result.success(domainList)
                } else {
                    Result.failure(Exception("Invalid response format"))
                }
            } else {
                Result.failure(Exception("HTTP ${response.code()} ${response.message()}"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
