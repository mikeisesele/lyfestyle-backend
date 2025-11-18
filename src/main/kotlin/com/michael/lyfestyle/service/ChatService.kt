package com.michael.lyfestyle.service

import com.michael.lyfestyle.entity.ChatMessage
import com.michael.lyfestyle.repository.ChatMessageRepository
import com.michael.lyfestyle.repository.UserRepository
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ChatService(
    private val chatMessageRepository: ChatMessageRepository,
    private val userRepository: UserRepository
) {

    @Transactional
    fun sendMessage(senderId: Long, receiverId: Long, text: String): ChatMessage {
        val sender = userRepository.findById(senderId)
            .orElseThrow { NoSuchElementException("Sender not found") }
        val receiver = userRepository.findById(receiverId)
            .orElseThrow { NoSuchElementException("Receiver not found") }

        val message = ChatMessage(
            sender = sender,
            receiver = receiver,
            text = text
        )

        return chatMessageRepository.save(message)
    }

    fun getConversation(userId1: Long, userId2: Long, pageable: Pageable): List<ChatMessage> {
        return chatMessageRepository.findConversation(userId1, userId2, pageable).content
    }

    fun getUnreadMessages(userId: Long): List<ChatMessage> {
        return chatMessageRepository.findUnreadMessages(userId)
    }

    fun getUnreadCount(userId: Long): Long {
        return chatMessageRepository.countUnreadMessages(userId)
    }

    @Transactional
    fun markAsRead(senderId: Long, receiverId: Long) {
        chatMessageRepository.markMessagesAsRead(senderId, receiverId)
    }
}
