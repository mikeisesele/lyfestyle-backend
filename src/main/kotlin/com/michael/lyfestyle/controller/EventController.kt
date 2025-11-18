package com.michael.lyfestyle.controller

import com.michael.lyfestyle.dto.request.CreateEventRequest
import com.michael.lyfestyle.dto.request.ModifyEventRequest
import com.michael.lyfestyle.dto.response.*
import com.michael.lyfestyle.security.CurrentUser
import com.michael.lyfestyle.service.EventService
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/event")
class EventController(
    private val eventService: EventService
) {

    @PostMapping("/create-event")
    fun createEvent(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: CreateEventRequest
    ): ResponseEntity<ApiResponse<EventCreatedResponse>> {
        val userId = (userDetails as CurrentUser).userId
        val response = eventService.createEvent(userId, request)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @PatchMapping("/modify-event")
    fun modifyEvent(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: ModifyEventRequest
    ): ResponseEntity<ApiResponse<EventResponse>> {
        val userId = (userDetails as CurrentUser).userId
        val response = eventService.modifyEvent(userId, request)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @GetMapping("/{eventId}")
    fun getEvent(@PathVariable eventId: Long): ResponseEntity<ApiResponse<EventResponse>> {
        val response = eventService.getEventById(eventId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @GetMapping("/creator/{creatorId}")
    fun getEventsByCreator(
        @PathVariable creatorId: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<ApiResponse<PageResponse<EventResponse>>> {
        val pageable = PageRequest.of(page, size)
        val response = eventService.getEventsByCreator(creatorId, pageable)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @GetMapping("/by-categories")
    fun getEventsByCategories(
        @RequestParam categories: List<String>,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<ApiResponse<PageResponse<EventResponse>>> {
        val pageable = PageRequest.of(page, size)
        val response = eventService.getEventsByCategories(categories, pageable)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @GetMapping("/categories")
    fun getCategories(): ResponseEntity<ApiResponse<List<CategoryResponse>>> {
        val response = eventService.getCategories()
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @DeleteMapping("/delete-event/{eventId}")
    fun deleteEvent(
        @AuthenticationPrincipal userDetails: UserDetails,
        @PathVariable eventId: Long
    ): ResponseEntity<ApiResponse<EventDeletedResponse>> {
        val userId = (userDetails as CurrentUser).userId
        val response = eventService.deleteEvent(userId, eventId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @GetMapping("/upcoming")
    fun getUpcomingEvents(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<ApiResponse<PageResponse<EventResponse>>> {
        val pageable = PageRequest.of(page, size)
        val response = eventService.getUpcomingEvents(pageable)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @GetMapping("/nearby")
    fun getNearbyEvents(
        @RequestParam latitude: Double,
        @RequestParam longitude: Double,
        @RequestParam(defaultValue = "50.0") radiusKm: Double,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<ApiResponse<PageResponse<EventResponse>>> {
        val pageable = PageRequest.of(page, size)
        val response = eventService.getNearbyEvents(latitude, longitude, radiusKm, pageable)
        return ResponseEntity.ok(ApiResponse.success(response))
    }
}
