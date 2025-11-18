package com.michael.lyfestyle.controller

import com.michael.lyfestyle.dto.request.AddCommentRequest
import com.michael.lyfestyle.dto.request.LikeCommentRequest
import com.michael.lyfestyle.dto.response.ApiResponse
import com.michael.lyfestyle.dto.response.CommentResponse
import com.michael.lyfestyle.service.CommentService
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/comment")
class CommentController(
    private val commentService: CommentService
) {

    @PostMapping("/{eventId}")
    fun addComment(
        @PathVariable eventId: Long,
        @Valid @RequestBody request: AddCommentRequest
    ): ResponseEntity<ApiResponse<CommentResponse>> {
        val response = commentService.addComment(eventId, request)
        return ResponseEntity.ok(ApiResponse.success(response, "Comment added successfully"))
    }

    @PostMapping("/like-comment")
    fun likeComment(@Valid @RequestBody request: LikeCommentRequest): ResponseEntity<ApiResponse<String>> {
        val response = commentService.likeComment(request)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/event/{eventId}")
    fun getCommentsForEvent(
        @PathVariable eventId: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<ApiResponse<List<CommentResponse>>> {
        val pageable = PageRequest.of(page, size)
        val response = commentService.getCommentsForEvent(eventId, pageable)
        return ResponseEntity.ok(ApiResponse.success(response))
    }
}
