
package com.teamflow.project.dto;

import com.teamflow.entity.TaskPriority;
import com.teamflow.entity.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskPriority priority,
        TaskStatus status,
        LocalDate dueDate,
        Long projectId,
        String projectName,
        Long assignedEmployeeId,
        String assignedEmployeeName,
        LocalDateTime createdAt
) {
}
