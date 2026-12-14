package com.navatech.workflow.dto;

import com.navatech.workflow.enums.AppRoleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private boolean enabled;
    private Long enterpriseId;
    private String enterpriseName;
    private Set<AppRoleType> roles;
    private List<LookupOptionDto> departments;
    private List<LookupOptionDto> departmentRoles;
    private LocalDateTime createdAt;
}
