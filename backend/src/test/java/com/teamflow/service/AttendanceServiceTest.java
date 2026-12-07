
package com.teamflow.service;

import com.teamflow.attendance.dto.AttendanceResponse;
import com.teamflow.entity.Attendance;
import com.teamflow.entity.AttendanceStatus;
import com.teamflow.entity.Employee;
import com.teamflow.entity.User;
import com.teamflow.repository.AttendanceRepository;
import com.teamflow.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private User user;

    @Mock
    private Employee employee;

    @InjectMocks
    private AttendanceService attendanceService;

    private void mockEmployeeDetails() {

        when(user.getEmail()).thenReturn("thanush@teamflow.com");

        when(employeeRepository.findByEmailIgnoreCase(
                "thanush@teamflow.com"
        )).thenReturn(Optional.of(employee));

        when(employee.getId()).thenReturn(1L);
    }

    private void mockEmployeeName() {
        when(employee.getFirstName()).thenReturn("Thanush");
        when(employee.getLastName()).thenReturn("K");
    }

    @Test
    void checkInSuccessfully() {

        mockEmployeeDetails();
        mockEmployeeName();

        when(attendanceRepository.existsByEmployee_IdAndAttendanceDate(
                eq(1L), any(LocalDate.class)
        )).thenReturn(false);

        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AttendanceResponse response = attendanceService.checkIn(user);

        assertNotNull(response);
        assertEquals(1L, response.employeeId());
        assertEquals("Thanush K", response.employeeName());
        assertEquals(AttendanceStatus.PRESENT, response.status());
        assertNotNull(response.attendanceDate());
        assertNotNull(response.checkInTime());
        assertNull(response.checkOutTime());

        verify(attendanceRepository).save(any(Attendance.class));
    }

    @Test
    void checkInFailsWhenEmployeeAlreadyCheckedIn() {

        mockEmployeeDetails();

        when(attendanceRepository.existsByEmployee_IdAndAttendanceDate(
                eq(1L), any(LocalDate.class)
        )).thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> attendanceService.checkIn(user)
        );

        verify(attendanceRepository, never()).save(any(Attendance.class));
    }

    @Test
    void checkInFailsWhenEmployeeProfileNotFound() {

        when(user.getEmail()).thenReturn("unknown@teamflow.com");

        when(employeeRepository.findByEmailIgnoreCase(
                "unknown@teamflow.com"
        )).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.checkIn(user)
        );

        verify(attendanceRepository, never()).save(any(Attendance.class));
    }

    @Test
    void checkOutSuccessfully() {

        mockEmployeeDetails();
        mockEmployeeName();

        Attendance attendance = createAttendance(
                LocalDateTime.now().minusHours(5)
        );

        when(attendanceRepository.findByEmployee_IdAndAttendanceDate(
                eq(1L), any(LocalDate.class)
        )).thenReturn(Optional.of(attendance));

        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AttendanceResponse response = attendanceService.checkOut(user);

        assertNotNull(response);
        assertNotNull(response.checkOutTime());
        assertNotNull(response.workingMinutes());
        assertTrue(response.workingMinutes() >= 240);
        assertEquals(AttendanceStatus.PRESENT, response.status());

        verify(attendanceRepository).save(attendance);
    }

    @Test
    void checkOutFailsWhenEmployeeHasNotCheckedIn() {

        mockEmployeeDetails();

        when(attendanceRepository.findByEmployee_IdAndAttendanceDate(
                eq(1L), any(LocalDate.class)
        )).thenReturn(Optional.empty());

        assertThrows(
                IllegalStateException.class,
                () -> attendanceService.checkOut(user)
        );

        verify(attendanceRepository, never()).save(any(Attendance.class));
    }

    @Test
    void checkOutFailsWhenAlreadyCheckedOut() {

        mockEmployeeDetails();

        Attendance attendance = createAttendance(
                LocalDateTime.now().minusHours(5)
        );

        attendance.setCheckOutTime(LocalDateTime.now());

        when(attendanceRepository.findByEmployee_IdAndAttendanceDate(
                eq(1L), any(LocalDate.class)
        )).thenReturn(Optional.of(attendance));

        assertThrows(
                IllegalStateException.class,
                () -> attendanceService.checkOut(user)
        );

        verify(attendanceRepository, never()).save(any(Attendance.class));
    }

    @Test
    void checkOutFailsWhenCheckInTimeIsInFuture() {

        mockEmployeeDetails();

        Attendance attendance = createAttendance(
                LocalDateTime.now().plusMinutes(10)
        );

        when(attendanceRepository.findByEmployee_IdAndAttendanceDate(
                eq(1L), any(LocalDate.class)
        )).thenReturn(Optional.of(attendance));

        assertThrows(
                IllegalStateException.class,
                () -> attendanceService.checkOut(user)
        );

        verify(attendanceRepository, never()).save(any(Attendance.class));
    }

    @Test
    void getMyAttendanceSuccessfully() {

        mockEmployeeDetails();
        mockEmployeeName();

        Attendance attendance = createAttendance(
                LocalDateTime.now().minusHours(5)
        );

        when(attendanceRepository
                .findAllByEmployee_IdOrderByAttendanceDateDesc(1L))
                .thenReturn(List.of(attendance));

        List<AttendanceResponse> responses =
                attendanceService.getMyAttendance(user);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).employeeId());
        assertEquals("Thanush K", responses.get(0).employeeName());

        verify(attendanceRepository)
                .findAllByEmployee_IdOrderByAttendanceDateDesc(1L);
    }

    @Test
    void getAllAttendanceSuccessfully() {

        Attendance attendance = createAttendance(
                LocalDateTime.now().minusHours(5)
        );

        when(attendanceRepository.findAllByOrderByAttendanceDateDesc())
                .thenReturn(List.of(attendance));

        List<AttendanceResponse> responses =
                attendanceService.getAllAttendance();

        assertNotNull(responses);
        assertEquals(1, responses.size());

        verify(attendanceRepository)
                .findAllByOrderByAttendanceDateDesc();
    }

    @Test
    void getEmployeeAttendanceSuccessfully() {

        when(employeeRepository.existsById(1L)).thenReturn(true);

        Attendance attendance = createAttendance(
                LocalDateTime.now().minusHours(5)
        );

        when(attendanceRepository
                .findAllByEmployee_IdOrderByAttendanceDateDesc(1L))
                .thenReturn(List.of(attendance));

        List<AttendanceResponse> responses =
                attendanceService.getEmployeeAttendance(1L);

        assertNotNull(responses);
        assertEquals(1, responses.size());

        verify(employeeRepository).existsById(1L);
        verify(attendanceRepository)
                .findAllByEmployee_IdOrderByAttendanceDateDesc(1L);
    }

    @Test
    void getEmployeeAttendanceFailsWhenEmployeeNotFound() {

        when(employeeRepository.existsById(99L)).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.getEmployeeAttendance(99L)
        );

        verify(attendanceRepository, never())
                .findAllByEmployee_IdOrderByAttendanceDateDesc(99L);
    }

    private Attendance createAttendance(LocalDateTime checkInTime) {

        Attendance attendance = new Attendance();

        attendance.setEmployee(employee);
        attendance.setAttendanceDate(LocalDate.now());
        attendance.setCheckInTime(checkInTime);
        attendance.setStatus(AttendanceStatus.PRESENT);

        return attendance;
    }
}
