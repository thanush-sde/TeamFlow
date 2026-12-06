
package com.teamflow.project.dto;

import com.teamflow.entity.TaskPriority;
import com.teamflow.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest(

        @NotBlank(message = "Task title is required")
        @Size(max = 150, message = "Task title cannot exceed 150 characters")
        String title,

        @Size(max = 1000, message = "Description cannot exceed 1000 characters")
        String description,

        TaskPriority priority,

        TaskStatus status,

        LocalDate dueDate,

        @NotNull(message = "Project ID is required")
        Long projectId,

        @NotNull(message = "Assigned employee ID is required")
        Long assignedEmployeeId

) {
}
