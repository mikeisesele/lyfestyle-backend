package com.michael.lyfestyle.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class LoginRequest(
    @field:NotBlank(message = "Google token is required")
    val googleToken: String,

    val latitude: Double? = null,
    val longitude: Double? = null,
    val state: String? = null,
    val country: String? = null,
    val fcmToken: String? = null
)

data class AuthenticateRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Invalid email format")
    val email: String,

    @field:NotBlank(message = "Password is required")
    val password: String
)

data class RefreshTokenRequest(
    @field:NotBlank(message = "Refresh token is required")
    val refreshToken: String
)

data class VerifyEmailRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Invalid email format")
    val email: String,

    @field:NotBlank(message = "Verification code is required")
    val code: String
)
