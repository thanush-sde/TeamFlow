
package com.teamflow.project.dto;

import java.time.LocalDateTime;

public record TaskActivityResponse(
        Long id,
        Long taskId,
        String action,
        String details,
        Long performedById,
        String performedByName,
        LocalDateTime createdAt
) {
}
