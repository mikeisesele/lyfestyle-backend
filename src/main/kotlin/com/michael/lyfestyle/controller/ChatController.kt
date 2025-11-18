package com.michael.lyfestyle.controller

import com.michael.lyfestyle.dto.response.ApiResponse
import com.michael.lyfestyle.entity.ChatMessage
import com.michael.lyfestyle.service.ChatService
import org.springframework.data.domain.PageRequest
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/chat")
class ChatController(
    private val chatService: ChatService
) {

    @GetMapping("/conversation/{userId1}/{userId2}")
    fun getConversation(
        @PathVariable userId1: Long,
        @PathVariable userId2: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "50") size: Int
    ): ResponseEntity<ApiResponse<List<ChatMessageDto>>> {
        val pageable = PageRequest.of(page, size)
        val messages = chatService.getConversation(userId1, userId2, pageable)
        val response = messages.map { it.toDto() }
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @GetMapping("/unread/{userId}")
    fun getUnreadMessages(
        @PathVariable userId: Long
    ): ResponseEntity<ApiResponse<List<ChatMessageDto>>> {
        val messages = chatService.getUnreadMessages(userId)
        val response = messages.map { it.toDto() }
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @GetMapping("/unread-count/{userId}")
    fun getUnreadCount(
        @PathVariable userId: Long
    ): ResponseEntity<ApiResponse<Long>> {
        val count = chatService.getUnreadCount(userId)
        return ResponseEntity.ok(ApiResponse.success(count))
    }

    @PostMapping("/mark-read/{senderId}/{receiverId}")
    fun markAsRead(
        @PathVariable senderId: Long,
        @PathVariable receiverId: Long
    ): ResponseEntity<ApiResponse<String>> {
        chatService.markAsRead(senderId, receiverId)
        return ResponseEntity.ok(ApiResponse.success("Messages marked as read"))
    }
}

data class ChatMessageDto(
    val id: Long,
    val senderId: Long,
    val receiverId: Long,
    val text: String,
    val timestamp: String,
    val isRead: Boolean
)

fun ChatMessage.toDto() = ChatMessageDto(
    id = id,
    senderId = sender?.id ?: 0,
    receiverId = receiver?.id ?: 0,
    text = text,
    timestamp = timestamp.toString(),
    isRead = isRead
)
