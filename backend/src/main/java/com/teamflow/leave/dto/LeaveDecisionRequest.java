
package com.teamflow.leave.dto;

import com.teamflow.entity.LeaveStatus;
import jakarta.validation.constraints.NotNull;

public record LeaveDecisionRequest(

        @NotNull(message = "Decision is required")
        LeaveStatus status

) {
}
