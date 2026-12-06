
package com.teamflow.controller;

import com.teamflow.entity.LeaveStatus;
import com.teamflow.leave.dto.ApplyLeaveRequest;
import com.teamflow.leave.dto.LeaveDecisionRequest;
import com.teamflow.leave.dto.LeaveResponse;
import com.teamflow.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public LeaveResponse applyForLeave(
            @Valid @RequestBody ApplyLeaveRequest request) {
        return leaveService.applyForLeave(request);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public List<LeaveResponse> getMyLeaves() {
        return leaveService.getMyLeaves();
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public List<LeaveResponse> getAllLeaves() {
        return leaveService.getAllLeaves();
    }

    @PutMapping("/{id}/decision")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public LeaveResponse reviewLeave(
            @PathVariable Long id,
            @Valid @RequestBody LeaveDecisionRequest request) {

        return leaveService.reviewLeave(id, request.status());
    }
}
