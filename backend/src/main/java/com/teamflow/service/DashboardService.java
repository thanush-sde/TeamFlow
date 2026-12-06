
package com.teamflow.service;

import com.teamflow.dashboard.dto.DashboardResponse;
import com.teamflow.entity.*;
import com.teamflow.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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

        var employees = employeeRepository.findAll();
        var departments = departmentRepository.findAll();
        var projects = projectRepository.findAll();
        var tasks = taskRepository.findAll();
        var leaves = leaveRepository.findAll();
        var attendanceRecords = attendanceRepository.findAll();

        Map<String, Long> projectStatusCounts =
                countByStatus(
                        projects.stream()
                                .map(Project::getStatus)
                                .toList(),
                        ProjectStatus.values()
                );

        Map<String, Long> taskStatusCounts =
                countByStatus(
                        tasks.stream()
                                .map(Task::getStatus)
                                .toList(),
                        TaskStatus.values()
                );

        Map<String, Long> leaveStatusCounts =
                countByStatus(
                        leaves.stream()
                                .map(LeaveRequest::getStatus)
                                .toList(),
                        LeaveStatus.values()
                );

        Map<String, Long> attendanceStatusCounts =
                countByStatus(
                        attendanceRecords.stream()
                                .map(Attendance::getStatus)
                                .toList(),
                        AttendanceStatus.values()
                );

        Employee loggedInEmployee = employees.stream()
                .filter(employee ->
                        employee.getEmail().equalsIgnoreCase(
                                user.getEmail()))
                .findFirst()
                .orElse(null);

        long myTasks = 0;
        long myPendingTasks = 0;

        if (loggedInEmployee != null) {
            var employeeTasks = tasks.stream()
                    .filter(task ->
                            task.getAssignedEmployee().getId()
                                    .equals(loggedInEmployee.getId()))
                    .toList();

            myTasks = employeeTasks.size();

            myPendingTasks = employeeTasks.stream()
                    .filter(task ->
                            task.getStatus() != TaskStatus.COMPLETED)
                    .count();
        }

        long unreadNotifications =
                notificationRepository.countByUser_IdAndReadFalse(
                        user.getId()
                );

        return new DashboardResponse(
                employees.size(),
                departments.size(),

                projects.size(),
                projectStatusCounts,

                tasks.size(),
                taskStatusCounts,

                leaves.size(),
                leaveStatusCounts,

                attendanceRecords.size(),
                attendanceStatusCounts,

                myTasks,
                myPendingTasks,
                unreadNotifications
        );
    }

    private <T extends Enum<T>> Map<String, Long> countByStatus(
            java.util.List<T> records,
            T[] statuses) {

        Map<String, Long> counts = records.stream()
                .filter(java.util.Objects::nonNull)
                .map(Enum::name)
                .collect(Collectors.groupingBy(
                        Function.identity(),
                        Collectors.counting()
                ));

        return Arrays.stream(statuses)
                .collect(Collectors.toMap(
                        Enum::name,
                        status -> counts.getOrDefault(
                                status.name(), 0L)
                ));
    }
}
