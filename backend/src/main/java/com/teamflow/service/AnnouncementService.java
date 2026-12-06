
package com.teamflow.service;

import com.teamflow.announcement.dto.AnnouncementRequest;
import com.teamflow.announcement.dto.AnnouncementResponse;
import com.teamflow.entity.*;
import com.teamflow.repository.AnnouncementRepository;
import com.teamflow.repository.DepartmentRepository;
import com.teamflow.repository.EmployeeRepository;
import com.teamflow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            DepartmentRepository departmentRepository,
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.announcementRepository = announcementRepository;
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public AnnouncementResponse createAnnouncement(
            AnnouncementRequest request,
            User loggedInUser) {

        if (request.expiryDate() != null
                && request.expiryDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Expiry date cannot be in the past"
            );
        }

        Department department = null;

        if (request.departmentId() != null) {
            department = departmentRepository
                    .findById(request.departmentId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Department not found"
                            ));
        }

        Announcement announcement = new Announcement();
        announcement.setTitle(request.title().trim());
        announcement.setDescription(request.description().trim());
        announcement.setExpiryDate(request.expiryDate());
        announcement.setDepartment(department);
        announcement.setCreatedBy(loggedInUser);

        Announcement saved = announcementRepository.save(announcement);

        createNotificationsForEligibleEmployees(saved);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getAnnouncements(User user) {

        List<Announcement> announcements =
                announcementRepository.findAll();

        Employee employee = employeeRepository.findAll()
                .stream()
                .filter(item ->
                        item.getEmail().equalsIgnoreCase(user.getEmail()))
                .findFirst()
                .orElse(null);

        return announcements.stream()
                .filter(announcement ->
                        announcement.getExpiryDate() == null
                                || !announcement.getExpiryDate()
                                .isBefore(LocalDate.now()))
                .filter(announcement -> {

                    if (announcement.getDepartment() == null) {
                        return true;
                    }

                    return employee != null
                            && employee.getDepartment() != null
                            && employee.getDepartment().getId().equals(
                            announcement.getDepartment().getId()
                    );
                })
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AnnouncementResponse getAnnouncement(Long id, User user) {

        Announcement announcement = announcementRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Announcement not found"
                        ));

        boolean notExpired = announcement.getExpiryDate() == null
                || !announcement.getExpiryDate()
                .isBefore(LocalDate.now());

        if (!notExpired) {
            throw new IllegalArgumentException(
                    "This announcement has expired"
            );
        }

        if (announcement.getDepartment() != null) {

            Employee employee = employeeRepository.findAll()
                    .stream()
                    .filter(item ->
                            item.getEmail().equalsIgnoreCase(
                                    user.getEmail()))
                    .findFirst()
                    .orElse(null);

            if (employee == null
                    || employee.getDepartment() == null
                    || !employee.getDepartment().getId().equals(
                    announcement.getDepartment().getId())) {

                throw new IllegalArgumentException(
                        "You cannot access this announcement"
                );
            }
        }

        return toResponse(announcement);
    }

    private void createNotificationsForEligibleEmployees(
            Announcement announcement) {

        Set<String> eligibleEmails = employeeRepository.findAll()
                .stream()
                .filter(employee ->
                        announcement.getDepartment() == null
                                || (employee.getDepartment() != null
                                && employee.getDepartment().getId().equals(
                                announcement.getDepartment().getId())))
                .map(employee ->
                        employee.getEmail().toLowerCase())
                .collect(Collectors.toSet());

        userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == Role.EMPLOYEE)
                .filter(user ->
                        eligibleEmails.contains(
                                user.getEmail().toLowerCase()))
                .forEach(user ->
                        notificationService.createNotification(
                                user, announcement
                        ));
    }

    private AnnouncementResponse toResponse(
            Announcement announcement) {

        Department department = announcement.getDepartment();

        return new AnnouncementResponse(
                announcement.getId(),
                announcement.getTitle(),
                announcement.getDescription(),
                announcement.getExpiryDate(),
                department == null ? null : department.getId(),
                department == null ? "All Employees" : department.getName(),
                announcement.getCreatedBy().getName(),
                announcement.getCreatedAt()
        );
    }
}
