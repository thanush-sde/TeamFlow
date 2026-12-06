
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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveBalanceService leaveBalanceService;

    public LeaveService(
            LeaveRepository leaveRepository,
            EmployeeRepository employeeRepository,
            LeaveBalanceService leaveBalanceService) {

        this.leaveRepository = leaveRepository;
        this.employeeRepository = employeeRepository;
        this.leaveBalanceService = leaveBalanceService;
    }


    @Transactional
    public LeaveResponse applyForLeave(ApplyLeaveRequest request) {

        User user = getLoggedInUser();

        if (user.getEmployee() == null) {
            throw new IllegalStateException(
                    "Your account is not linked to an employee profile");
        }

        Employee employee = user.getEmployee();

        LocalDate startDate = request.startDate();
        LocalDate endDate = request.endDate();


        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Leave start date cannot be in the past");
        }

        if (startDate.getYear() != endDate.getYear()) {
            throw new IllegalArgumentException(
                    "Leave dates must be within the same calendar year");
        }


        boolean overlapping = leaveRepository
                .existsByEmployee_IdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        employee.getId(),
                        List.of(
                                LeaveStatus.PENDING,
                                LeaveStatus.APPROVED
                        ),
                        endDate,
                        startDate
                );

        if (overlapping) {
            throw new IllegalStateException(
                    "You already have a pending or approved leave during these dates");
        }


        LeaveRequest leave = new LeaveRequest();

        leave.setEmployee(employee);
        leave.setLeaveType(request.leaveType());
        leave.setStartDate(startDate);
        leave.setEndDate(endDate);
        leave.setReason(request.reason());
        leave.setStatus(LeaveStatus.PENDING);

        LeaveRequest savedLeave = leaveRepository.save(leave);

        return toResponse(savedLeave);
    }


    public List<LeaveResponse> getMyLeaves() {

        User user = getLoggedInUser();

        if (user.getEmployee() == null) {
            throw new IllegalStateException(
                    "Your account is not linked to an employee profile");
        }

        Long employeeId = user.getEmployee().getId();

        return leaveRepository
                .findByEmployee_IdOrderByCreatedAtDesc(employeeId)
                .stream()
                .map(this::toResponse)
                .toList();
    }


    public List<LeaveResponse> getAllLeaves() {

        return leaveRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }


    @Transactional
    public LeaveResponse reviewLeave(
            Long id,
            LeaveStatus decision) {

        LeaveRequest leave = leaveRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Leave request not found"));


        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException(
                    "This leave request has already been reviewed");
        }

        if (decision != LeaveStatus.APPROVED
                && decision != LeaveStatus.REJECTED) {

            throw new IllegalArgumentException(
                    "Decision must be APPROVED or REJECTED");
        }


        if (decision == LeaveStatus.APPROVED) {

            int days = (int) ChronoUnit.DAYS.between(
                    leave.getStartDate(),
                    leave.getEndDate()
            ) + 1;

            leaveBalanceService.deductLeave(
                    leave.getEmployee(),
                    leave.getLeaveType(),
                    leave.getStartDate().getYear(),
                    days
            );
        }

        leave.setStatus(decision);

        LeaveRequest savedLeave = leaveRepository.save(leave);

        return toResponse(savedLeave);
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal() instanceof User)) {

            throw new IllegalStateException(
                    "Authenticated user not found");
        }

        return (User) authentication.getPrincipal();
    }


    private LeaveResponse toResponse(LeaveRequest leave) {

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
