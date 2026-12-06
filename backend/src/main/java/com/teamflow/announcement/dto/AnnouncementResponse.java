
package com.teamflow.announcement.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AnnouncementResponse(
        Long id,
        String title,
        String description,
        LocalDate expiryDate,
        Long departmentId,
        String departmentName,
        String createdBy,
        LocalDateTime createdAt
) {
}
