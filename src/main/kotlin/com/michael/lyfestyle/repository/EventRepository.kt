package com.michael.lyfestyle.repository

import com.michael.lyfestyle.entity.Event
import com.michael.lyfestyle.entity.EventStatus
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface EventRepository : JpaRepository<Event, Long> {

    fun findByCreatorId(creatorId: Long, pageable: Pageable): Page<Event>

    fun findByCreatorIdAndStatus(creatorId: Long, status: EventStatus): List<Event>

    @Query("SELECT e FROM Event e WHERE e.categories LIKE %:category% AND e.status = :status")
    fun findByCategory(category: String, status: EventStatus, pageable: Pageable): Page<Event>

    @Query("""
        SELECT e FROM Event e
        WHERE e.status = :status
        AND (:category IS NULL OR e.categories LIKE %:category%)
        ORDER BY e.eventDateTime DESC
    """)
    fun findByFilters(
        status: EventStatus,
        category: String?,
        pageable: Pageable
    ): Page<Event>

    @Query("""
        SELECT e FROM Event e
        WHERE e.status = 'ACTIVE'
        AND e.eventDateTime >= CURRENT_TIMESTAMP
        ORDER BY e.eventDateTime ASC
    """)
    fun findUpcomingEvents(pageable: Pageable): Page<Event>

    @Query("""
        SELECT e FROM Event e
        WHERE e.status = 'ACTIVE'
        AND (
            6371 * acos(
                cos(radians(:latitude)) * cos(radians(e.eventLatitude)) *
                cos(radians(e.eventLongitude) - radians(:longitude)) +
                sin(radians(:latitude)) * sin(radians(e.eventLatitude))
            )
        ) <= :radiusKm
        ORDER BY e.eventDateTime ASC
    """)
    fun findNearbyEvents(latitude: Double, longitude: Double, radiusKm: Double, pageable: Pageable): Page<Event>
}
