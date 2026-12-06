
package com.teamflow.service;

import com.teamflow.entity.Announcement;
import com.teamflow.entity.Notification;
import com.teamflow.entity.User;
import com.teamflow.notification.dto.NotificationResponse;
import com.teamflow.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(
            NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void createNotification(
            User user,
            Announcement announcement) {

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setAnnouncement(announcement);

        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(User user) {

        return notificationRepository
                .findAllByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .filter(notification ->
                        notification.getAnnouncement().getExpiryDate() == null
                                || !notification.getAnnouncement()
                                .getExpiryDate().isBefore(
                                        java.time.LocalDate.now()))
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public NotificationResponse markAsRead(
            Long notificationId,
            User user) {

        Notification notification = notificationRepository
                .findByIdAndUser_Id(notificationId, user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Notification not found"
                        ));

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
        }

        return toResponse(notificationRepository.save(notification));
    }

    public long getUnreadCount(User user) {
        return notificationRepository
                .countByUser_IdAndReadFalse(user.getId());
    }

    private NotificationResponse toResponse(
            Notification notification) {

        Announcement announcement = notification.getAnnouncement();

        return new NotificationResponse(
                notification.getId(),
                announcement.getId(),
                announcement.getTitle(),
                announcement.getDescription(),
                notification.isRead(),
                notification.getCreatedAt(),
                notification.getReadAt()
        );
    }
}
