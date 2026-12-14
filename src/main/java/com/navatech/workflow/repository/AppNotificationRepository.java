package com.navatech.workflow.repository;

import com.navatech.workflow.entity.AppNotification;
import com.navatech.workflow.enums.NotificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AppNotificationRepository extends JpaRepository<AppNotification, Long> {

    long countByStatusIn(List<NotificationStatus> statuses);

    @EntityGraph(attributePaths = {"user", "user.enterprise", "user.roles", "user.departments", "user.departmentRoles"})
    Optional<AppNotification> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"user", "user.enterprise"})
    List<AppNotification> findTop10ByStatusInOrderByCreatedAtDesc(List<NotificationStatus> statuses);

    @EntityGraph(attributePaths = {"user", "user.enterprise"})
    @Query("""
        SELECT n FROM AppNotification n
        WHERE (:status IS NULL OR n.status = :status)
          AND (:search IS NULL OR :search = ''
               OR LOWER(n.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(n.message) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(n.user.email) LIKE LOWER(CONCAT('%', :search, '%')))
    """)
    Page<AppNotification> searchNotifications(
        @Param("status") NotificationStatus status,
        @Param("search") String search,
        Pageable pageable
    );
}
