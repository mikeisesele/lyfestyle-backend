package com.michael.lyfestyle.dto.response

data class EventResponse(
    val eventId: Long,
    val title: String,
    val description: String,
    val eventLocation: String,
    val eventState: String,
    val eventCountry: String,
    val eventLatitude: String,
    val eventLongitude: String,
    val eventDateTime: String,
    val startTime: String,
    val endTime: String,
    val categories: List<String>,
    val images: List<String>,
    val forSubscribersOnly: Boolean,
    val organizerName: String,
    val organizerAddress: String? = null,
    val organizerPhoneNumber: String? = null,
    val comments: List<CommentResponse> = emptyList(),
    val reviews: ReviewsResponse = ReviewsResponse(),
    val isFree: Boolean = true,
    val price: Double = 0.0,
    val currency: String = "USD",
    val maxCapacity: Int? = null,
    val currentAttendees: Int = 0,
    val status: String = "ACTIVE",
    val creatorId: Long? = null,
    val createdAt: String,
    val updatedAt: String
)

data class ReviewsResponse(
    val averageRating: Float = 0f,
    val totalReviews: Int = 0,
    val reviews: List<ReviewResponse> = emptyList()
)

data class ReviewResponse(
    val reviewId: Long,
    val reviewerName: String,
    val rating: Int,
    val comment: String,
    val datePosted: String,
    val profileImageUrl: String? = null
)

data class CommentResponse(
    val commentId: Long,
    val userId: Long,
    val fullName: String,
    val content: String,
    val commentDate: String,
    val likesCount: Int,
    val profilePicture: String? = null
)

data class CategoryResponse(
    val id: Long,
    val name: String,
    val description: String? = null,
    val iconUrl: String? = null
)

data class EventCreatedResponse(
    val message: String,
    val eventId: Long
)

data class EventDeletedResponse(
    val message: String = "Event deleted successfully"
)
