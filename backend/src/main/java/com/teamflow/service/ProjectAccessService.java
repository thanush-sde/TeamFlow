
package com.teamflow.service;

import com.teamflow.entity.Employee;
import com.teamflow.entity.Project;
import com.teamflow.entity.Role;
import com.teamflow.entity.Task;
import com.teamflow.entity.User;
import com.teamflow.repository.ProjectMemberRepository;
import com.teamflow.repository.ProjectRepository;
import com.teamflow.repository.TaskRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class ProjectAccessService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public ProjectAccessService(
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            ProjectMemberRepository projectMemberRepository) {

        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.projectMemberRepository = projectMemberRepository;
    }

    public void checkProjectAccess(Long projectId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project not found"));

        checkProjectAccess(project);
    }

    public void checkProjectAccess(Project project) {

        User user = getLoggedInUser();

        if (user.getRole() == Role.ADMIN
                || user.getRole() == Role.HR) {
            return;
        }

        Employee employee = user.getEmployee();

        if (employee == null) {
            throw new AccessDeniedException(
                    "Your account is not linked to an employee profile"
            );
        }

        if (user.getRole() == Role.MANAGER) {

            if (project.getManager() == null
                    || !project.getManager().getId()
                    .equals(employee.getId())) {

                throw new AccessDeniedException(
                        "You can only access projects assigned to you as manager"
                );
            }

            return;
        }

        if (user.getRole() == Role.EMPLOYEE) {

            boolean isMember =
                    projectMemberRepository
                            .existsByProject_IdAndEmployee_Id(
                                    project.getId(),
                                    employee.getId()
                            );

            if (!isMember) {
                throw new AccessDeniedException(
                        "You are not a member of this project"
                );
            }

            return;
        }

        throw new AccessDeniedException(
                "You do not have permission to access this project"
        );
    }

    public void checkProjectManagementAccess(Long projectId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project not found"));

        User user = getLoggedInUser();

        if (user.getRole() == Role.ADMIN
                || user.getRole() == Role.HR) {
            return;
        }

        if (user.getRole() == Role.MANAGER) {

            Employee employee = user.getEmployee();

            if (employee != null
                    && project.getManager() != null
                    && project.getManager().getId()
                    .equals(employee.getId())) {
                return;
            }
        }

        throw new AccessDeniedException(
                "You do not have permission to manage this project"
        );
    }

    public void checkTaskAccess(Long taskId) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Task not found"));

        checkProjectAccess(task.getProject());
    }

    public void checkTaskManagementAccess(Long taskId) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Task not found"));

        checkProjectManagementAccess(task.getProject().getId());
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal() instanceof User)) {

            throw new AccessDeniedException("User is not authenticated");
        }

        return (User) authentication.getPrincipal();
    }
}
