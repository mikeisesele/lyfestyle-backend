package com.michael.lyfestyle.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty

data class CreateEventRequest(
    @field:NotBlank(message = "Title is required")
    val title: String,

    @field:NotBlank(message = "Description is required")
    val description: String,

    @field:NotBlank(message = "Location is required")
    val location: String,

    val state: String = "",
    val country: String = "",

    val latitude: Double = 0.0,
    val longitude: Double = 0.0,

    @field:NotBlank(message = "Event date is required")
    val eventDate: String,

    val startTime: StartTime = StartTime(),
    val endTime: EndTime = EndTime(),

    @field:NotEmpty(message = "At least one category is required")
    val categories: List<String>,

    val images: List<String> = emptyList(),

    val subscriberOnly: Boolean = false,

    val isFree: Boolean = true,
    val price: Double = 0.0,
    val currency: String = "USD",

    val maxCapacity: Int? = null,

    val organizerName: String = "",
    val organizerAddress: String? = null,
    val organizerPhoneNumber: String? = null
)

data class ModifyEventRequest(
    val eventId: Long,
    val title: String? = null,
    val description: String? = null,
    val location: String? = null,
    val state: String? = null,
    val country: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val eventDate: String? = null,
    val startTime: StartTime? = null,
    val endTime: EndTime? = null,
    val categories: List<String>? = null,
    val images: List<String>? = null,
    val subscriberOnly: Boolean? = null,
    val isFree: Boolean? = null,
    val price: Double? = null,
    val maxCapacity: Int? = null
)

data class StartTime(
    val hour: Int = 0,
    val minute: Int = 0
)

data class EndTime(
    val hour: Int = 0,
    val minute: Int = 0
)
