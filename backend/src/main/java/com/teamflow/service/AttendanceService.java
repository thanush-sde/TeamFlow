
package com.teamflow.service;

import com.teamflow.attendance.dto.AttendanceResponse;
import com.teamflow.entity.Attendance;
import com.teamflow.entity.AttendanceStatus;
import com.teamflow.entity.Employee;
import com.teamflow.entity.User;
import com.teamflow.repository.AttendanceRepository;
import com.teamflow.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AttendanceService {

    private static final long HALF_DAY_THRESHOLD_MINUTES = 240;

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            EmployeeRepository employeeRepository) {

        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public AttendanceResponse checkIn(User user) {

        Employee employee = findEmployeeByEmail(user.getEmail());

        LocalDate today = LocalDate.now();

        if (attendanceRepository
                .existsByEmployee_IdAndAttendanceDate(
                        employee.getId(), today)) {

            throw new IllegalStateException(
                    "You have already checked in today"
            );
        }

        Attendance attendance = new Attendance();
        attendance.setEmployee(employee);
        attendance.setAttendanceDate(today);
        attendance.setCheckInTime(LocalDateTime.now());
        attendance.setStatus(AttendanceStatus.PRESENT);

        Attendance saved = attendanceRepository.save(attendance);

        return toResponse(saved);
    }

    @Transactional
    public AttendanceResponse checkOut(User user) {

        Employee employee = findEmployeeByEmail(user.getEmail());

        LocalDate today = LocalDate.now();

        Attendance attendance = attendanceRepository
                .findByEmployee_IdAndAttendanceDate(
                        employee.getId(), today)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Please check in before checking out"
                        ));

        if (attendance.getCheckOutTime() != null) {
            throw new IllegalStateException(
                    "You have already checked out today"
            );
        }

        LocalDateTime checkOutTime = LocalDateTime.now();

        if (checkOutTime.isBefore(attendance.getCheckInTime())) {
            throw new IllegalStateException(
                    "Check-out time cannot be before check-in time"
            );
        }

        long workingMinutes = Duration.between(
                attendance.getCheckInTime(),
                checkOutTime
        ).toMinutes();

        attendance.setCheckOutTime(checkOutTime);
        attendance.setWorkingMinutes(workingMinutes);

        if (workingMinutes < HALF_DAY_THRESHOLD_MINUTES) {
            attendance.setStatus(AttendanceStatus.HALF_DAY);
        } else {
            attendance.setStatus(AttendanceStatus.PRESENT);
        }

        Attendance saved = attendanceRepository.save(attendance);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getMyAttendance(User user) {

        Employee employee = findEmployeeByEmail(user.getEmail());

        return attendanceRepository
                .findAllByEmployee_IdOrderByAttendanceDateDesc(
                        employee.getId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAllAttendance() {

        return attendanceRepository
                .findAllByOrderByAttendanceDateDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getEmployeeAttendance(
            Long employeeId) {

        if (!employeeRepository.existsById(employeeId)) {
            throw new IllegalArgumentException(
                    "Employee not found"
            );
        }

        return attendanceRepository
                .findAllByEmployee_IdOrderByAttendanceDateDesc(
                        employeeId
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Employee findEmployeeByEmail(String email) {

        return employeeRepository.findAll()
                .stream()
                .filter(employee ->
                        employee.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No employee account is linked to this user"
                        ));
    }

    private AttendanceResponse toResponse(Attendance attendance) {

        Employee employee = attendance.getEmployee();

        String employeeName =
                employee.getFirstName() + " " + employee.getLastName();

        Long minutes = attendance.getWorkingMinutes();

        String workingHours = minutes == null
                ? "Not checked out"
                : (minutes / 60) + " hours " + (minutes % 60) + " minutes";

        return new AttendanceResponse(
                attendance.getId(),
                employee.getId(),
                employeeName,
                attendance.getAttendanceDate(),
                attendance.getCheckInTime(),
                attendance.getCheckOutTime(),
                minutes,
                workingHours,
                attendance.getStatus()
        );
    }
}
