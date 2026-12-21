package com.utkalcampus.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CommentResponse(
        Long id,
        String content,
        String authorName,
        String replyToName,
        Long parentCommentId,
        List<CommentResponse> replies,
        LocalDateTime createdAt
) {
}
