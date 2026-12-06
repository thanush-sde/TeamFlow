
package com.teamflow.leave.dto;

import com.teamflow.entity.LeaveType;

public record LeaveBalanceResponse(
        Long employeeId,
        String employeeName,
        LeaveType leaveType,
        int year,
        int totalDays,
        int usedDays,
        int remainingDays
) {}
