package com.michael.lyfestyle.websocket

import com.michael.lyfestyle.service.ChatService
import org.springframework.messaging.handler.annotation.DestinationVariable
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Controller
import java.time.LocalDateTime

@Controller
class ChatWebSocketController(
    private val messagingTemplate: SimpMessagingTemplate,
    private val chatService: ChatService
) {

    @MessageMapping("/chat.send/{receiverId}")
    fun sendMessage(
        @DestinationVariable receiverId: Long,
        @Payload message: ChatMessagePayload
    ) {
        // Save message to database
        val savedMessage = chatService.sendMessage(
            senderId = message.senderId,
            receiverId = receiverId,
            text = message.text
        )

        // Create response
        val response = ChatMessageResponse(
            id = savedMessage.id,
            senderId = message.senderId,
            receiverId = receiverId,
            text = message.text,
            timestamp = savedMessage.timestamp.toString(),
            isRead = false
        )

        // Send to receiver
        messagingTemplate.convertAndSendToUser(
            receiverId.toString(),
            "/queue/messages",
            response
        )

        // Send confirmation to sender
        messagingTemplate.convertAndSendToUser(
            message.senderId.toString(),
            "/queue/messages",
            response.copy(isRead = true)
        )
    }

    @MessageMapping("/chat.markRead/{senderId}")
    fun markAsRead(
        @DestinationVariable senderId: Long,
        @Payload payload: MarkReadPayload
    ) {
        chatService.markAsRead(senderId, payload.receiverId)

        // Notify sender that messages were read
        messagingTemplate.convertAndSendToUser(
            senderId.toString(),
            "/queue/read-receipt",
            ReadReceiptResponse(receiverId = payload.receiverId)
        )
    }

    @MessageMapping("/chat.typing/{receiverId}")
    fun typing(
        @DestinationVariable receiverId: Long,
        @Payload payload: TypingPayload
    ) {
        messagingTemplate.convertAndSendToUser(
            receiverId.toString(),
            "/queue/typing",
            TypingResponse(
                senderId = payload.senderId,
                isTyping = payload.isTyping
            )
        )
    }
}

data class ChatMessagePayload(
    val senderId: Long,
    val text: String
)

data class ChatMessageResponse(
    val id: Long,
    val senderId: Long,
    val receiverId: Long,
    val text: String,
    val timestamp: String,
    val isRead: Boolean
)

data class MarkReadPayload(
    val receiverId: Long
)

data class ReadReceiptResponse(
    val receiverId: Long
)

data class TypingPayload(
    val senderId: Long,
    val isTyping: Boolean
)

data class TypingResponse(
    val senderId: Long,
    val isTyping: Boolean
)
