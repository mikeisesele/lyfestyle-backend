package com.michael.lyfestyle.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.michael.lyfestyle.dto.request.PostReviewRequest
import com.michael.lyfestyle.dto.response.ReviewResponse
import com.michael.lyfestyle.entity.Review
import com.michael.lyfestyle.repository.EventRepository
import com.michael.lyfestyle.repository.ReviewRepository
import com.michael.lyfestyle.repository.UserRepository
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ReviewService(
    private val reviewRepository: ReviewRepository,
    private val userRepository: UserRepository,
    private val eventRepository: EventRepository,
    private val objectMapper: ObjectMapper
) {

    @Transactional
    fun postReview(request: PostReviewRequest): ReviewResponse {
        val reviewer = userRepository.findById(request.reviewerId)
            .orElseThrow { NoSuchElementException("Reviewer not found") }
        val organizer = userRepository.findById(request.organizerId)
            .orElseThrow { NoSuchElementException("Organizer not found") }
        val event = request.eventId?.let { eventRepository.findById(it).orElse(null) }

        val review = Review(
            rating = request.rating,
            comment = request.comment,
            reviewer = reviewer,
            organizer = organizer,
            event = event
        )

        val savedReview = reviewRepository.save(review)

        // Update organizer's ratings
        updateOrganizerRatings(organizer.id)

        return ReviewResponse(
            reviewId = savedReview.id,
            reviewerName = "${reviewer.firstName} ${reviewer.lastName}",
            rating = savedReview.rating,
            comment = savedReview.comment,
            datePosted = savedReview.createdAt.toString(),
            profileImageUrl = reviewer.profilePicture
        )
    }

    fun getReviewsForOrganizer(organizerId: Long, pageable: Pageable): List<ReviewResponse> {
        return reviewRepository.findByOrganizerId(organizerId, pageable).content.map { review ->
            ReviewResponse(
                reviewId = review.id,
                reviewerName = "${review.reviewer?.firstName ?: ""} ${review.reviewer?.lastName ?: ""}".trim(),
                rating = review.rating,
                comment = review.comment,
                datePosted = review.createdAt.toString(),
                profileImageUrl = review.reviewer?.profilePicture
            )
        }
    }

    @Transactional
    fun updateOrganizerRatings(organizerId: Long) {
        val organizer = userRepository.findById(organizerId)
            .orElseThrow { NoSuchElementException("Organizer not found") }

        val avgRating = reviewRepository.getAverageRatingForOrganizer(organizerId)?.toFloat() ?: 0f
        val totalRatings = reviewRepository.countByOrganizerId(organizerId).toInt()

        // Get rating distribution
        val distribution = reviewRepository.getRatingDistribution(organizerId)
        val ratingMap = mutableMapOf(1 to 0, 2 to 0, 3 to 0, 4 to 0, 5 to 0)
        distribution.forEach { arr ->
            val rating = (arr[0] as Number).toInt()
            val count = (arr[1] as Number).toInt()
            ratingMap[rating] = count
        }

        val updatedOrganizer = organizer.copy(
            currentRatings = avgRating,
            totalRatings = totalRatings,
            ratingDistribution = objectMapper.writeValueAsString(ratingMap)
        )

        userRepository.save(updatedOrganizer)
    }
}
