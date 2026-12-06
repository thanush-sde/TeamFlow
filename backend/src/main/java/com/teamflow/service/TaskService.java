
package com.teamflow.service;

import com.teamflow.entity.*;
import com.teamflow.project.dto.TaskRequest;
import com.teamflow.project.dto.TaskResponse;
import com.teamflow.repository.ProjectMemberRepository;
import com.teamflow.repository.ProjectRepository;
import com.teamflow.repository.TaskRepository;
import com.teamflow.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final EmployeeRepository employeeRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            EmployeeRepository employeeRepository,
            ProjectMemberRepository projectMemberRepository) {

        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.employeeRepository = employeeRepository;
        this.projectMemberRepository = projectMemberRepository;
    }

    public TaskResponse createTask(TaskRequest request) {

        Project project = findProject(request.projectId());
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

        return toResponse(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getProjectTasks(Long projectId) {

        if (!projectRepository.existsById(projectId)) {
            throw new IllegalArgumentException("Project not found");
        }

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

    public TaskResponse updateTask(Long taskId, TaskRequest request) {

        Task task = findTask(taskId);

        Project project = findProject(request.projectId());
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

        return toResponse(taskRepository.save(task));
    }

    public TaskResponse updateTaskStatus(Long taskId, TaskStatus status) {

        Task task = findTask(taskId);
        task.setStatus(status);

        return toResponse(taskRepository.save(task));
    }

    public void deleteTask(Long taskId) {
        Task task = findTask(taskId);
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
                .existsByProject_IdAndEmployee_Id(projectId, employeeId)) {

            throw new IllegalArgumentException(
                    "Employee is not a member of this project"
            );
        }
    }

    private TaskResponse toResponse(Task task) {

        Project project = task.getProject();
        Employee employee = task.getAssignedEmployee();

        String employeeName = employee.getFirstName()
                + " " + employee.getLastName();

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
