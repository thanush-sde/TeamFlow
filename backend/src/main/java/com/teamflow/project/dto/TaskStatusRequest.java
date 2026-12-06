
package com.teamflow.project.dto;

import com.teamflow.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusRequest(

        @NotNull(message = "Task status is required")
        TaskStatus status

) {
}
