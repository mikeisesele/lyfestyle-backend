package com.michael.lyfestyle.dto.response

data class UserResponse(
    val userId: Long,
    val firstName: String,
    val lastName: String,
    val email: String,
    val dateOfBirth: String? = null,
    val location: LocationResponse? = null,
    val profilePicture: String? = null,
    val bannerImage: String? = null,
    val bio: String? = null,
    val verified: Boolean = false,
    val currentRatings: Float = 0f,
    val totalRatings: Int = 0,
    val ratingDistribution: Map<Int, Int> = mapOf(1 to 0, 2 to 0, 3 to 0, 4 to 0, 5 to 0),
    val createdEvents: List<EventResponse> = emptyList(),
    val following: List<SimpleUserResponse> = emptyList(),
    val followers: List<SimpleUserResponse> = emptyList(),
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val socialLinks: SocialLinksResponse? = null
)

data class SimpleUserResponse(
    val userId: Long,
    val firstName: String,
    val lastName: String,
    val email: String,
    val profilePicture: String? = null,
    val verified: Boolean = false
)

data class LocationResponse(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val state: String? = null,
    val country: String? = null,
    val address: String? = null
)

data class SocialLinksResponse(
    val instagramUrl: String? = null,
    val twitterUrl: String? = null,
    val facebookUrl: String? = null,
    val websiteUrl: String? = null
)

data class FollowResponse(
    val message: String,
    val isFollowing: Boolean
)
