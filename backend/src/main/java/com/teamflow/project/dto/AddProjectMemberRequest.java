
package com.teamflow.project.dto;

import jakarta.validation.constraints.NotNull;

public record AddProjectMemberRequest(

        @NotNull(message = "Employee ID is required")
        Long employeeId

) {
}
