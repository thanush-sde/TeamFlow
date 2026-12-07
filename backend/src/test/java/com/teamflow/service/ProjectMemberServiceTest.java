
package com.teamflow.service;

import com.teamflow.entity.Employee;
import com.teamflow.entity.Project;
import com.teamflow.entity.ProjectMember;
import com.teamflow.project.dto.ProjectMemberResponse;
import com.teamflow.repository.EmployeeRepository;
import com.teamflow.repository.ProjectMemberRepository;
import com.teamflow.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectMemberServiceTest {

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private ProjectMemberService projectMemberService;

    private Project project;
    private Employee employee;
    private ProjectMember member;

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

        member = new ProjectMember();
        member.setId(100L);
        member.setProject(project);
        member.setEmployee(employee);
    }

    @Test
    void addMemberSuccessfully() {

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(employeeRepository.findById(10L))
                .thenReturn(Optional.of(employee));

        when(projectMemberRepository
                .existsByProject_IdAndEmployee_Id(1L, 10L))
                .thenReturn(false);

        when(projectMemberRepository.save(any(ProjectMember.class)))
                .thenAnswer(invocation -> {
                    ProjectMember saved = invocation.getArgument(0);
                    saved.setId(100L);
                    return saved;
                });

        ProjectMemberResponse response =
                projectMemberService.addMember(1L, 10L);

        assertEquals(100L, response.id());
        assertEquals(1L, response.projectId());
        assertEquals("TeamFlow", response.projectName());
        assertEquals(10L, response.employeeId());
        assertEquals("Thanush K", response.employeeName());
        assertEquals("thanush@example.com", response.employeeEmail());

        verify(projectMemberRepository).save(any(ProjectMember.class));
    }

    @Test
    void addMemberThrowsExceptionWhenProjectNotFound() {

        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> projectMemberService.addMember(99L, 10L)
        );

        verify(employeeRepository, never()).findById(any());
        verify(projectMemberRepository, never()).save(any());
    }

    @Test
    void addMemberThrowsExceptionWhenEmployeeNotFound() {

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(employeeRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> projectMemberService.addMember(1L, 99L)
        );

        verify(projectMemberRepository, never()).save(any());
    }

    @Test
    void addMemberThrowsExceptionWhenEmployeeAlreadyAssigned() {

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(employeeRepository.findById(10L))
                .thenReturn(Optional.of(employee));

        when(projectMemberRepository
                .existsByProject_IdAndEmployee_Id(1L, 10L))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> projectMemberService.addMember(1L, 10L)
        );

        verify(projectMemberRepository, never()).save(any());
    }

    @Test
    void getProjectMembersSuccessfully() {

        when(projectRepository.existsById(1L))
                .thenReturn(true);

        when(projectMemberRepository
                .findAllByProject_IdOrderByAssignedAtDesc(1L))
                .thenReturn(List.of(member));

        List<ProjectMemberResponse> responses =
                projectMemberService.getProjectMembers(1L);

        assertEquals(1, responses.size());
        assertEquals("TeamFlow", responses.get(0).projectName());
        assertEquals("Thanush K", responses.get(0).employeeName());
        assertEquals("thanush@example.com",
                responses.get(0).employeeEmail());

        verify(projectMemberRepository)
                .findAllByProject_IdOrderByAssignedAtDesc(1L);
    }

    @Test
    void getProjectMembersReturnsEmptyListWhenNoMembersExist() {

        when(projectRepository.existsById(1L))
                .thenReturn(true);

        when(projectMemberRepository
                .findAllByProject_IdOrderByAssignedAtDesc(1L))
                .thenReturn(List.of());

        List<ProjectMemberResponse> responses =
                projectMemberService.getProjectMembers(1L);

        assertTrue(responses.isEmpty());
    }

    @Test
    void getProjectMembersThrowsExceptionWhenProjectNotFound() {

        when(projectRepository.existsById(99L))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> projectMemberService.getProjectMembers(99L)
        );

        verify(projectMemberRepository, never())
                .findAllByProject_IdOrderByAssignedAtDesc(any());
    }

    @Test
    void removeMemberSuccessfully() {

        when(projectMemberRepository
                .findByProject_IdAndEmployee_Id(1L, 10L))
                .thenReturn(Optional.of(member));

        projectMemberService.removeMember(1L, 10L);

        verify(projectMemberRepository).delete(member);
    }

    @Test
    void removeMemberThrowsExceptionWhenEmployeeNotAssigned() {

        when(projectMemberRepository
                .findByProject_IdAndEmployee_Id(1L, 99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> projectMemberService.removeMember(1L, 99L)
        );

        verify(projectMemberRepository, never()).delete(any());
    }
}
