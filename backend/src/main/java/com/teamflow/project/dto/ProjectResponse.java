
package com.teamflow.project.dto;

import com.teamflow.entity.ProjectStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        ProjectStatus status,
        Long managerId,
        String managerName,
        LocalDateTime createdAt
) {
}
