package com.navatech.workflow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentResponseDto {
    private Long id;
    private Long enterpriseId;
    private String enterpriseName;
    private String name;
    private String code;
    private String description;
    private boolean active;
    private int roleCount;
    private int userCount;
    private LocalDateTime createdAt;
}
