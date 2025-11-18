package com.michael.lyfestyle.service

import com.michael.lyfestyle.dto.request.AddCommentRequest
import com.michael.lyfestyle.dto.request.LikeCommentRequest
import com.michael.lyfestyle.dto.response.ApiResponse
import com.michael.lyfestyle.dto.response.CommentResponse
import com.michael.lyfestyle.entity.Comment
import com.michael.lyfestyle.repository.CommentRepository
import com.michael.lyfestyle.repository.EventRepository
import com.michael.lyfestyle.repository.UserRepository
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CommentService(
    private val commentRepository: CommentRepository,
    private val eventRepository: EventRepository,
    private val userRepository: UserRepository
) {

    @Transactional
    fun addComment(eventId: Long, request: AddCommentRequest): CommentResponse {
        val user = userRepository.findById(request.userId)
            .orElseThrow { NoSuchElementException("User not found") }
        val event = eventRepository.findById(eventId)
            .orElseThrow { NoSuchElementException("Event not found") }

        val comment = Comment(
            content = request.content,
            user = user,
            event = event
        )

        val savedComment = commentRepository.save(comment)

        return CommentResponse(
            commentId = savedComment.id,
            userId = user.id,
            fullName = "${user.firstName} ${user.lastName}",
            content = savedComment.content,
            commentDate = savedComment.createdAt.toString(),
            likesCount = 0,
            profilePicture = user.profilePicture
        )
    }

    @Transactional
    fun likeComment(request: LikeCommentRequest): ApiResponse<String> {
        val user = userRepository.findById(request.userId)
            .orElseThrow { NoSuchElementException("User not found") }
        val comment = commentRepository.findById(request.commentId)
            .orElseThrow { NoSuchElementException("Comment not found") }

        if (comment.likedBy.contains(user)) {
            comment.likedBy.remove(user)
            val updatedComment = comment.copy(likesCount = maxOf(0, comment.likesCount - 1))
            commentRepository.save(updatedComment)
            return ApiResponse.success("Comment unliked")
        } else {
            comment.likedBy.add(user)
            val updatedComment = comment.copy(likesCount = comment.likesCount + 1)
            commentRepository.save(updatedComment)
            return ApiResponse.success("Comment liked")
        }
    }

    fun getCommentsForEvent(eventId: Long, pageable: Pageable): List<CommentResponse> {
        return commentRepository.findByEventId(eventId, pageable).content.map { comment ->
            CommentResponse(
                commentId = comment.id,
                userId = comment.user?.id ?: 0,
                fullName = "${comment.user?.firstName ?: ""} ${comment.user?.lastName ?: ""}".trim(),
                content = comment.content,
                commentDate = comment.createdAt.toString(),
                likesCount = comment.likesCount,
                profilePicture = comment.user?.profilePicture
            )
        }
    }
}
