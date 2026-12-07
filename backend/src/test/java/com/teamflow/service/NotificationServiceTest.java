
package com.teamflow.service;

import com.teamflow.entity.Announcement;
import com.teamflow.entity.Notification;
import com.teamflow.entity.User;
import com.teamflow.notification.dto.NotificationResponse;
import com.teamflow.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private User user;

    @InjectMocks
    private NotificationService notificationService;

    private Announcement createAnnouncement() {

        Announcement announcement = new Announcement();

        announcement.setTitle("Company Update");
        announcement.setDescription("Important company announcement");
        announcement.setExpiryDate(LocalDate.now().plusDays(5));

        return announcement;
    }

    private Notification createNotification(
            User notificationUser,
            Announcement announcement
    ) {

        Notification notification = new Notification();

        notification.setUser(notificationUser);
        notification.setAnnouncement(announcement);
        notification.setRead(false);

        return notification;
    }

    @Test
    void createNotificationSuccessfully() {

        Announcement announcement = createAnnouncement();

        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.createNotification(user, announcement);

        ArgumentCaptor<Notification> captor =
                ArgumentCaptor.forClass(Notification.class);

        verify(notificationRepository).save(captor.capture());

        Notification savedNotification = captor.getValue();

        assertEquals(user, savedNotification.getUser());
        assertEquals(announcement, savedNotification.getAnnouncement());
        assertFalse(savedNotification.isRead());
    }

    @Test
    void getMyNotificationsSuccessfully() {

        when(user.getId()).thenReturn(1L);

        Announcement announcement = createAnnouncement();

        Notification notification =
                createNotification(user, announcement);

        when(notificationRepository.findVisibleNotificationsByUserId(
                eq(1L),
                any(LocalDate.class)
        )).thenReturn(List.of(notification));

        List<NotificationResponse> responses =
                notificationService.getMyNotifications(user);

        assertNotNull(responses);
        assertEquals(1, responses.size());

        assertEquals("Company Update", responses.get(0).title());

        assertEquals(
                "Important company announcement",
                responses.get(0).description()
        );

        assertFalse(responses.get(0).read());

        verify(notificationRepository)
                .findVisibleNotificationsByUserId(
                        eq(1L),
                        any(LocalDate.class)
                );
    }

    @Test
    void getMyNotificationsReturnsEmptyListWhenNoNotificationsExist() {

        when(user.getId()).thenReturn(1L);

        when(notificationRepository.findVisibleNotificationsByUserId(
                eq(1L),
                any(LocalDate.class)
        )).thenReturn(List.of());

        List<NotificationResponse> responses =
                notificationService.getMyNotifications(user);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void markNotificationAsReadSuccessfully() {

        when(user.getId()).thenReturn(1L);

        Announcement announcement = createAnnouncement();

        Notification notification =
                createNotification(user, announcement);

        when(notificationRepository.findByIdAndUser_Id(10L, 1L))
                .thenReturn(Optional.of(notification));

        NotificationResponse response =
                notificationService.markAsRead(10L, user);

        assertNotNull(response);
        assertTrue(notification.isRead());
        assertNotNull(notification.getReadAt());
        assertTrue(response.read());

        verify(notificationRepository)
                .findByIdAndUser_Id(10L, 1L);
    }

    @Test
    void markAlreadyReadNotificationSuccessfully() {

        when(user.getId()).thenReturn(1L);

        Announcement announcement = createAnnouncement();

        Notification notification =
                createNotification(user, announcement);

        LocalDateTime existingReadTime =
                LocalDateTime.now().minusHours(1);

        notification.setRead(true);
        notification.setReadAt(existingReadTime);

        when(notificationRepository.findByIdAndUser_Id(10L, 1L))
                .thenReturn(Optional.of(notification));

        NotificationResponse response =
                notificationService.markAsRead(10L, user);

        assertNotNull(response);
        assertTrue(notification.isRead());

        assertEquals(
                existingReadTime,
                notification.getReadAt()
        );

        verify(notificationRepository)
                .findByIdAndUser_Id(10L, 1L);

        verify(notificationRepository, never())
                .save(any(Notification.class));
    }

    @Test
    void markNotificationAsReadFailsWhenNotificationNotFound() {

        when(user.getId()).thenReturn(1L);

        when(notificationRepository.findByIdAndUser_Id(99L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.markAsRead(99L, user)
        );

        verify(notificationRepository)
                .findByIdAndUser_Id(99L, 1L);
    }

    @Test
    void getUnreadCountSuccessfully() {

        when(user.getId()).thenReturn(1L);

        when(notificationRepository.countByUser_IdAndReadFalse(1L))
                .thenReturn(5L);

        long unreadCount =
                notificationService.getUnreadCount(user);

        assertEquals(5L, unreadCount);

        verify(notificationRepository)
                .countByUser_IdAndReadFalse(1L);
    }

    @Test
    void getUnreadCountReturnsZeroWhenNoUnreadNotificationsExist() {

        when(user.getId()).thenReturn(1L);

        when(notificationRepository.countByUser_IdAndReadFalse(1L))
                .thenReturn(0L);

        long unreadCount =
                notificationService.getUnreadCount(user);

        assertEquals(0L, unreadCount);
    }
}
