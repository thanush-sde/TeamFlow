
package com.teamflow.notification.dto;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long announcementId,
        String title,
        String description,
        boolean read,
        LocalDateTime createdAt,
        LocalDateTime readAt
) {
}
