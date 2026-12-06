
package com.teamflow.controller;

import com.teamflow.entity.User;
import com.teamflow.leave.dto.LeaveBalanceResponse;
import com.teamflow.service.LeaveBalanceService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Year;
import java.util.List;

@RestController
@RequestMapping("/api/leaves/balance")
public class LeaveBalanceController {

    private final LeaveBalanceService balanceService;

    public LeaveBalanceController(LeaveBalanceService balanceService) {
        this.balanceService = balanceService;
    }

    // Employee views their own balance
    @GetMapping("/my")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public List<LeaveBalanceResponse> getMyBalance(
            Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        if (user.getEmployee() == null) {
            throw new IllegalStateException(
                    "Your account is not linked to an employee profile");
        }

        return balanceService.getMyBalances(
                user.getEmployee().getId(),
                Year.now().getValue()
        );
    }

    // Admin and HR can view an employee's balance
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public List<LeaveBalanceResponse> getEmployeeBalance(
            @PathVariable Long employeeId) {

        return balanceService.getMyBalances(
                employeeId,
                Year.now().getValue()
        );
    }
}
