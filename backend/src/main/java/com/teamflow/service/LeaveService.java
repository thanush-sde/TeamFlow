
package com.teamflow.service;

import com.teamflow.entity.*;
import com.teamflow.exception.*;
import com.teamflow.leave.dto.*;
import com.teamflow.repository.EmployeeRepository;
import com.teamflow.repository.LeaveRepository;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;

    public LeaveService(
            LeaveRepository leaveRepository,
            EmployeeRepository employeeRepository) {

        this.leaveRepository = leaveRepository;
        this.employeeRepository = employeeRepository;
    }

    public LeaveResponse applyForLeave(ApplyLeaveRequest request) {

        User user = getLoggedInUser();

        if (user.getEmployee() == null) {
            throw new IllegalStateException(
                    "Your account is not linked to an employee profile. Contact ADMIN."
            );
        }

        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        if (request.startDate().isBefore(java.time.LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Leave start date cannot be in the past"
            );
        }

        LeaveRequest leave = new LeaveRequest();
        leave.setEmployee(user.getEmployee());
        leave.setLeaveType(request.leaveType());
        leave.setStartDate(request.startDate());
        leave.setEndDate(request.endDate());
        leave.setReason(request.reason());
        leave.setStatus(LeaveStatus.PENDING);

        return convertToResponse(leaveRepository.save(leave));
    }

    public List<LeaveResponse> getMyLeaves() {

        User user = getLoggedInUser();

        if (user.getEmployee() == null) {
            throw new IllegalStateException(
                    "Your account is not linked to an employee profile"
            );
        }

        return leaveRepository
                .findByEmployee_IdOrderByCreatedAtDesc(user.getEmployee().getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<LeaveResponse> getAllLeaves() {

        return leaveRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public LeaveResponse reviewLeave(
            Long leaveId,
            LeaveDecisionRequest request) {

        LeaveRequest leave = leaveRepository.findById(leaveId)
                .orElseThrow(() ->
                        new RuntimeException("Leave request not found")
                );

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending leave requests can be reviewed"
            );
        }

        if (request.status() != LeaveStatus.APPROVED
                && request.status() != LeaveStatus.REJECTED) {
            throw new IllegalArgumentException(
                    "Decision must be APPROVED or REJECTED"
            );
        }

        leave.setStatus(request.status());

        return convertToResponse(leaveRepository.save(leave));
    }

    private User getLoggedInUser() {

        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        if (!(principal instanceof User user)) {
            throw new IllegalStateException(
                    "Authenticated user could not be identified"
            );
        }

        return user;
    }

    private LeaveResponse convertToResponse(LeaveRequest leave) {

        Employee employee = leave.getEmployee();

        return new LeaveResponse(
                leave.getId(),
                employee.getId(),
                employee.getFirstName() + " " + employee.getLastName(),
                leave.getLeaveType(),
                leave.getStartDate(),
                leave.getEndDate(),
                leave.getReason(),
                leave.getStatus(),
                leave.getCreatedAt()
        );
    }
}
