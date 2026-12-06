
package com.teamflow.dashboard.dto;

import java.util.Map;

public record DashboardResponse(

        long totalEmployees,
        long totalDepartments,

        long totalProjects,
        Map<String, Long> projectStatusCounts,

        long totalTasks,
        Map<String, Long> taskStatusCounts,

        long totalLeaveRequests,
        Map<String, Long> leaveStatusCounts,

        long totalAttendanceRecords,
        Map<String, Long> attendanceStatusCounts,

        long myTasks,
        long myPendingTasks,
        long myUnreadNotifications

) {
}
