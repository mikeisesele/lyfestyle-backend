package com.michael.lyfestyle.repository

import com.michael.lyfestyle.entity.Review
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface ReviewRepository : JpaRepository<Review, Long> {

    fun findByOrganizerId(organizerId: Long, pageable: Pageable): Page<Review>

    fun findByReviewerId(reviewerId: Long, pageable: Pageable): Page<Review>

    fun findByEventId(eventId: Long, pageable: Pageable): Page<Review>

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.organizer.id = :organizerId")
    fun getAverageRatingForOrganizer(organizerId: Long): Double?

    @Query("SELECT COUNT(r) FROM Review r WHERE r.organizer.id = :organizerId")
    fun countByOrganizerId(organizerId: Long): Long

    @Query("SELECT r.rating, COUNT(r) FROM Review r WHERE r.organizer.id = :organizerId GROUP BY r.rating")
    fun getRatingDistribution(organizerId: Long): List<Array<Any>>
}
