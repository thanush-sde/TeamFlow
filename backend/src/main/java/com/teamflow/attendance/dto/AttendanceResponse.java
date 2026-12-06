
package com.teamflow.attendance.dto;

import com.teamflow.entity.AttendanceStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AttendanceResponse(
        Long id,
        Long employeeId,
        String employeeName,
        LocalDate attendanceDate,
        LocalDateTime checkInTime,
        LocalDateTime checkOutTime,
        Long workingMinutes,
        String workingHours,
        AttendanceStatus status
) {
}
