package com.sprinter.studyspot.data.auth.dto

data class LoginResponseDto(
    val data: TokenData,
    val status: String
)

data class TokenData(
    val accessToken: String
)
