
package com.teamflow.service;

import com.teamflow.entity.Employee;
import com.teamflow.entity.Project;
import com.teamflow.entity.ProjectMember;
import com.teamflow.project.dto.ProjectMemberResponse;
import com.teamflow.repository.EmployeeRepository;
import com.teamflow.repository.ProjectMemberRepository;
import com.teamflow.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectMemberService {

    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectRepository projectRepository;
    private final EmployeeRepository employeeRepository;

    public ProjectMemberService(
            ProjectMemberRepository projectMemberRepository,
            ProjectRepository projectRepository,
            EmployeeRepository employeeRepository) {

        this.projectMemberRepository = projectMemberRepository;
        this.projectRepository = projectRepository;
        this.employeeRepository = employeeRepository;
    }

    public ProjectMemberResponse addMember(
            Long projectId,
            Long employeeId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Project not found"));

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found"));

        if (projectMemberRepository.existsByProject_IdAndEmployee_Id(
                projectId, employeeId)) {
            throw new IllegalStateException(
                    "Employee is already assigned to this project"
            );
        }

        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setEmployee(employee);

        ProjectMember savedMember =
                projectMemberRepository.save(member);

        return toResponse(savedMember);
    }

    @Transactional(readOnly = true)
    public List<ProjectMemberResponse> getProjectMembers(Long projectId) {

        if (!projectRepository.existsById(projectId)) {
            throw new IllegalArgumentException("Project not found");
        }

        return projectMemberRepository
                .findAllByProject_IdOrderByAssignedAtDesc(projectId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public void removeMember(Long projectId, Long employeeId) {

        ProjectMember member = projectMemberRepository
                .findByProject_IdAndEmployee_Id(projectId, employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Employee is not assigned to this project"
                        ));

        projectMemberRepository.delete(member);
    }

    private ProjectMemberResponse toResponse(ProjectMember member) {

        Project project = member.getProject();
        Employee employee = member.getEmployee();

        String employeeName = employee.getFirstName()
                + " " + employee.getLastName();

        return new ProjectMemberResponse(
                member.getId(),
                project.getId(),
                project.getName(),
                employee.getId(),
                employeeName,
                employee.getEmail(),
                member.getAssignedAt()
        );
    }
}
