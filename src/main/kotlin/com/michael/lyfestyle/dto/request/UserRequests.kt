package com.michael.lyfestyle.dto.request

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank

data class FollowUserRequest(
    val followerId: Long,
    val followedId: Long
)

data class UnfollowUserRequest(
    val followerId: Long,
    val followedId: Long
)

data class SaveEventRequest(
    val userId: Long,
    val eventId: Long
)

data class RsvpEventRequest(
    val userId: Long,
    val eventId: Long
)

data class PostReviewRequest(
    val reviewerId: Long,
    val organizerId: Long,
    val eventId: Long? = null,

    @field:Min(value = 1, message = "Rating must be at least 1")
    @field:Max(value = 5, message = "Rating must be at most 5")
    val rating: Int,

    @field:NotBlank(message = "Comment is required")
    val comment: String
)

data class UpdateProfileRequest(
    val firstName: String? = null,
    val lastName: String? = null,
    val phoneNumber: String? = null,
    val dateOfBirth: String? = null,
    val bio: String? = null,
    val profilePicture: String? = null,
    val bannerImage: String? = null,
    val address: String? = null,
    val instagramUrl: String? = null,
    val twitterUrl: String? = null,
    val facebookUrl: String? = null,
    val websiteUrl: String? = null
)

data class UpdateFcmTokenRequest(
    val userId: Long,
    val fcmToken: String
)
