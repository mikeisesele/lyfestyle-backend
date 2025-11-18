package com.michael.lyfestyle.controller

import com.michael.lyfestyle.dto.request.*
import com.michael.lyfestyle.dto.response.*
import com.michael.lyfestyle.security.CurrentUser
import com.michael.lyfestyle.service.EventService
import com.michael.lyfestyle.service.ReviewService
import com.michael.lyfestyle.service.UserService
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/user")
class UserController(
    private val userService: UserService,
    private val eventService: EventService,
    private val reviewService: ReviewService
) {

    @GetMapping("/me")
    fun getCurrentUser(
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ApiResponse<UserResponse>> {
        val userId = (userDetails as CurrentUser).userId
        val response = userService.getUserById(userId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @GetMapping("/{userId}")
    fun getUserById(@PathVariable userId: Long): ResponseEntity<ApiResponse<UserResponse>> {
        val response = userService.getUserById(userId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @PostMapping("/follow-user")
    fun followUser(@Valid @RequestBody request: FollowUserRequest): ResponseEntity<ApiResponse<FollowResponse>> {
        val response = userService.followUser(request)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @PostMapping("/unfollow-user")
    fun unfollowUser(@Valid @RequestBody request: UnfollowUserRequest): ResponseEntity<ApiResponse<FollowResponse>> {
        val response = userService.unfollowUser(request)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @GetMapping("/followers-list")
    fun getFollowers(@RequestParam userId: Long): ResponseEntity<ApiResponse<List<SimpleUserResponse>>> {
        val response = userService.getFollowers(userId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @GetMapping("/followed-list")
    fun getFollowing(@RequestParam userId: Long): ResponseEntity<ApiResponse<List<SimpleUserResponse>>> {
        val response = userService.getFollowing(userId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @PostMapping("/save-event")
    fun saveEvent(@Valid @RequestBody request: SaveEventRequest): ResponseEntity<ApiResponse<String>> {
        val response = eventService.saveEvent(request)
        return ResponseEntity.ok(response)
    }

    @PostMapping("/rsvp-event")
    fun rsvpEvent(@Valid @RequestBody request: RsvpEventRequest): ResponseEntity<ApiResponse<String>> {
        val response = eventService.rsvpEvent(request)
        return ResponseEntity.ok(response)
    }

    @PutMapping("/update-profile")
    fun updateProfile(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: UpdateProfileRequest
    ): ResponseEntity<ApiResponse<UserResponse>> {
        val userId = (userDetails as CurrentUser).userId
        val response = userService.updateProfile(userId, request)
        return ResponseEntity.ok(ApiResponse.success(response, "Profile updated successfully"))
    }

    @PostMapping("/update-fcm-token")
    fun updateFcmToken(@Valid @RequestBody request: UpdateFcmTokenRequest): ResponseEntity<ApiResponse<String>> {
        userService.updateFcmToken(request)
        return ResponseEntity.ok(ApiResponse.success("FCM token updated successfully"))
    }
}

@RestController
@RequestMapping("/api/v1/review")
class ReviewController(
    private val reviewService: ReviewService
) {

    @PostMapping("/post-review")
    fun postReview(@Valid @RequestBody request: PostReviewRequest): ResponseEntity<ApiResponse<ReviewResponse>> {
        val response = reviewService.postReview(request)
        return ResponseEntity.ok(ApiResponse.success(response, "Review posted successfully"))
    }

    @GetMapping("/organizer/{organizerId}")
    fun getReviewsForOrganizer(
        @PathVariable organizerId: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<ApiResponse<List<ReviewResponse>>> {
        val pageable = PageRequest.of(page, size)
        val response = reviewService.getReviewsForOrganizer(organizerId, pageable)
        return ResponseEntity.ok(ApiResponse.success(response))
    }
}
