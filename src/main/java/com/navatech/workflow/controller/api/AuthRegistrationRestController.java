package com.navatech.workflow.controller.api;

import com.navatech.workflow.dto.LookupOptionDto;
import com.navatech.workflow.dto.UserRegistrationRequestDto;
import com.navatech.workflow.dto.UserResponseDto;
import com.navatech.workflow.service.AppDepartmentService;
import com.navatech.workflow.service.AppEnterpriseService;
import com.navatech.workflow.service.AppUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class AuthRegistrationRestController {

    private final AppUserService userService;
    private final AppEnterpriseService enterpriseService;
    private final AppDepartmentService departmentService;

    @GetMapping("/enterprises")
    public List<LookupOptionDto> listActiveEnterprises() {
        return enterpriseService.getEnterpriseLookups();
    }

    @GetMapping("/enterprises/{enterpriseId}/departments")
    public List<LookupOptionDto> listEnterpriseDepartments(@PathVariable Long enterpriseId) {
        return departmentService.getDepartmentsByEnterprise(enterpriseId);
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody UserRegistrationRequestDto request) {
        UserResponseDto created = userService.registerPublicUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
