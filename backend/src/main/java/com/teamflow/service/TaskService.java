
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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final EmployeeRepository employeeRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TaskActivityService activityService;
    private final TaskCommentRepository commentRepository;
    private final TaskActivityRepository activityRepository;
    private final ProjectAccessService projectAccessService;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            EmployeeRepository employeeRepository,
            ProjectMemberRepository projectMemberRepository,
            TaskActivityService activityService,
            TaskCommentRepository commentRepository,
            TaskActivityRepository activityRepository,
            ProjectAccessService projectAccessService) {

        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.employeeRepository = employeeRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.activityService = activityService;
        this.commentRepository = commentRepository;
        this.activityRepository = activityRepository;
        this.projectAccessService = projectAccessService;
    }

    @Transactional
    public TaskResponse createTask(TaskRequest request) {

        Project project = findProject(request.projectId());

        projectAccessService.checkProjectManagementAccess(
                project.getId()
        );

        Employee employee = findEmployee(request.assignedEmployeeId());

        validateProjectMember(project.getId(), employee.getId());

        Task task = new Task();
        task.setTitle(request.title().trim());
        task.setDescription(request.description());

        task.setPriority(
                request.priority() == null
                        ? TaskPriority.MEDIUM
                        : request.priority()
        );

        task.setStatus(
                request.status() == null
                        ? TaskStatus.TODO
                        : request.status()
        );

        task.setDueDate(request.dueDate());
        task.setProject(project);
        task.setAssignedEmployee(employee);

        Task saved = taskRepository.save(task);

        activityService.record(
                saved,
                getLoggedInUser(),
                "TASK_CREATED",
                "Task created: " + saved.getTitle()
        );

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getProjectTasks(Long projectId) {

        projectAccessService.checkProjectAccess(projectId);

        return taskRepository
                .findAllByProject_IdOrderByCreatedAtDesc(projectId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getEmployeeTasks(Long employeeId) {

        if (!employeeRepository.existsById(employeeId)) {
            throw new IllegalArgumentException("Employee not found");
        }

        return taskRepository
                .findAllByAssignedEmployee_IdOrderByCreatedAtDesc(employeeId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TaskResponse updateTask(Long taskId, TaskRequest request) {

        Task task = findTask(taskId);

        projectAccessService.checkProjectManagementAccess(
                task.getProject().getId()
        );

        Project project = findProject(request.projectId());

        projectAccessService.checkProjectManagementAccess(
                project.getId()
        );

        Employee employee = findEmployee(request.assignedEmployeeId());

        validateProjectMember(project.getId(), employee.getId());

        task.setTitle(request.title().trim());
        task.setDescription(request.description());

        task.setPriority(
                request.priority() == null
                        ? TaskPriority.MEDIUM
                        : request.priority()
        );

        task.setStatus(
                request.status() == null
                        ? task.getStatus()
                        : request.status()
        );

        task.setDueDate(request.dueDate());
        task.setProject(project);
        task.setAssignedEmployee(employee);

        Task updated = taskRepository.save(task);

        activityService.record(
                updated,
                getLoggedInUser(),
                "TASK_UPDATED",
                "Task details updated"
        );

        return toResponse(updated);
    }

    @Transactional
    public TaskResponse updateTaskStatus(
            Long taskId,
            TaskStatus status) {

        Task task = findTask(taskId);

        projectAccessService.checkProjectManagementAccess(
                task.getProject().getId()
        );

        TaskStatus oldStatus = task.getStatus();

        task.setStatus(status);

        Task updated = taskRepository.save(task);

        if (oldStatus != status) {
            activityService.record(
                    updated,
                    getLoggedInUser(),
                    "STATUS_CHANGED",
                    "Task status changed from "
                            + oldStatus + " to " + status
            );
        }

        return toResponse(updated);
    }

    @Transactional
    public void deleteTask(Long taskId) {

        Task task = findTask(taskId);

        projectAccessService.checkProjectManagementAccess(
                task.getProject().getId()
        );

        commentRepository.deleteAllByTask_Id(taskId);
        activityRepository.deleteAllByTask_Id(taskId);
        taskRepository.delete(task);
    }

    private Task findTask(Long taskId) {

        return taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Task not found"));
    }

    private Project findProject(Long projectId) {

        return projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project not found"));
    }

    private Employee findEmployee(Long employeeId) {

        return employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found"));
    }

    private void validateProjectMember(
            Long projectId,
            Long employeeId) {

        if (!projectMemberRepository
                .existsByProject_IdAndEmployee_Id(
                        projectId, employeeId)) {

            throw new IllegalArgumentException(
                    "Employee is not a member of this project"
            );
        }
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal() instanceof User)) {

            throw new IllegalStateException("User is not authenticated");
        }

        return (User) authentication.getPrincipal();
    }

    private TaskResponse toResponse(Task task) {

        Project project = task.getProject();
        Employee employee = task.getAssignedEmployee();

        String employeeName =
                employee.getFirstName() + " " + employee.getLastName();

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPriority(),
                task.getStatus(),
                task.getDueDate(),
                project.getId(),
                project.getName(),
                employee.getId(),
                employeeName,
                task.getCreatedAt()
        );
    }
}
