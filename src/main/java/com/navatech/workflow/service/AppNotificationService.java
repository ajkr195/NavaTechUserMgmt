package com.navatech.workflow.service;

import com.navatech.workflow.dto.NotificationActionRequestDto;
import com.navatech.workflow.dto.NotificationResponseDto;
import com.navatech.workflow.entity.*;
import com.navatech.workflow.enums.NotificationStatus;
import com.navatech.workflow.enums.NotificationType;
import com.navatech.workflow.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AppNotificationService {

    private final AppNotificationRepository notificationRepository;
    private final AppUserRepository userRepository;
    private final AppEnterpriseRepository enterpriseRepository;
    private final AppDepartmentRepository departmentRepository;
    private final AppDepartmentRoleRepository departmentRoleRepository;
    private final EmailNotificationService emailNotificationService;

    private static final List<NotificationStatus> OPEN_STATUSES = List.of(
        NotificationStatus.UNREAD,
        NotificationStatus.ACTION_REQUIRED
    );

    @Transactional(readOnly = true)
    public long getUnreadCount() {
        return notificationRepository.countByStatusIn(OPEN_STATUSES);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponseDto> getRecentBellNotifications() {
        return notificationRepository.findTop10ByStatusInOrderByCreatedAtDesc(OPEN_STATUSES)
            .stream()
            .map(this::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public PagedModel<NotificationResponseDto> getNotifications(NotificationStatus status, String search, Pageable pageable) {
        Page<NotificationResponseDto> page = notificationRepository
            .searchNotifications(status, search, pageable)
            .map(this::toDto);
        return new PagedModel<>(page);
    }

    @Transactional
    public void logUserActivity(AppUser user, String title, String message, NotificationType type, NotificationStatus status) {
        AppNotification notification = AppNotification.builder()
            .user(user)
            .title(title)
            .message(message)
            .type(type)
            .status(status)
            .build();
        notificationRepository.save(notification);
    }

    @Transactional
    public NotificationResponseDto takeAction(Long notificationId, NotificationActionRequestDto actionDto, String adminEmail) {
        AppNotification notification = notificationRepository.findDetailedById(notificationId)
            .orElseThrow(() -> new EntityNotFoundException("Notification not found with id: " + notificationId));

        if (actionDto.isDismissOnly()) {
            notification.setStatus(NotificationStatus.DISMISSED);
            notification.setActionTakenBy(adminEmail);
            notification.setActionNotes(actionDto.getActionNotes() != null ? actionDto.getActionNotes() : "Dismissed by AppAdmin");
            notification.setResolvedAt(LocalDateTime.now());
            return toDto(notificationRepository.save(notification));
        }

        AppUser targetUser = userRepository.findDetailedById(notification.getUser().getId())
            .orElseThrow(() -> new EntityNotFoundException("Associated user not found"));

        if (actionDto.getEnterpriseId() != null) {
            AppEnterprise enterprise = enterpriseRepository.findById(actionDto.getEnterpriseId())
                .orElseThrow(() -> new EntityNotFoundException("Enterprise not found with id: " + actionDto.getEnterpriseId()));
            targetUser.setEnterprise(enterprise);
        }

        if (actionDto.getRoles() != null && !actionDto.getRoles().isEmpty()) {
            targetUser.setRoles(new HashSet<>(actionDto.getRoles()));
        }

        if (actionDto.getDepartmentIds() != null) {
            Set<AppDepartment> validDepts = new HashSet<>(departmentRepository.findAllById(actionDto.getDepartmentIds()));
            if (targetUser.getEnterprise() != null) {
                Long entId = targetUser.getEnterprise().getId();
                boolean mismatch = validDepts.stream().anyMatch(d -> !d.getEnterprise().getId().equals(entId));
                if (mismatch) {
                    throw new IllegalArgumentException("Selected departments must belong to the user's enterprise.");
                }
            }
            targetUser.setDepartments(validDepts);
        }

        if (actionDto.getDepartmentRoleIds() != null) {
            Set<AppDepartmentRole> validRoles = new HashSet<>(departmentRoleRepository.findAllById(actionDto.getDepartmentRoleIds()));
            Set<Long> allowedDeptIds = targetUser.getDepartments().stream()
                .map(AppDepartment::getId)
                .collect(java.util.stream.Collectors.toSet());
            boolean invalidRole = validRoles.stream().anyMatch(r -> !allowedDeptIds.contains(r.getDepartment().getId()));
            if (invalidRole) {
                throw new IllegalArgumentException("Selected department roles must belong to the user's assigned departments.");
            }
            targetUser.setDepartmentRoles(validRoles);
        }

        boolean wasDisabled = !targetUser.isEnabled();
        targetUser.setEnabled(actionDto.isEnableUser());
        userRepository.save(targetUser);

        notification.setStatus(NotificationStatus.RESOLVED);
        notification.setActionTakenBy(adminEmail);
        notification.setActionNotes(actionDto.getActionNotes() != null && !actionDto.getActionNotes().isBlank()
            ? actionDto.getActionNotes()
            : (actionDto.isEnableUser() ? "Account activated and roles provisioned." : "Account updated."));
        notification.setResolvedAt(LocalDateTime.now());
        notificationRepository.save(notification);

        if (wasDisabled && targetUser.isEnabled()) {
            emailNotificationService.sendWorkflowEmail(
                targetUser.getEmail(),
                "Your NavaTech Account Has Been Activated",
                "Hello " + targetUser.getFirstName() + ", your NavaTech account has been approved and enabled by " + adminEmail + "."
            );
        }

        return toDto(notification);
    }

    public NotificationResponseDto toDto(AppNotification n) {
        AppUser u = n.getUser();
        return NotificationResponseDto.builder()
            .id(n.getId())
            .title(n.getTitle())
            .message(n.getMessage())
            .type(n.getType())
            .status(n.getStatus())
            .userId(u.getId())
            .userFullName(u.getFirstName() + " " + u.getLastName())
            .userEmail(u.getEmail())
            .userEnabled(u.isEnabled())
            .enterpriseId(u.getEnterprise() != null ? u.getEnterprise().getId() : null)
            .enterpriseName(u.getEnterprise() != null ? u.getEnterprise().getName() : "Unassigned")
            .actionTakenBy(n.getActionTakenBy())
            .actionNotes(n.getActionNotes())
            .createdAt(n.getCreatedAt())
            .resolvedAt(n.getResolvedAt())
            .build();
    }
}
