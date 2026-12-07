
package com.teamflow.service;

import com.teamflow.announcement.dto.AnnouncementRequest;
import com.teamflow.announcement.dto.AnnouncementResponse;
import com.teamflow.entity.Announcement;
import com.teamflow.entity.Department;
import com.teamflow.entity.Employee;
import com.teamflow.entity.Role;
import com.teamflow.entity.User;
import com.teamflow.repository.AnnouncementRepository;
import com.teamflow.repository.DepartmentRepository;
import com.teamflow.repository.EmployeeRepository;
import com.teamflow.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnnouncementServiceTest {

    @Mock
    private AnnouncementRepository announcementRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private User loggedInUser;

    @Mock
    private Employee employee;

    @Mock
    private User employeeUser;

    @Mock
    private Department department;

    @InjectMocks
    private AnnouncementService announcementService;

    private AnnouncementRequest createRequest(Long departmentId) {
        return new AnnouncementRequest(
                "Company Update",
                "Important company announcement",
                LocalDate.now().plusDays(5),
                departmentId
        );
    }

    private void mockCompanyWideEmployees() {

        when(employeeRepository.findAll())
                .thenReturn(List.of(employee));

        when(employee.getEmail())
                .thenReturn("employee@teamflow.com");

        when(userRepository.findAllByRoleAndEmailIn(
                eq(Role.EMPLOYEE),
                any()
        )).thenReturn(List.of(employeeUser));
    }

    private Announcement createAnnouncementEntity() {

        Announcement announcement = new Announcement();

        announcement.setTitle("Company Update");
        announcement.setDescription("Important company announcement");
        announcement.setExpiryDate(LocalDate.now().plusDays(5));
        announcement.setCreatedBy(loggedInUser);

        return announcement;
    }

    @Test
    void createCompanyWideAnnouncementSuccessfully() {

        mockCompanyWideEmployees();

        when(announcementRepository.save(any(Announcement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(loggedInUser.getName()).thenReturn("Admin");

        AnnouncementResponse response =
                announcementService.createAnnouncement(
                        createRequest(null),
                        loggedInUser
                );

        assertNotNull(response);
        assertEquals("Company Update", response.title());
        assertEquals(
                "Important company announcement",
                response.description()
        );

        ArgumentCaptor<Announcement> captor =
                ArgumentCaptor.forClass(Announcement.class);

        verify(announcementRepository).save(captor.capture());

        Announcement savedAnnouncement = captor.getValue();

        assertEquals("Company Update", savedAnnouncement.getTitle());
        assertEquals(loggedInUser, savedAnnouncement.getCreatedBy());

        verify(notificationService).createNotification(
                employeeUser,
                savedAnnouncement
        );
    }

    @Test
    void createDepartmentAnnouncementSuccessfully() {

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        when(department.getId()).thenReturn(1L);

        when(employeeRepository.findAllByDepartment_Id(1L))
                .thenReturn(List.of(employee));

        when(employee.getEmail())
                .thenReturn("employee@teamflow.com");

        when(userRepository.findAllByRoleAndEmailIn(
                eq(Role.EMPLOYEE),
                any()
        )).thenReturn(List.of(employeeUser));

        when(announcementRepository.save(any(Announcement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(loggedInUser.getName()).thenReturn("Admin");
        when(department.getName()).thenReturn("Engineering");

        AnnouncementResponse response =
                announcementService.createAnnouncement(
                        createRequest(1L),
                        loggedInUser
                );

        assertNotNull(response);
        assertEquals("Company Update", response.title());
        assertEquals(1L, response.departmentId());

        verify(departmentRepository).findById(1L);

        verify(notificationService).createNotification(
                eq(employeeUser),
                any(Announcement.class)
        );
    }

    @Test
    void createAnnouncementFailsWhenExpiryDateIsInPast() {

        AnnouncementRequest request = new AnnouncementRequest(
                "Old Announcement",
                "Expired announcement",
                LocalDate.now().minusDays(1),
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> announcementService.createAnnouncement(
                        request,
                        loggedInUser
                )
        );

        verify(announcementRepository, never())
                .save(any(Announcement.class));
    }

    @Test
    void createAnnouncementFailsWhenDepartmentNotFound() {

        when(departmentRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> announcementService.createAnnouncement(
                        createRequest(99L),
                        loggedInUser
                )
        );

        verify(announcementRepository, never())
                .save(any(Announcement.class));
    }

    @Test
    void companyWideAnnouncementGeneratesNotificationsForEligibleEmployees() {

        mockCompanyWideEmployees();

        when(announcementRepository.save(any(Announcement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(loggedInUser.getName()).thenReturn("Admin");

        announcementService.createAnnouncement(
                createRequest(null),
                loggedInUser
        );

        verify(notificationService, times(1))
                .createNotification(
                        eq(employeeUser),
                        any(Announcement.class)
                );
    }

    @Test
    void getAnnouncementsSuccessfully() {

        Announcement announcement = createAnnouncementEntity();

        when(announcementRepository.findAll())
                .thenReturn(List.of(announcement));

        when(loggedInUser.getName()).thenReturn("Admin");

        List<AnnouncementResponse> responses =
                announcementService.getAnnouncements(loggedInUser);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("Company Update", responses.get(0).title());

        verify(announcementRepository).findAll();
    }

    @Test
    void getAnnouncementsReturnsEmptyListWhenNoAnnouncementsExist() {

        when(announcementRepository.findAll())
                .thenReturn(List.of());

        List<AnnouncementResponse> responses =
                announcementService.getAnnouncements(loggedInUser);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void getAnnouncementSuccessfully() {

        Announcement announcement = createAnnouncementEntity();

        when(announcementRepository.findById(1L))
                .thenReturn(Optional.of(announcement));

        when(loggedInUser.getName()).thenReturn("Admin");

        AnnouncementResponse response =
                announcementService.getAnnouncement(1L, loggedInUser);

        assertNotNull(response);
        assertEquals("Company Update", response.title());
        assertEquals(
                "Important company announcement",
                response.description()
        );

        verify(announcementRepository).findById(1L);
    }

    @Test
    void getAnnouncementFailsWhenAnnouncementNotFound() {

        when(announcementRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> announcementService.getAnnouncement(
                        99L,
                        loggedInUser
                )
        );
    }

    @Test
    void getAnnouncementFailsWhenAnnouncementIsExpired() {

        Announcement announcement = createAnnouncementEntity();
        announcement.setExpiryDate(LocalDate.now().minusDays(1));

        when(announcementRepository.findById(1L))
                .thenReturn(Optional.of(announcement));

        assertThrows(
                IllegalArgumentException.class,
                () -> announcementService.getAnnouncement(
                        1L,
                        loggedInUser
                )
        );
    }
}
