package com.navatech.workflow.dto;

import com.navatech.workflow.enums.AppDepartmentRoleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentRoleRequestDto {

    @NotNull(message = "Department is required")
    private Long departmentId;

    @NotBlank(message = "Role title is required")
    @Size(max = 120)
    private String roleTitle;

    @NotNull(message = "Department role classification is required")
    private AppDepartmentRoleType roleType;

    @Size(max = 300)
    private String description;

    @Builder.Default
    private boolean active = true;
}
