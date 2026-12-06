
package com.teamflow.project.dto;

import java.time.LocalDateTime;

public record TaskCommentResponse(
        Long id,
        Long taskId,
        String content,
        Long authorId,
        String authorName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
