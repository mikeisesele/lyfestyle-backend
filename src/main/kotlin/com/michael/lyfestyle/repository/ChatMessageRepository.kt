package com.michael.lyfestyle.repository

import com.michael.lyfestyle.entity.ChatMessage
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface ChatMessageRepository : JpaRepository<ChatMessage, Long> {

    @Query("""
        SELECT m FROM ChatMessage m
        WHERE (m.sender.id = :userId1 AND m.receiver.id = :userId2)
        OR (m.sender.id = :userId2 AND m.receiver.id = :userId1)
        ORDER BY m.timestamp DESC
    """)
    fun findConversation(userId1: Long, userId2: Long, pageable: Pageable): Page<ChatMessage>

    @Query("""
        SELECT m FROM ChatMessage m
        WHERE m.receiver.id = :userId AND m.isRead = false
    """)
    fun findUnreadMessages(userId: Long): List<ChatMessage>

    @Query("SELECT COUNT(m) FROM ChatMessage m WHERE m.receiver.id = :userId AND m.isRead = false")
    fun countUnreadMessages(userId: Long): Long

    @Modifying
    @Query("""
        UPDATE ChatMessage m SET m.isRead = true
        WHERE m.receiver.id = :receiverId AND m.sender.id = :senderId AND m.isRead = false
    """)
    fun markMessagesAsRead(senderId: Long, receiverId: Long)
}
