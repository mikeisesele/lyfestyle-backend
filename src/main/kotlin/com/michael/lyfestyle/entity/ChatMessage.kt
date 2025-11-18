package com.michael.lyfestyle.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "chat_messages")
data class ChatMessage(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id")
    val sender: User? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id")
    val receiver: User? = null,

    @Column(columnDefinition = "TEXT", nullable = false)
    val text: String = "",

    val isRead: Boolean = false,

    val timestamp: LocalDateTime = LocalDateTime.now()
)
