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
public class EnterpriseResponseDto {
    private Long id;
    private String name;
    private String code;
    private String region;
    private String contactEmail;
    private boolean active;
    private int departmentCount;
    private int userCount;
    private LocalDateTime createdAt;
}
