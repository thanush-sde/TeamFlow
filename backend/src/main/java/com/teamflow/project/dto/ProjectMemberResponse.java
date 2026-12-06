
package com.teamflow.project.dto;

import java.time.LocalDateTime;

public record ProjectMemberResponse(
        Long id,
        Long projectId,
        String projectName,
        Long employeeId,
        String employeeName,
        String employeeEmail,
        LocalDateTime assignedAt
) {
}
