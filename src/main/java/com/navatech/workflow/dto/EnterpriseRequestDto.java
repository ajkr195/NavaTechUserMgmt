package com.navatech.workflow.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnterpriseRequestDto {

    @NotBlank(message = "Enterprise name is required")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "Enterprise code is required")
    @Size(max = 50)
    private String code;

    @Size(max = 120)
    private String region;

    @Email(message = "Invalid contact email")
    @Size(max = 150)
    private String contactEmail;

    @Builder.Default
    private boolean active = true;
}
