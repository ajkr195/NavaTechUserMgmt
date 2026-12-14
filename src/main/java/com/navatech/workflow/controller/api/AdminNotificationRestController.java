package com.navatech.workflow.controller.api;

import com.navatech.workflow.dto.NotificationActionRequestDto;
import com.navatech.workflow.dto.NotificationResponseDto;
import com.navatech.workflow.enums.NotificationStatus;
import com.navatech.workflow.service.AppNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/notifications")
@RequiredArgsConstructor
public class AdminNotificationRestController {

    private final AppNotificationService notificationService;

    @GetMapping
    public PagedModel<NotificationResponseDto> list(
        @RequestParam(required = false) NotificationStatus status,
        @RequestParam(required = false) String search,
        @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return notificationService.getNotifications(status, search, pageable);
    }

    @GetMapping("/bell")
    public Map<String, Object> getBellSummary() {
        long unreadCount = notificationService.getUnreadCount();
        List<NotificationResponseDto> recent = notificationService.getRecentBellNotifications();
        return Map.of(
            "unreadCount", unreadCount,
            "items", recent
        );
    }

    @PostMapping("/{id}/action")
    public NotificationResponseDto takeAction(
        @PathVariable Long id,
        @RequestBody NotificationActionRequestDto request,
        Authentication auth
    ) {
        return notificationService.takeAction(id, request, auth.getName());
    }
}
