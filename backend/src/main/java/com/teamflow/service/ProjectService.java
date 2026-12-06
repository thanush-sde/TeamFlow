
package com.teamflow.service;

import com.teamflow.entity.Employee;
import com.teamflow.entity.Project;
import com.teamflow.entity.ProjectStatus;
import com.teamflow.project.dto.ProjectRequest;
import com.teamflow.project.dto.ProjectResponse;
import com.teamflow.repository.EmployeeRepository;
import com.teamflow.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final EmployeeRepository employeeRepository;

    public ProjectService(
            ProjectRepository projectRepository,
            EmployeeRepository employeeRepository) {
        this.projectRepository = projectRepository;
        this.employeeRepository = employeeRepository;
    }

    public ProjectResponse createProject(ProjectRequest request) {

        validateDates(request);

        if (projectRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new IllegalStateException("Project name already exists");
        }

        Employee manager = findManager(request.managerId());

        Project project = new Project();
        project.setName(request.name().trim());
        project.setDescription(request.description());
        project.setStartDate(request.startDate());
        project.setEndDate(request.endDate());
        project.setManager(manager);
        project.setStatus(
                request.status() == null
                        ? ProjectStatus.PLANNING
                        : request.status()
        );

        return toResponse(projectRepository.save(project));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {
        Project project = findProject(id);
        return toResponse(project);
    }

    public ProjectResponse updateProject(Long id, ProjectRequest request) {

        validateDates(request);

        Project project = findProject(id);

        if (projectRepository.existsByNameIgnoreCaseAndIdNot(
                request.name().trim(), id)) {
            throw new IllegalStateException("Project name already exists");
        }

        Employee manager = findManager(request.managerId());

        project.setName(request.name().trim());
        project.setDescription(request.description());
        project.setStartDate(request.startDate());
        project.setEndDate(request.endDate());
        project.setManager(manager);

        if (request.status() != null) {
            project.setStatus(request.status());
        }

        return toResponse(projectRepository.save(project));
    }

    public void deleteProject(Long id) {
        Project project = findProject(id);
        projectRepository.delete(project);
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project not found"));
    }

    private Employee findManager(Long managerId) {
        return employeeRepository.findById(managerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Manager employee not found"));
    }

    private void validateDates(ProjectRequest request) {
        if (request.startDate() != null
                && request.endDate() != null
                && request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }
    }

    private ProjectResponse toResponse(Project project) {

        Employee manager = project.getManager();

        String managerName = manager.getFirstName() + " "
                + manager.getLastName();

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStartDate(),
                project.getEndDate(),
                project.getStatus(),
                manager.getId(),
                managerName,
                project.getCreatedAt()
        );
    }
}
