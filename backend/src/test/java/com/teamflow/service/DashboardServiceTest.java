
package com.teamflow.service;

import com.teamflow.dashboard.dto.DashboardResponse;
import com.teamflow.entity.*;
import com.teamflow.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private LeaveRepository leaveRepository;

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private User user;

    @InjectMocks
    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {

        lenient().when(user.getEmail())
                .thenReturn("employee@test.com");

        lenient().when(user.getId())
                .thenReturn(1L);

        lenient().when(employeeRepository.count())
                .thenReturn(10L);

        lenient().when(departmentRepository.count())
                .thenReturn(3L);

        lenient().when(projectRepository.count())
                .thenReturn(5L);

        lenient().when(taskRepository.count())
                .thenReturn(20L);

        lenient().when(leaveRepository.count())
                .thenReturn(8L);

        lenient().when(attendanceRepository.count())
                .thenReturn(15L);
    }

    @Test
    void getDashboardShouldReturnCorrectTotalCounts() {

        DashboardResponse response =
                dashboardService.getDashboard(user);

        assertEquals(10L, response.totalEmployees());
        assertEquals(3L, response.totalDepartments());
        assertEquals(5L, response.totalProjects());
        assertEquals(20L, response.totalTasks());
        assertEquals(8L, response.totalLeaveRequests());
        assertEquals(15L, response.totalAttendanceRecords());
    }

    @Test
    void getDashboardShouldReturnProjectStatusCounts() {

        when(projectRepository.countByStatus(ProjectStatus.PLANNING))
                .thenReturn(2L);

        DashboardResponse response =
                dashboardService.getDashboard(user);

        assertEquals(
                2L,
                response.projectStatusCounts().get("PLANNING")
        );

        assertTrue(
                response.projectStatusCounts()
                        .containsKey(ProjectStatus.IN_PROGRESS.name())
        );
    }

    @Test
    void getDashboardShouldReturnTaskStatusCounts() {

        when(taskRepository.countByStatus(TaskStatus.TODO))
                .thenReturn(4L);

        DashboardResponse response =
                dashboardService.getDashboard(user);

        assertEquals(
                4L,
                response.taskStatusCounts().get("TODO")
        );

        assertTrue(
                response.taskStatusCounts()
                        .containsKey(TaskStatus.COMPLETED.name())
        );
    }

    @Test
    void getDashboardShouldReturnLeaveStatusCounts() {

        when(leaveRepository.countByStatus(LeaveStatus.PENDING))
                .thenReturn(3L);

        DashboardResponse response =
                dashboardService.getDashboard(user);

        assertEquals(
                3L,
                response.leaveStatusCounts().get("PENDING")
        );

        assertTrue(
                response.leaveStatusCounts()
                        .containsKey(LeaveStatus.APPROVED.name())
        );
    }

    @Test
    void getDashboardShouldReturnAttendanceStatusCounts() {

        when(attendanceRepository.countByStatus(AttendanceStatus.PRESENT))
                .thenReturn(12L);

        DashboardResponse response =
                dashboardService.getDashboard(user);

        assertEquals(
                12L,
                response.attendanceStatusCounts().get("PRESENT")
        );

        assertTrue(
                response.attendanceStatusCounts()
                        .containsKey(AttendanceStatus.PRESENT.name())
        );
    }

    @Test
    void getDashboardShouldReturnPersonalTaskCounts() {

        Employee employee = mock(Employee.class);

        when(employee.getId()).thenReturn(10L);

        when(employeeRepository.findByEmailIgnoreCase(
                "employee@test.com"
        )).thenReturn(Optional.of(employee));

        when(taskRepository.countByAssignedEmployee_Id(10L))
                .thenReturn(5L);

        when(taskRepository.countByAssignedEmployee_IdAndStatusNot(
                10L, TaskStatus.COMPLETED
        )).thenReturn(3L);

        DashboardResponse response =
                dashboardService.getDashboard(user);

        assertEquals(5L, response.myTasks());
        assertEquals(3L, response.myPendingTasks());
    }

    @Test
    void getDashboardShouldReturnUnreadNotificationCount() {

        when(notificationRepository.countByUser_IdAndReadFalse(1L))
                .thenReturn(4L);

        DashboardResponse response =
                dashboardService.getDashboard(user);

        assertEquals(4L, response.myUnreadNotifications());
    }

    @Test
    void getDashboardShouldReturnZeroPersonalTasksWhenEmployeeNotFound() {

        when(employeeRepository.findByEmailIgnoreCase(
                "employee@test.com"
        )).thenReturn(Optional.empty());

        DashboardResponse response =
                dashboardService.getDashboard(user);

        assertEquals(0L, response.myTasks());
        assertEquals(0L, response.myPendingTasks());

        verify(taskRepository, never())
                .countByAssignedEmployee_Id(anyLong());

        verify(taskRepository, never())
                .countByAssignedEmployee_IdAndStatusNot(
                        anyLong(), any(TaskStatus.class)
                );
    }
}
