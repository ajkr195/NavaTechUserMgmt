package com.navatech.workflow.dto;

import com.navatech.workflow.enums.AppRoleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationActionRequestDto {

    private boolean enableUser;

    private boolean dismissOnly;

    private Long enterpriseId;

    @Builder.Default
    private Set<AppRoleType> roles = new HashSet<>();

    @Builder.Default
    private Set<Long> departmentIds = new HashSet<>();

    @Builder.Default
    private Set<Long> departmentRoleIds = new HashSet<>();

    private String actionNotes;
}
