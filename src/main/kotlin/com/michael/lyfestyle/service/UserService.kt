package com.michael.lyfestyle.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.michael.lyfestyle.dto.request.*
import com.michael.lyfestyle.dto.response.*
import com.michael.lyfestyle.entity.User
import com.michael.lyfestyle.repository.EventRepository
import com.michael.lyfestyle.repository.ReviewRepository
import com.michael.lyfestyle.repository.UserRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class UserService(
    private val userRepository: UserRepository,
    private val eventRepository: EventRepository,
    private val reviewRepository: ReviewRepository,
    private val objectMapper: ObjectMapper
) {

    fun getUserById(userId: Long): UserResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { NoSuchElementException("User not found with id: $userId") }
        return toUserResponse(user)
    }

    fun getUserByEmail(email: String): UserResponse {
        val user = userRepository.findByEmail(email)
            .orElseThrow { NoSuchElementException("User not found with email: $email") }
        return toUserResponse(user)
    }

    @Transactional
    fun followUser(request: FollowUserRequest): FollowResponse {
        val follower = userRepository.findById(request.followerId)
            .orElseThrow { NoSuchElementException("Follower not found") }
        val followed = userRepository.findById(request.followedId)
            .orElseThrow { NoSuchElementException("User to follow not found") }

        if (followed.followers.contains(follower)) {
            return FollowResponse("Already following this user", true)
        }

        followed.followers.add(follower)
        userRepository.save(followed)

        return FollowResponse("Successfully followed user", true)
    }

    @Transactional
    fun unfollowUser(request: UnfollowUserRequest): FollowResponse {
        val follower = userRepository.findById(request.followerId)
            .orElseThrow { NoSuchElementException("Follower not found") }
        val followed = userRepository.findById(request.followedId)
            .orElseThrow { NoSuchElementException("User to unfollow not found") }

        if (!followed.followers.contains(follower)) {
            return FollowResponse("Not following this user", false)
        }

        followed.followers.remove(follower)
        userRepository.save(followed)

        return FollowResponse("Successfully unfollowed user", false)
    }

    fun getFollowers(userId: Long): List<SimpleUserResponse> {
        val followers = userRepository.findFollowers(userId)
        return followers.map { toSimpleUserResponse(it) }
    }

    fun getFollowing(userId: Long): List<SimpleUserResponse> {
        val following = userRepository.findFollowing(userId)
        return following.map { toSimpleUserResponse(it) }
    }

    @Transactional
    fun updateProfile(userId: Long, request: UpdateProfileRequest): UserResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { NoSuchElementException("User not found") }

        val updatedUser = user.copy(
            firstName = request.firstName ?: user.firstName,
            lastName = request.lastName ?: user.lastName,
            phoneNumber = request.phoneNumber ?: user.phoneNumber,
            bio = request.bio ?: user.bio,
            profilePicture = request.profilePicture ?: user.profilePicture,
            bannerImage = request.bannerImage ?: user.bannerImage,
            address = request.address ?: user.address,
            instagramUrl = request.instagramUrl ?: user.instagramUrl,
            twitterUrl = request.twitterUrl ?: user.twitterUrl,
            facebookUrl = request.facebookUrl ?: user.facebookUrl,
            websiteUrl = request.websiteUrl ?: user.websiteUrl,
            updatedAt = LocalDateTime.now()
        )

        return toUserResponse(userRepository.save(updatedUser))
    }

    @Transactional
    fun updateFcmToken(request: UpdateFcmTokenRequest) {
        val user = userRepository.findById(request.userId)
            .orElseThrow { NoSuchElementException("User not found") }

        userRepository.save(user.copy(fcmToken = request.fcmToken))
    }

    fun toUserResponse(user: User): UserResponse {
        val createdEvents = eventRepository.findByCreatorId(user.id, PageRequest.of(0, 100))
            .content.map { event ->
                EventResponse(
                    eventId = event.id,
                    title = event.title,
                    description = event.description,
                    eventLocation = event.eventLocation,
                    eventState = event.eventState,
                    eventCountry = event.eventCountry,
                    eventLatitude = event.eventLatitude.toString(),
                    eventLongitude = event.eventLongitude.toString(),
                    eventDateTime = event.eventDateTime.toString(),
                    startTime = event.startTime,
                    endTime = event.endTime,
                    categories = event.categories.split(",").filter { it.isNotBlank() },
                    images = event.images.split(",").filter { it.isNotBlank() },
                    forSubscribersOnly = event.forSubscribersOnly,
                    organizerName = event.organizerName,
                    organizerAddress = event.organizerAddress,
                    organizerPhoneNumber = event.organizerPhoneNumber,
                    isFree = event.isFree,
                    price = event.price,
                    currency = event.currency,
                    maxCapacity = event.maxCapacity,
                    currentAttendees = event.currentAttendees,
                    status = event.status.name,
                    creatorId = event.creator?.id,
                    createdAt = event.createdAt.toString(),
                    updatedAt = event.updatedAt.toString()
                )
            }

        val ratingDistribution: Map<Int, Int> = try {
            objectMapper.readValue(user.ratingDistribution)
        } catch (e: Exception) {
            mapOf(1 to 0, 2 to 0, 3 to 0, 4 to 0, 5 to 0)
        }

        return UserResponse(
            userId = user.id,
            firstName = user.firstName,
            lastName = user.lastName,
            email = user.email,
            dateOfBirth = user.dateOfBirth?.toString(),
            location = LocationResponse(
                latitude = user.latitude,
                longitude = user.longitude,
                state = user.state,
                country = user.country,
                address = user.address
            ),
            profilePicture = user.profilePicture,
            bannerImage = user.bannerImage,
            bio = user.bio,
            verified = user.verified,
            currentRatings = user.currentRatings,
            totalRatings = user.totalRatings,
            ratingDistribution = ratingDistribution,
            createdEvents = createdEvents,
            following = user.following.map { toSimpleUserResponse(it) },
            followers = user.followers.map { toSimpleUserResponse(it) },
            followersCount = user.followers.size,
            followingCount = user.following.size,
            socialLinks = SocialLinksResponse(
                instagramUrl = user.instagramUrl,
                twitterUrl = user.twitterUrl,
                facebookUrl = user.facebookUrl,
                websiteUrl = user.websiteUrl
            )
        )
    }

    fun toSimpleUserResponse(user: User): SimpleUserResponse {
        return SimpleUserResponse(
            userId = user.id,
            firstName = user.firstName,
            lastName = user.lastName,
            email = user.email,
            profilePicture = user.profilePicture,
            verified = user.verified
        )
    }
}
