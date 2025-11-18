package com.michael.lyfestyle.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "events")
data class Event(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val title: String = "",

    @Column(columnDefinition = "TEXT")
    val description: String = "",

    // Location
    val eventLocation: String = "",
    val eventState: String = "",
    val eventCountry: String = "",
    val eventLatitude: Double = 0.0,
    val eventLongitude: Double = 0.0,

    // Date and Time
    val eventDateTime: LocalDateTime = LocalDateTime.now(),
    val startTime: String = "",
    val endTime: String = "",

    // Organizer info
    val organizerName: String = "",
    val organizerAddress: String? = null,
    val organizerPhoneNumber: String? = null,

    // Access control
    val forSubscribersOnly: Boolean = false,

    // Categories stored as comma-separated string
    @Column(columnDefinition = "TEXT")
    val categories: String = "",

    // Images stored as comma-separated URLs
    @Column(columnDefinition = "TEXT")
    val images: String = "",

    // Pricing
    val isFree: Boolean = true,
    val price: Double = 0.0,
    val currency: String = "USD",

    // Capacity
    val maxCapacity: Int? = null,
    val currentAttendees: Int = 0,

    // Status
    @Enumerated(EnumType.STRING)
    val status: EventStatus = EventStatus.ACTIVE,

    // Creator relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id")
    val creator: User? = null,

    // Comments
    @OneToMany(mappedBy = "event", cascade = [CascadeType.ALL], orphanRemoval = true)
    val comments: MutableList<Comment> = mutableListOf(),

    // Timestamps
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class EventStatus {
    ACTIVE,
    CANCELLED,
    COMPLETED,
    DRAFT
}
