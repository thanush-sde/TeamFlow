
package com.teamflow.controller;

import com.teamflow.announcement.dto.AnnouncementRequest;
import com.teamflow.announcement.dto.AnnouncementResponse;
import com.teamflow.entity.User;
import com.teamflow.service.AnnouncementService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(
            AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public AnnouncementResponse createAnnouncement(
            @Valid @RequestBody AnnouncementRequest request) {

        return announcementService.createAnnouncement(
                request, getLoggedInUser()
        );
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<AnnouncementResponse> getAnnouncements() {

        return announcementService.getAnnouncements(
                getLoggedInUser()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public AnnouncementResponse getAnnouncement(
            @PathVariable Long id) {

        return announcementService.getAnnouncement(
                id, getLoggedInUser()
        );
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
