package com.navatech.workflow.dto;

import com.navatech.workflow.enums.NotificationStatus;
import com.navatech.workflow.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponseDto {
    private Long id;
    private String title;
    private String message;
    private NotificationType type;
    private NotificationStatus status;
    private Long userId;
    private String userFullName;
    private String userEmail;
    private boolean userEnabled;
    private Long enterpriseId;
    private String enterpriseName;
    private String actionTakenBy;
    private String actionNotes;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
}
