
package com.teamflow.service;

import com.teamflow.entity.Employee;
import com.teamflow.entity.LeaveRequest;
import com.teamflow.entity.LeaveStatus;
import com.teamflow.entity.LeaveType;
import com.teamflow.entity.User;
import com.teamflow.leave.dto.ApplyLeaveRequest;
import com.teamflow.leave.dto.LeaveResponse;
import com.teamflow.repository.EmployeeRepository;
import com.teamflow.repository.LeaveRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveServiceTest {

    @Mock
    private LeaveRepository leaveRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private LeaveBalanceService leaveBalanceService;

    @Mock
    private User user;

    @Mock
    private Employee employee;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private LeaveService leaveService;

    @BeforeEach
    void setUp() {

        lenient().when(authentication.getPrincipal()).thenReturn(user);
        lenient().when(user.getEmployee()).thenReturn(employee);

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        lenient().when(employee.getId()).thenReturn(1L);
        lenient().when(employee.getFirstName()).thenReturn("Thanush");
        lenient().when(employee.getLastName()).thenReturn("K");
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private ApplyLeaveRequest validRequest() {

        return new ApplyLeaveRequest(
                LeaveType.CASUAL,
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(3),
                "Personal work"
        );
    }


    @Test
    void applyForLeaveShouldSaveLeaveRequest() {

        when(leaveRepository
                .existsByEmployee_IdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        anyLong(), anyList(), any(), any()))
                .thenReturn(false);

        when(leaveRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveResponse response =
                leaveService.applyForLeave(validRequest());

        ArgumentCaptor<LeaveRequest> captor =
                ArgumentCaptor.forClass(LeaveRequest.class);

        verify(leaveRepository).save(captor.capture());

        LeaveRequest savedLeave = captor.getValue();

        assertEquals(employee, savedLeave.getEmployee());
        assertEquals(LeaveType.CASUAL, savedLeave.getLeaveType());
        assertEquals(LeaveStatus.PENDING, savedLeave.getStatus());
        assertEquals("Personal work", savedLeave.getReason());

        assertEquals(1L, response.employeeId());
        assertEquals("Thanush K", response.employeeName());
        assertEquals(LeaveStatus.PENDING, response.status());
    }


    @Test
    void applyForLeaveShouldRejectEndDateBeforeStartDate() {

        ApplyLeaveRequest request = new ApplyLeaveRequest(
                LeaveType.CASUAL,
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(2),
                "Personal work"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> leaveService.applyForLeave(request)
        );

        verify(leaveRepository, never()).save(any());
    }


    @Test
    void applyForLeaveShouldRejectPastDate() {

        ApplyLeaveRequest request = new ApplyLeaveRequest(
                LeaveType.CASUAL,
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1),
                "Personal work"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> leaveService.applyForLeave(request)
        );

        verify(leaveRepository, never()).save(any());
    }


    @Test
    void applyForLeaveShouldRejectDifferentCalendarYears() {

        ApplyLeaveRequest request = new ApplyLeaveRequest(
                LeaveType.CASUAL,
                LocalDate.of(2027, 12, 30),
                LocalDate.of(2028, 1, 2),
                "Personal work"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> leaveService.applyForLeave(request)
        );

        verify(leaveRepository, never()).save(any());
    }


    @Test
    void applyForLeaveShouldRejectOverlappingRequest() {

        when(leaveRepository
                .existsByEmployee_IdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        anyLong(), anyList(), any(), any()))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> leaveService.applyForLeave(validRequest())
        );

        verify(leaveRepository, never()).save(any());
    }


    @Test
    void applyForLeaveShouldRejectUserWithoutEmployeeProfile() {

        when(user.getEmployee()).thenReturn(null);

        assertThrows(
                IllegalStateException.class,
                () -> leaveService.applyForLeave(validRequest())
        );

        verify(leaveRepository, never()).save(any());
    }


    @Test
    void applyForLeaveShouldRejectMissingAuthentication() {

        SecurityContextHolder.clearContext();

        assertThrows(
                IllegalStateException.class,
                () -> leaveService.applyForLeave(validRequest())
        );

        verify(leaveRepository, never()).save(any());
    }


    @Test
    void reviewLeaveShouldApproveAndDeductBalance() {

        LeaveRequest leave = mock(LeaveRequest.class);

        when(leaveRepository.findById(1L))
                .thenReturn(Optional.of(leave));

        when(leave.getStatus()).thenReturn(LeaveStatus.PENDING);
        when(leave.getStartDate())
                .thenReturn(LocalDate.of(2027, 1, 10));
        when(leave.getEndDate())
                .thenReturn(LocalDate.of(2027, 1, 11));
        when(leave.getEmployee()).thenReturn(employee);
        when(leave.getLeaveType()).thenReturn(LeaveType.CASUAL);
        when(leave.getId()).thenReturn(1L);
        when(leave.getReason()).thenReturn("Personal work");

        when(leaveRepository.save(leave)).thenReturn(leave);

        LeaveResponse response =
                leaveService.reviewLeave(1L, LeaveStatus.APPROVED);

        verify(leaveBalanceService).deductLeave(
                employee,
                LeaveType.CASUAL,
                2027,
                2
        );

        verify(leave).setStatus(LeaveStatus.APPROVED);

        assertEquals(LeaveStatus.PENDING, response.status());
    }


    @Test
    void reviewLeaveShouldRejectWithoutDeductingBalance() {

        LeaveRequest leave = mock(LeaveRequest.class);

        when(leaveRepository.findById(1L))
                .thenReturn(Optional.of(leave));

        when(leave.getStatus()).thenReturn(LeaveStatus.PENDING);
        when(leave.getEmployee()).thenReturn(employee);
        when(leave.getLeaveType()).thenReturn(LeaveType.CASUAL);
        when(leave.getId()).thenReturn(1L);
        when(leave.getReason()).thenReturn("Personal work");

        when(leaveRepository.save(leave)).thenReturn(leave);

        leaveService.reviewLeave(1L, LeaveStatus.REJECTED);

        verify(leave).setStatus(LeaveStatus.REJECTED);

        verify(leaveBalanceService, never())
                .deductLeave(any(), any(), anyInt(), anyInt());
    }


    @Test
    void reviewLeaveShouldRejectAlreadyReviewedRequest() {

        LeaveRequest leave = mock(LeaveRequest.class);

        when(leaveRepository.findById(1L))
                .thenReturn(Optional.of(leave));

        when(leave.getStatus()).thenReturn(LeaveStatus.APPROVED);

        assertThrows(
                IllegalStateException.class,
                () -> leaveService.reviewLeave(1L, LeaveStatus.REJECTED)
        );

        verify(leaveRepository, never()).save(any());
    }



    @Test
    void reviewLeaveShouldRejectInvalidDecision() {

        LeaveRequest leave = mock(LeaveRequest.class);

        when(leaveRepository.findById(1L))
                .thenReturn(Optional.of(leave));

        when(leave.getStatus()).thenReturn(LeaveStatus.PENDING);

        assertThrows(
                IllegalArgumentException.class,
                () -> leaveService.reviewLeave(1L, LeaveStatus.PENDING)
        );

        verify(leaveRepository, never()).save(any());
    }



    @Test
    void reviewLeaveShouldThrowWhenRequestNotFound() {

        when(leaveRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> leaveService.reviewLeave(1L, LeaveStatus.APPROVED)
        );
    }
}
