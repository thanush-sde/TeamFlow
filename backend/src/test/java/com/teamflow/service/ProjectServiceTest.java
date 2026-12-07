
package com.teamflow.service;

import com.teamflow.entity.Employee;
import com.teamflow.entity.Project;
import com.teamflow.entity.ProjectStatus;
import com.teamflow.project.dto.ProjectRequest;
import com.teamflow.project.dto.ProjectResponse;
import com.teamflow.repository.EmployeeRepository;
import com.teamflow.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private ProjectService projectService;

    private Employee manager;
    private Project project;
    private ProjectRequest request;

    @BeforeEach
    void setUp() {
        manager = new Employee();
        manager.setId(1L);
        manager.setFirstName("Thanush");
        manager.setLastName("K");

        request = new ProjectRequest(
                " TeamFlow ",
                "Project management application",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                ProjectStatus.IN_PROGRESS,
                1L
        );

        project = new Project();
        project.setId(1L);
        project.setName("TeamFlow");
        project.setDescription("Project management application");
        project.setStartDate(request.startDate());
        project.setEndDate(request.endDate());
        project.setStatus(ProjectStatus.IN_PROGRESS);
        project.setManager(manager);
    }

    @Test
    void createProjectSuccessfully() {

        when(projectRepository.existsByNameIgnoreCase("TeamFlow"))
                .thenReturn(false);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(manager));

        when(projectRepository.save(any(Project.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProjectResponse response = projectService.createProject(request);

        assertEquals("TeamFlow", response.name());
        assertEquals("Project management application", response.description());
        assertEquals(ProjectStatus.IN_PROGRESS, response.status());
        assertEquals(1L, response.managerId());
        assertEquals("Thanush K", response.managerName());

        verify(projectRepository).save(any(Project.class));
    }

    @Test
    void createProjectUsesPlanningStatusWhenStatusIsNull() {

        ProjectRequest planningRequest = new ProjectRequest(
                "New Project",
                "Description",
                request.startDate(),
                request.endDate(),
                null,
                1L
        );

        when(projectRepository.existsByNameIgnoreCase("New Project"))
                .thenReturn(false);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(manager));

        when(projectRepository.save(any(Project.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProjectResponse response =
                projectService.createProject(planningRequest);

        assertEquals(ProjectStatus.PLANNING, response.status());
    }

    @Test
    void createProjectThrowsExceptionWhenNameAlreadyExists() {

        when(projectRepository.existsByNameIgnoreCase("TeamFlow"))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> projectService.createProject(request)
        );

        verify(projectRepository, never()).save(any(Project.class));
    }

    @Test
    void createProjectThrowsExceptionWhenManagerNotFound() {

        when(projectRepository.existsByNameIgnoreCase("TeamFlow"))
                .thenReturn(false);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> projectService.createProject(request)
        );

        verify(projectRepository, never()).save(any(Project.class));
    }

    @Test
    void createProjectThrowsExceptionWhenEndDateIsBeforeStartDate() {

        ProjectRequest invalidRequest = new ProjectRequest(
                "Invalid Project",
                "Description",
                LocalDate.of(2026, 6, 30),
                LocalDate.of(2026, 1, 1),
                ProjectStatus.PLANNING,
                1L
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> projectService.createProject(invalidRequest)
        );

        verify(projectRepository, never()).save(any(Project.class));
    }

    @Test
    void getAllProjectsSuccessfully() {

        when(projectRepository.findAll())
                .thenReturn(List.of(project));

        List<ProjectResponse> responses =
                projectService.getAllProjects();

        assertEquals(1, responses.size());
        assertEquals("TeamFlow", responses.get(0).name());
        assertEquals("Thanush K", responses.get(0).managerName());

        verify(projectRepository).findAll();
    }

    @Test
    void getProjectByIdSuccessfully() {

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        ProjectResponse response =
                projectService.getProjectById(1L);

        assertEquals(1L, response.id());
        assertEquals("TeamFlow", response.name());
        assertEquals(ProjectStatus.IN_PROGRESS, response.status());
    }

    @Test
    void getProjectByIdThrowsExceptionWhenProjectNotFound() {

        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> projectService.getProjectById(99L)
        );
    }

    @Test
    void updateProjectSuccessfully() {

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(projectRepository.existsByNameIgnoreCaseAndIdNot(
                "TeamFlow", 1L))
                .thenReturn(false);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(manager));

        when(projectRepository.save(any(Project.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProjectResponse response =
                projectService.updateProject(1L, request);

        assertEquals("TeamFlow", response.name());
        assertEquals(ProjectStatus.IN_PROGRESS, response.status());
        assertEquals("Thanush K", response.managerName());

        verify(projectRepository).save(project);
    }

    @Test
    void updateProjectThrowsExceptionWhenNameAlreadyExists() {

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(projectRepository.existsByNameIgnoreCaseAndIdNot(
                "TeamFlow", 1L))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> projectService.updateProject(1L, request)
        );

        verify(projectRepository, never()).save(any(Project.class));
    }

    @Test
    void deleteProjectSuccessfully() {

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        projectService.deleteProject(1L);

        verify(projectRepository).delete(project);
    }
}
