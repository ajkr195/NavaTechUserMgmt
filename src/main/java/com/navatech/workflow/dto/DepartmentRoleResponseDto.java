package com.navatech.workflow.dto;

import com.navatech.workflow.enums.AppDepartmentRoleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentRoleResponseDto {
    private Long id;
    private Long enterpriseId;
    private String enterpriseName;
    private Long departmentId;
    private String departmentName;
    private String roleTitle;
    private AppDepartmentRoleType roleType;
    private String description;
    private boolean active;
    private LocalDateTime createdAt;
}
