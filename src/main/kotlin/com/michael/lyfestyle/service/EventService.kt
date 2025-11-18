package com.michael.lyfestyle.service

import com.michael.lyfestyle.dto.request.CreateEventRequest
import com.michael.lyfestyle.dto.request.ModifyEventRequest
import com.michael.lyfestyle.dto.request.RsvpEventRequest
import com.michael.lyfestyle.dto.request.SaveEventRequest
import com.michael.lyfestyle.dto.response.*
import com.michael.lyfestyle.entity.Event
import com.michael.lyfestyle.entity.EventStatus
import com.michael.lyfestyle.repository.CategoryRepository
import com.michael.lyfestyle.repository.EventRepository
import com.michael.lyfestyle.repository.ReviewRepository
import com.michael.lyfestyle.repository.UserRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class EventService(
    private val eventRepository: EventRepository,
    private val userRepository: UserRepository,
    private val categoryRepository: CategoryRepository,
    private val reviewRepository: ReviewRepository
) {

    @Transactional
    fun createEvent(userId: Long, request: CreateEventRequest): EventCreatedResponse {
        val creator = userRepository.findById(userId)
            .orElseThrow { NoSuchElementException("User not found") }

        val event = Event(
            title = request.title,
            description = request.description,
            eventLocation = request.location,
            eventState = request.state,
            eventCountry = request.country,
            eventLatitude = request.latitude,
            eventLongitude = request.longitude,
            eventDateTime = LocalDateTime.parse(request.eventDate, DateTimeFormatter.ISO_DATE_TIME),
            startTime = "${request.startTime.hour}:${request.startTime.minute}",
            endTime = "${request.endTime.hour}:${request.endTime.minute}",
            categories = request.categories.joinToString(","),
            images = request.images.joinToString(","),
            forSubscribersOnly = request.subscriberOnly,
            isFree = request.isFree,
            price = request.price,
            currency = request.currency,
            maxCapacity = request.maxCapacity,
            organizerName = request.organizerName.ifBlank { "${creator.firstName} ${creator.lastName}" },
            organizerAddress = request.organizerAddress,
            organizerPhoneNumber = request.organizerPhoneNumber,
            creator = creator
        )

        val savedEvent = eventRepository.save(event)

        return EventCreatedResponse(
            message = "Event created successfully",
            eventId = savedEvent.id
        )
    }

    @Transactional
    fun modifyEvent(userId: Long, request: ModifyEventRequest): EventResponse {
        val event = eventRepository.findById(request.eventId)
            .orElseThrow { NoSuchElementException("Event not found") }

        if (event.creator?.id != userId) {
            throw IllegalArgumentException("You can only modify your own events")
        }

        val updatedEvent = event.copy(
            title = request.title ?: event.title,
            description = request.description ?: event.description,
            eventLocation = request.location ?: event.eventLocation,
            eventState = request.state ?: event.eventState,
            eventCountry = request.country ?: event.eventCountry,
            eventLatitude = request.latitude ?: event.eventLatitude,
            eventLongitude = request.longitude ?: event.eventLongitude,
            eventDateTime = request.eventDate?.let {
                LocalDateTime.parse(it, DateTimeFormatter.ISO_DATE_TIME)
            } ?: event.eventDateTime,
            startTime = request.startTime?.let { "${it.hour}:${it.minute}" } ?: event.startTime,
            endTime = request.endTime?.let { "${it.hour}:${it.minute}" } ?: event.endTime,
            categories = request.categories?.joinToString(",") ?: event.categories,
            images = request.images?.joinToString(",") ?: event.images,
            forSubscribersOnly = request.subscriberOnly ?: event.forSubscribersOnly,
            isFree = request.isFree ?: event.isFree,
            price = request.price ?: event.price,
            maxCapacity = request.maxCapacity ?: event.maxCapacity,
            updatedAt = LocalDateTime.now()
        )

        return toEventResponse(eventRepository.save(updatedEvent))
    }

    fun getEventById(eventId: Long): EventResponse {
        val event = eventRepository.findById(eventId)
            .orElseThrow { NoSuchElementException("Event not found") }
        return toEventResponse(event)
    }

    fun getEventsByCreator(creatorId: Long, pageable: Pageable): PageResponse<EventResponse> {
        val page = eventRepository.findByCreatorId(creatorId, pageable)
        return toPageResponse(page)
    }

    fun getEventsByCategories(categories: List<String>, pageable: Pageable): PageResponse<EventResponse> {
        // Search for events matching any of the categories
        val allEvents = categories.flatMap { category ->
            eventRepository.findByCategory(category, EventStatus.ACTIVE, pageable).content
        }.distinctBy { it.id }

        return PageResponse(
            content = allEvents.map { toEventResponse(it) },
            pageNumber = pageable.pageNumber,
            pageSize = pageable.pageSize,
            totalElements = allEvents.size.toLong(),
            totalPages = 1,
            isLast = true
        )
    }

    fun getCategories(): List<CategoryResponse> {
        return categoryRepository.findAll().map {
            CategoryResponse(
                id = it.id,
                name = it.name,
                description = it.description,
                iconUrl = it.iconUrl
            )
        }
    }

    @Transactional
    fun deleteEvent(userId: Long, eventId: Long): EventDeletedResponse {
        val event = eventRepository.findById(eventId)
            .orElseThrow { NoSuchElementException("Event not found") }

        if (event.creator?.id != userId) {
            throw IllegalArgumentException("You can only delete your own events")
        }

        eventRepository.delete(event)
        return EventDeletedResponse()
    }

    @Transactional
    fun saveEvent(request: SaveEventRequest): ApiResponse<String> {
        val user = userRepository.findById(request.userId)
            .orElseThrow { NoSuchElementException("User not found") }
        val event = eventRepository.findById(request.eventId)
            .orElseThrow { NoSuchElementException("Event not found") }

        if (user.savedEvents.contains(event)) {
            user.savedEvents.remove(event)
            userRepository.save(user)
            return ApiResponse.success("Event unsaved successfully")
        } else {
            user.savedEvents.add(event)
            userRepository.save(user)
            return ApiResponse.success("Event saved successfully")
        }
    }

    @Transactional
    fun rsvpEvent(request: RsvpEventRequest): ApiResponse<String> {
        val user = userRepository.findById(request.userId)
            .orElseThrow { NoSuchElementException("User not found") }
        val event = eventRepository.findById(request.eventId)
            .orElseThrow { NoSuchElementException("Event not found") }

        if (user.rsvpEvents.contains(event)) {
            user.rsvpEvents.remove(event)
            val updatedEvent = event.copy(currentAttendees = maxOf(0, event.currentAttendees - 1))
            eventRepository.save(updatedEvent)
            userRepository.save(user)
            return ApiResponse.success("RSVP cancelled successfully")
        } else {
            if (event.maxCapacity != null && event.currentAttendees >= event.maxCapacity) {
                return ApiResponse.error("Event is at full capacity")
            }
            user.rsvpEvents.add(event)
            val updatedEvent = event.copy(currentAttendees = event.currentAttendees + 1)
            eventRepository.save(updatedEvent)
            userRepository.save(user)
            return ApiResponse.success("RSVP successful")
        }
    }

    fun getUpcomingEvents(pageable: Pageable): PageResponse<EventResponse> {
        val page = eventRepository.findUpcomingEvents(pageable)
        return toPageResponse(page)
    }

    fun getNearbyEvents(latitude: Double, longitude: Double, radiusKm: Double, pageable: Pageable): PageResponse<EventResponse> {
        val page = eventRepository.findNearbyEvents(latitude, longitude, radiusKm, pageable)
        return toPageResponse(page)
    }

    fun toEventResponse(event: Event): EventResponse {
        val reviews = reviewRepository.findByEventId(event.id, PageRequest.of(0, 100))
        val avgRating = reviews.content.map { it.rating }.average().toFloat()

        return EventResponse(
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
            comments = event.comments.map { comment ->
                CommentResponse(
                    commentId = comment.id,
                    userId = comment.user?.id ?: 0,
                    fullName = "${comment.user?.firstName ?: ""} ${comment.user?.lastName ?: ""}".trim(),
                    content = comment.content,
                    commentDate = comment.createdAt.toString(),
                    likesCount = comment.likesCount,
                    profilePicture = comment.user?.profilePicture
                )
            },
            reviews = ReviewsResponse(
                averageRating = if (avgRating.isNaN()) 0f else avgRating,
                totalReviews = reviews.totalElements.toInt(),
                reviews = reviews.content.map { review ->
                    ReviewResponse(
                        reviewId = review.id,
                        reviewerName = "${review.reviewer?.firstName ?: ""} ${review.reviewer?.lastName ?: ""}".trim(),
                        rating = review.rating,
                        comment = review.comment,
                        datePosted = review.createdAt.toString(),
                        profileImageUrl = review.reviewer?.profilePicture
                    )
                }
            ),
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

    private fun toPageResponse(page: Page<Event>): PageResponse<EventResponse> {
        return PageResponse(
            content = page.content.map { toEventResponse(it) },
            pageNumber = page.number,
            pageSize = page.size,
            totalElements = page.totalElements,
            totalPages = page.totalPages,
            isLast = page.isLast
        )
    }
}
