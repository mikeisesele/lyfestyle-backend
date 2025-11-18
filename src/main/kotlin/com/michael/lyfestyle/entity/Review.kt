package com.michael.lyfestyle.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "reviews")
data class Review(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val rating: Int = 0, // 1-5 stars

    @Column(columnDefinition = "TEXT")
    val comment: String = "",

    // Reviewer (user who posted the review)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    val reviewer: User? = null,

    // Organizer being reviewed
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organizer_id")
    val organizer: User? = null,

    // Optional: Associated event
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    val event: Event? = null,

    // Timestamps
    val createdAt: LocalDateTime = LocalDateTime.now()
)
