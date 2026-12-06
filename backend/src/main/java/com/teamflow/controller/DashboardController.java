
package com.teamflow.controller;

import com.teamflow.dashboard.dto.DashboardResponse;
import com.teamflow.entity.User;
import com.teamflow.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    @PreAuthorize("isAuthenticated()")
    public DashboardResponse getDashboard() {

        return dashboardService.getDashboard(getLoggedInUser());
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal() instanceof User)) {

            throw new IllegalStateException(
                    "User is not authenticated"
            );
        }

        return (User) authentication.getPrincipal();
    }
}
