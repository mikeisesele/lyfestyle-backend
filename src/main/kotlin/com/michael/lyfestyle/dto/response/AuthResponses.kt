package com.michael.lyfestyle.dto.response

data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresIn: Long,
    val user: UserResponse
)

data class TokenRefreshResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresIn: Long
)

data class LogoutResponse(
    val message: String = "Successfully logged out"
)

data class VerifyEmailResponse(
    val message: String,
    val verified: Boolean
)
