package com.michael.lyfestyle.service

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.michael.lyfestyle.dto.request.LoginRequest
import com.michael.lyfestyle.dto.request.RefreshTokenRequest
import com.michael.lyfestyle.dto.response.AuthResponse
import com.michael.lyfestyle.dto.response.LogoutResponse
import com.michael.lyfestyle.dto.response.TokenRefreshResponse
import com.michael.lyfestyle.entity.RefreshToken
import com.michael.lyfestyle.entity.User
import com.michael.lyfestyle.repository.RefreshTokenRepository
import com.michael.lyfestyle.repository.UserRepository
import com.michael.lyfestyle.security.JwtService
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.*

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val refreshTokenRepository: RefreshTokenRepository,
    private val jwtService: JwtService,
    private val userService: UserService,
    @Value("\${google.client-id}") private val googleClientId: String,
    @Value("\${jwt.refresh-expiration}") private val refreshExpiration: Long
) {

    @Transactional
    fun loginWithGoogle(request: LoginRequest): AuthResponse {
        val payload = verifyGoogleToken(request.googleToken)
            ?: throw IllegalArgumentException("Invalid Google token")

        val email = payload.email
        val user = userRepository.findByEmail(email).orElseGet {
            // Create new user
            val newUser = User(
                email = email,
                firstName = payload["given_name"] as? String ?: "",
                lastName = payload["family_name"] as? String ?: "",
                profilePicture = payload["picture"] as? String,
                latitude = request.latitude,
                longitude = request.longitude,
                state = request.state,
                country = request.country,
                fcmToken = request.fcmToken,
                verified = payload.emailVerified
            )
            userRepository.save(newUser)
        }.let { existingUser ->
            // Update FCM token if provided
            if (request.fcmToken != null && existingUser.fcmToken != request.fcmToken) {
                userRepository.save(existingUser.copy(fcmToken = request.fcmToken))
            } else {
                existingUser
            }
        }

        val accessToken = jwtService.generateToken(user)
        val refreshToken = createRefreshToken(user)

        return AuthResponse(
            accessToken = accessToken,
            refreshToken = refreshToken.token,
            expiresIn = jwtService.getExpirationTime(),
            user = userService.toUserResponse(user)
        )
    }

    @Transactional
    fun refreshToken(request: RefreshTokenRequest): TokenRefreshResponse {
        val refreshToken = refreshTokenRepository.findByToken(request.refreshToken)
            .orElseThrow { IllegalArgumentException("Invalid refresh token") }

        if (refreshToken.expiryDate.isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken)
            throw IllegalArgumentException("Refresh token expired")
        }

        val user = refreshToken.user
            ?: throw IllegalArgumentException("User not found")

        val newAccessToken = jwtService.generateToken(user)
        val newRefreshToken = createRefreshToken(user)

        // Delete old refresh token
        refreshTokenRepository.delete(refreshToken)

        return TokenRefreshResponse(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken.token,
            expiresIn = jwtService.getExpirationTime()
        )
    }

    @Transactional
    fun logout(userId: Long): LogoutResponse {
        refreshTokenRepository.deleteByUserId(userId)
        return LogoutResponse()
    }

    private fun createRefreshToken(user: User): RefreshToken {
        // Delete existing refresh token for user
        refreshTokenRepository.deleteByUserId(user.id)

        val refreshToken = RefreshToken(
            token = UUID.randomUUID().toString(),
            user = user,
            expiryDate = Instant.now().plusMillis(refreshExpiration)
        )

        return refreshTokenRepository.save(refreshToken)
    }

    private fun verifyGoogleToken(token: String): GoogleIdToken.Payload? {
        return try {
            val verifier = GoogleIdTokenVerifier.Builder(
                NetHttpTransport(),
                GsonFactory.getDefaultInstance()
            )
                .setAudience(listOf(googleClientId))
                .build()

            verifier.verify(token)?.payload
        } catch (e: Exception) {
            null
        }
    }
}
