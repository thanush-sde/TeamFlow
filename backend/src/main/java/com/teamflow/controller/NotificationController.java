
package com.teamflow.controller;

import com.teamflow.entity.User;
import com.teamflow.notification.dto.NotificationResponse;
import com.teamflow.service.NotificationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("hasRole('EMPLOYEE')")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/my")
    public List<NotificationResponse> getMyNotifications() {

        return notificationService.getMyNotifications(
                getLoggedInUser()
        );
    }

    @PatchMapping("/{notificationId}/read")
    public NotificationResponse markAsRead(
            @PathVariable Long notificationId) {

        return notificationService.markAsRead(
                notificationId, getLoggedInUser()
        );
    }

    @GetMapping("/unread-count")
    public long getUnreadCount() {

        return notificationService.getUnreadCount(
                getLoggedInUser()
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
