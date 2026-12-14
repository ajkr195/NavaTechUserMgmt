package com.navatech.workflow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LookupOptionDto {
    private Long id;
    private String label;
    private String code;
    private String parentName;
}
