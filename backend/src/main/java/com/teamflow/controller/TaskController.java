
package com.teamflow.controller;

import com.teamflow.project.dto.TaskRequest;
import com.teamflow.project.dto.TaskResponse;
import com.teamflow.project.dto.TaskStatusRequest;
import com.teamflow.service.TaskService;
import com.teamflow.entity.User;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public TaskResponse createTask(
            @Valid @RequestBody TaskRequest request) {
        return taskService.createTask(request);
    }

    @GetMapping("/project/{projectId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER', 'EMPLOYEE')")
    public List<TaskResponse> getProjectTasks(
            @PathVariable Long projectId) {
        return taskService.getProjectTasks(projectId);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public List<TaskResponse> getMyTasks() {

        User user = getLoggedInUser();

        if (user.getEmployee() == null) {
            throw new IllegalStateException(
                    "Your account is not linked to an employee profile"
            );
        }

        return taskService.getEmployeeTasks(user.getEmployee().getId());
    }

    @PutMapping("/{taskId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public TaskResponse updateTask(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskRequest request) {
        return taskService.updateTask(taskId, request);
    }

    @PatchMapping("/{taskId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public TaskResponse updateTaskStatus(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskStatusRequest request) {
        return taskService.updateTaskStatus(taskId, request.status());
    }

    @DeleteMapping("/{taskId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public String deleteTask(@PathVariable Long taskId) {
        taskService.deleteTask(taskId);
        return "Task deleted successfully";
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
}
