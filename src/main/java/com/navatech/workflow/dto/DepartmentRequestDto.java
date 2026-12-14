package com.navatech.workflow.dto;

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
public class DepartmentRequestDto {

    @NotNull(message = "Enterprise is required")
    private Long enterpriseId;

    @NotBlank(message = "Department name is required")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "Department code is required")
    @Size(max = 50)
    private String code;

    @Size(max = 300)
    private String description;

    @Builder.Default
    private boolean active = true;
}
