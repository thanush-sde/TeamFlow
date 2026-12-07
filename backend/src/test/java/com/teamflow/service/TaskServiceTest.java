
package com.teamflow.service;

import com.teamflow.entity.*;
import com.teamflow.project.dto.TaskRequest;
import com.teamflow.project.dto.TaskResponse;
import com.teamflow.repository.EmployeeRepository;
import com.teamflow.repository.ProjectMemberRepository;
import com.teamflow.repository.ProjectRepository;
import com.teamflow.repository.TaskActivityRepository;
import com.teamflow.repository.TaskCommentRepository;
import com.teamflow.repository.TaskRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @Mock
    private TaskActivityService activityService;

    @Mock
    private TaskCommentRepository commentRepository;

    @Mock
    private TaskActivityRepository activityRepository;

    @Mock
    private ProjectAccessService projectAccessService;

    @InjectMocks
    private TaskService taskService;

    private Project project;
    private Employee employee;
    private Task task;
    private TaskRequest request;
    private User loggedInUser;

    @BeforeEach
    void setUp() {

        project = new Project();
        project.setId(1L);
        project.setName("TeamFlow");

        employee = new Employee();
        employee.setId(10L);
        employee.setFirstName("Thanush");
        employee.setLastName("K");
        employee.setEmail("thanush@example.com");

        task = new Task();
        task.setId(100L);
        task.setTitle("Implement login");
        task.setDescription("Implement JWT login");
        task.setPriority(TaskPriority.HIGH);
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setDueDate(LocalDate.of(2026, 12, 31));
        task.setProject(project);
        task.setAssignedEmployee(employee);

        request = new TaskRequest(
                " Implement login ",
                "Implement JWT login",
                TaskPriority.HIGH,
                TaskStatus.IN_PROGRESS,
                LocalDate.of(2026, 12, 31),
                1L,
                10L
        );

        loggedInUser = mock(User.class);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        loggedInUser,
                        null,
                        List.of()
                )
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createTaskSuccessfully() {

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(employeeRepository.findById(10L))
                .thenReturn(Optional.of(employee));

        when(projectMemberRepository
                .existsByProject_IdAndEmployee_Id(1L, 10L))
                .thenReturn(true);

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task saved = invocation.getArgument(0);
                    saved.setId(100L);
                    return saved;
                });

        TaskResponse response = taskService.createTask(request);

        assertEquals(100L, response.id());
        assertEquals("Implement login", response.title());
        assertEquals(TaskPriority.HIGH, response.priority());
        assertEquals(TaskStatus.IN_PROGRESS, response.status());
        assertEquals(1L, response.projectId());
        assertEquals("TeamFlow", response.projectName());
        assertEquals(10L, response.assignedEmployeeId());
        assertEquals("Thanush K", response.assignedEmployeeName());

        verify(projectAccessService)
                .checkProjectManagementAccess(1L);

        verify(activityService).record(
                any(Task.class),
                eq(loggedInUser),
                eq("TASK_CREATED"),
                eq("Task created: Implement login")
        );
    }

    @Test
    void createTaskUsesDefaultPriorityAndStatusWhenNull() {

        TaskRequest defaultRequest = new TaskRequest(
                "New task",
                "Task description",
                null,
                null,
                LocalDate.of(2026, 12, 31),
                1L,
                10L
        );

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(employeeRepository.findById(10L))
                .thenReturn(Optional.of(employee));

        when(projectMemberRepository
                .existsByProject_IdAndEmployee_Id(1L, 10L))
                .thenReturn(true);

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response =
                taskService.createTask(defaultRequest);

        assertEquals(TaskPriority.MEDIUM, response.priority());
        assertEquals(TaskStatus.TODO, response.status());
    }

    @Test
    void createTaskThrowsExceptionWhenProjectNotFound() {

        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        TaskRequest invalidRequest = new TaskRequest(
                "Task",
                "Description",
                TaskPriority.LOW,
                TaskStatus.TODO,
                LocalDate.now(),
                99L,
                10L
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.createTask(invalidRequest)
        );

        verify(taskRepository, never()).save(any());
    }

    @Test
    void createTaskThrowsExceptionWhenEmployeeNotFound() {

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(employeeRepository.findById(99L))
                .thenReturn(Optional.empty());

        TaskRequest invalidRequest = new TaskRequest(
                "Task",
                "Description",
                TaskPriority.LOW,
                TaskStatus.TODO,
                LocalDate.now(),
                1L,
                99L
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.createTask(invalidRequest)
        );

        verify(taskRepository, never()).save(any());
    }

    @Test
    void createTaskThrowsExceptionWhenEmployeeIsNotProjectMember() {

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(employeeRepository.findById(10L))
                .thenReturn(Optional.of(employee));

        when(projectMemberRepository
                .existsByProject_IdAndEmployee_Id(1L, 10L))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.createTask(request)
        );

        verify(taskRepository, never()).save(any());
    }

    @Test
    void getProjectTasksSuccessfully() {

        when(taskRepository
                .findAllByProject_IdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(task));

        List<TaskResponse> responses =
                taskService.getProjectTasks(1L);

        assertEquals(1, responses.size());
        assertEquals("Implement login", responses.get(0).title());
        assertEquals("Thanush K",
                responses.get(0).assignedEmployeeName());

        verify(projectAccessService).checkProjectAccess(1L);
    }

    @Test
    void getEmployeeTasksSuccessfully() {

        when(employeeRepository.existsById(10L))
                .thenReturn(true);

        when(taskRepository
                .findAllByAssignedEmployee_IdOrderByCreatedAtDesc(10L))
                .thenReturn(List.of(task));

        List<TaskResponse> responses =
                taskService.getEmployeeTasks(10L);

        assertEquals(1, responses.size());
        assertEquals("Implement login", responses.get(0).title());
    }

    @Test
    void getEmployeeTasksThrowsExceptionWhenEmployeeNotFound() {

        when(employeeRepository.existsById(99L))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.getEmployeeTasks(99L)
        );

        verify(taskRepository, never())
                .findAllByAssignedEmployee_IdOrderByCreatedAtDesc(any());
    }

    @Test
    void updateTaskSuccessfully() {

        when(taskRepository.findById(100L))
                .thenReturn(Optional.of(task));

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(employeeRepository.findById(10L))
                .thenReturn(Optional.of(employee));

        when(projectMemberRepository
                .existsByProject_IdAndEmployee_Id(1L, 10L))
                .thenReturn(true);

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response =
                taskService.updateTask(100L, request);

        assertEquals("Implement login", response.title());
        assertEquals(TaskPriority.HIGH, response.priority());
        assertEquals(TaskStatus.IN_PROGRESS, response.status());

        verify(projectAccessService, times(2))
                .checkProjectManagementAccess(1L);

        verify(activityService).record(
                any(Task.class),
                eq(loggedInUser),
                eq("TASK_UPDATED"),
                eq("Task details updated")
        );
    }

    @Test
    void updateTaskStatusSuccessfully() {

        when(taskRepository.findById(100L))
                .thenReturn(Optional.of(task));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response =
                taskService.updateTaskStatus(100L, TaskStatus.COMPLETED);

        assertEquals(TaskStatus.COMPLETED, response.status());

        verify(activityService).record(
                any(Task.class),
                eq(loggedInUser),
                eq("STATUS_CHANGED"),
                eq("Task status changed from IN_PROGRESS to COMPLETED")
        );
    }

    @Test
    void updateTaskStatusDoesNotRecordActivityWhenStatusIsUnchanged() {

        when(taskRepository.findById(100L))
                .thenReturn(Optional.of(task));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response =
                taskService.updateTaskStatus(100L, TaskStatus.IN_PROGRESS);

        assertEquals(TaskStatus.IN_PROGRESS, response.status());

        verify(activityService, never()).record(
                any(Task.class),
                any(User.class),
                anyString(),
                anyString()
        );
    }

    @Test
    void deleteTaskSuccessfully() {

        when(taskRepository.findById(100L))
                .thenReturn(Optional.of(task));

        taskService.deleteTask(100L);

        verify(projectAccessService)
                .checkProjectManagementAccess(1L);

        verify(commentRepository).deleteAllByTask_Id(100L);
        verify(activityRepository).deleteAllByTask_Id(100L);
        verify(taskRepository).delete(task);
    }

    @Test
    void deleteTaskThrowsExceptionWhenTaskNotFound() {

        when(taskRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> taskService.deleteTask(999L)
        );

        verify(taskRepository, never()).delete(any());
        verify(commentRepository, never()).deleteAllByTask_Id(any());
        verify(activityRepository, never()).deleteAllByTask_Id(any());
    }
}
