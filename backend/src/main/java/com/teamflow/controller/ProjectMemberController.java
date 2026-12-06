
package com.teamflow.controller;

import com.teamflow.project.dto.AddProjectMemberRequest;
import com.teamflow.project.dto.ProjectMemberResponse;
import com.teamflow.service.ProjectMemberService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/members")
public class ProjectMemberController {

    private final ProjectMemberService projectMemberService;

    public ProjectMemberController(
            ProjectMemberService projectMemberService) {
        this.projectMemberService = projectMemberService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public ProjectMemberResponse addMember(
            @PathVariable Long projectId,
            @Valid @RequestBody AddProjectMemberRequest request) {

        return projectMemberService.addMember(
                projectId,
                request.employeeId()
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER', 'EMPLOYEE')")
    public List<ProjectMemberResponse> getProjectMembers(
            @PathVariable Long projectId) {

        return projectMemberService.getProjectMembers(projectId);
    }

    @DeleteMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public String removeMember(
            @PathVariable Long projectId,
            @PathVariable Long employeeId) {

        projectMemberService.removeMember(projectId, employeeId);

        return "Employee removed from project successfully";
    }
}
