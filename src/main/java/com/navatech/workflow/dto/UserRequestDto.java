package com.navatech.workflow.dto;

import com.navatech.workflow.enums.AppRoleType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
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
public class UserRequestDto {

    @NotBlank(message = "First name is required")
    @Size(max = 80)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 80)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 160)
    private String email;

    @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
    private String password;

    private Long enterpriseId;

    private boolean enabled;

    @NotEmpty(message = "At least one application role is required")
    @Builder.Default
    private Set<AppRoleType> roles = new HashSet<>();

    @Builder.Default
    private Set<Long> departmentIds = new HashSet<>();

    @Builder.Default
    private Set<Long> departmentRoleIds = new HashSet<>();
}
