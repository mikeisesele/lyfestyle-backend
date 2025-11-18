package com.michael.lyfestyle.dto.request

import jakarta.validation.constraints.NotBlank

data class AddCommentRequest(
    val userId: Long,

    @field:NotBlank(message = "Content is required")
    val content: String
)

data class LikeCommentRequest(
    val userId: Long,
    val commentId: Long
)
