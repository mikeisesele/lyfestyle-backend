package com.michael.lyfestyle.repository

import com.michael.lyfestyle.entity.Comment
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CommentRepository : JpaRepository<Comment, Long> {

    fun findByEventId(eventId: Long, pageable: Pageable): Page<Comment>

    fun findByUserId(userId: Long, pageable: Pageable): Page<Comment>

    fun countByEventId(eventId: Long): Long
}
