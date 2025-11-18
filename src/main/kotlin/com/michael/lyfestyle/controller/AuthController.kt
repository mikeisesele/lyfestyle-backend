package com.michael.lyfestyle.controller

import com.michael.lyfestyle.dto.request.LoginRequest
import com.michael.lyfestyle.dto.request.RefreshTokenRequest
import com.michael.lyfestyle.dto.request.VerifyEmailRequest
import com.michael.lyfestyle.dto.response.ApiResponse
import com.michael.lyfestyle.dto.response.AuthResponse
import com.michael.lyfestyle.dto.response.LogoutResponse
import com.michael.lyfestyle.dto.response.TokenRefreshResponse
import com.michael.lyfestyle.dto.response.VerifyEmailResponse
import com.michael.lyfestyle.service.AuthService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authService: AuthService
) {

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<ApiResponse<AuthResponse>> {
        val response = authService.loginWithGoogle(request)
        return ResponseEntity.ok(ApiResponse.success(response, "Login successful"))
    }

    @PostMapping("/authenticate")
    fun authenticate(@Valid @RequestBody request: LoginRequest): ResponseEntity<ApiResponse<AuthResponse>> {
        // Same as login for Google OAuth
        val response = authService.loginWithGoogle(request)
        return ResponseEntity.ok(ApiResponse.success(response, "Authentication successful"))
    }

    @PostMapping("/logout")
    fun logout(@RequestParam userId: Long): ResponseEntity<ApiResponse<LogoutResponse>> {
        val response = authService.logout(userId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @PostMapping("/refresh-token")
    fun refreshToken(@Valid @RequestBody request: RefreshTokenRequest): ResponseEntity<ApiResponse<TokenRefreshResponse>> {
        val response = authService.refreshToken(request)
        return ResponseEntity.ok(ApiResponse.success(response, "Token refreshed successfully"))
    }

    @PostMapping("/verify-email")
    fun verifyEmail(@Valid @RequestBody request: VerifyEmailRequest): ResponseEntity<ApiResponse<VerifyEmailResponse>> {
        // TODO: Implement email verification logic
        val response = VerifyEmailResponse(
            message = "Email verification not implemented",
            verified = false
        )
        return ResponseEntity.ok(ApiResponse.success(response))
    }
}
