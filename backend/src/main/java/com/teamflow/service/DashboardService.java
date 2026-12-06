
package com.teamflow.service;

import com.teamflow.dashboard.dto.DashboardResponse;
import com.teamflow.entity.*;
import com.teamflow.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final LeaveRepository leaveRepository;
    private final AttendanceRepository attendanceRepository;
    private final NotificationRepository notificationRepository;

    public DashboardService(
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            LeaveRepository leaveRepository,
            AttendanceRepository attendanceRepository,
            NotificationRepository notificationRepository) {

        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.leaveRepository = leaveRepository;
        this.attendanceRepository = attendanceRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(User user) {


        long totalEmployees = employeeRepository.count();
        long totalDepartments = departmentRepository.count();

        long totalProjects = projectRepository.count();
        long totalTasks = taskRepository.count();

        long totalLeaveRequests = leaveRepository.count();
        long totalAttendanceRecords = attendanceRepository.count();

        Map<String, Long> projectStatusCounts =
                getStatusCounts(
                        ProjectStatus.values(),
                        projectRepository::countByStatus
                );

        // Task status counts
        Map<String, Long> taskStatusCounts =
                getStatusCounts(
                        TaskStatus.values(),
                        taskRepository::countByStatus
                );

        Map<String, Long> leaveStatusCounts =
                getStatusCounts(
                        LeaveStatus.values(),
                        leaveRepository::countByStatus
                );


        Map<String, Long> attendanceStatusCounts =
                getStatusCounts(
                        AttendanceStatus.values(),
                        attendanceRepository::countByStatus
                );

        Employee employee = employeeRepository
                .findByEmailIgnoreCase(user.getEmail())
                .orElse(null);

        long myTasks = 0;
        long myPendingTasks = 0;

        if (employee != null) {

            myTasks = taskRepository
                    .countByAssignedEmployee_Id(employee.getId());

            myPendingTasks = taskRepository
                    .countByAssignedEmployee_IdAndStatusNot(
                            employee.getId(),
                            TaskStatus.COMPLETED
                    );
        }


        long unreadNotifications =
                notificationRepository.countByUser_IdAndReadFalse(
                        user.getId()
                );

        return new DashboardResponse(
                totalEmployees,
                totalDepartments,

                totalProjects,
                projectStatusCounts,

                totalTasks,
                taskStatusCounts,

                totalLeaveRequests,
                leaveStatusCounts,

                totalAttendanceRecords,
                attendanceStatusCounts,

                myTasks,
                myPendingTasks,
                unreadNotifications
        );
    }

    private <T extends Enum<T>> Map<String, Long> getStatusCounts(
            T[] statuses,
            Function<T, Long> countFunction) {

        Map<String, Long> counts = new LinkedHashMap<>();

        for (T status : statuses) {
            counts.put(
                    status.name(),
                    countFunction.apply(status)
            );
        }

        return counts;
    }
}
