
package com.teamflow.controller;

import com.teamflow.leave.dto.*;
import com.teamflow.service.LeaveService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@CrossOrigin(origins = "http://localhost:5173")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }


    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping
    public LeaveResponse applyForLeave(
            @Valid @RequestBody ApplyLeaveRequest request) {

        return leaveService.applyForLeave(request);
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/my")
    public List<LeaveResponse> getMyLeaves() {
        return leaveService.getMyLeaves();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    @GetMapping
    public List<LeaveResponse> getAllLeaves() {
        return leaveService.getAllLeaves();
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    @PutMapping("/{id}/decision")
    public LeaveResponse reviewLeave(
            @PathVariable Long id,
            @Valid @RequestBody LeaveDecisionRequest request) {

        return leaveService.reviewLeave(id, request);
    }
}
