
package com.teamflow.repository;

import com.teamflow.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    @Query("""
            SELECT n
            FROM Notification n
            JOIN FETCH n.announcement a
            WHERE n.user.id = :userId
            AND (a.expiryDate IS NULL OR a.expiryDate >= :today)
            ORDER BY n.createdAt DESC
            """)
    List<Notification> findVisibleNotificationsByUserId(
            @Param("userId") Long userId,
            @Param("today") LocalDate today
    );

    List<Notification> findAllByUser_IdOrderByCreatedAtDesc(Long userId);

    Optional<Notification> findByIdAndUser_Id(
            Long notificationId,
            Long userId
    );

    long countByUser_IdAndReadFalse(Long userId);
}
