package com.michael.lyfestyle.entity

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false, unique = true)
    val email: String = "",

    @Column(nullable = false)
    val firstName: String = "",

    @Column(nullable = false)
    val lastName: String = "",

    val phoneNumber: String? = null,

    val dateOfBirth: LocalDate? = null,

    val bio: String? = null,

    val profilePicture: String? = null,

    val bannerImage: String? = null,

    // Location
    val latitude: Double? = null,
    val longitude: Double? = null,
    val state: String? = null,
    val country: String? = null,
    val address: String? = null,

    // Verification & Status
    val verified: Boolean = false,

    @Enumerated(EnumType.STRING)
    val status: UserStatus = UserStatus.ACTIVE,

    // Ratings
    val currentRatings: Float = 0f,
    val totalRatings: Int = 0,

    // Rating distribution (stored as JSON)
    @Column(columnDefinition = "TEXT")
    val ratingDistribution: String = """{"1":0,"2":0,"3":0,"4":0,"5":0}""",

    // Social media links
    val instagramUrl: String? = null,
    val twitterUrl: String? = null,
    val facebookUrl: String? = null,
    val websiteUrl: String? = null,

    // FCM token for push notifications
    val fcmToken: String? = null,

    // Timestamps
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now(),

    // Followers/Following relationships
    @ManyToMany
    @JoinTable(
        name = "user_followers",
        joinColumns = [JoinColumn(name = "user_id")],
        inverseJoinColumns = [JoinColumn(name = "follower_id")]
    )
    val followers: MutableSet<User> = mutableSetOf(),

    @ManyToMany(mappedBy = "followers")
    val following: MutableSet<User> = mutableSetOf(),

    // Saved events
    @ManyToMany
    @JoinTable(
        name = "saved_events",
        joinColumns = [JoinColumn(name = "user_id")],
        inverseJoinColumns = [JoinColumn(name = "event_id")]
    )
    val savedEvents: MutableSet<Event> = mutableSetOf(),

    // RSVP'd events
    @ManyToMany
    @JoinTable(
        name = "rsvp_events",
        joinColumns = [JoinColumn(name = "user_id")],
        inverseJoinColumns = [JoinColumn(name = "event_id")]
    )
    val rsvpEvents: MutableSet<Event> = mutableSetOf()
)

enum class UserStatus {
    ACTIVE,
    INACTIVE,
    SUSPENDED
}
