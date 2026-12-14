package com.navatech.workflow.controller.api;

import com.navatech.workflow.dto.DepartmentRoleRequestDto;
import com.navatech.workflow.dto.DepartmentRoleResponseDto;
import com.navatech.workflow.enums.AppDepartmentRoleType;
import com.navatech.workflow.service.AppDepartmentRoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/department-roles")
@RequiredArgsConstructor
public class AdminDepartmentRoleRestController {

    private final AppDepartmentRoleService departmentRoleService;

    @GetMapping
    public PagedModel<DepartmentRoleResponseDto> list(
        @RequestParam(required = false) Long enterpriseId,
        @RequestParam(required = false) Long departmentId,
        @RequestParam(required = false) AppDepartmentRoleType roleType,
        @RequestParam(required = false) String search,
        @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return departmentRoleService.getDepartmentRoles(enterpriseId, departmentId, roleType, search, pageable);
    }

    @GetMapping("/{id}")
    public DepartmentRoleResponseDto getOne(@PathVariable Long id) {
        return departmentRoleService.getDepartmentRoleById(id);
    }

    @PostMapping
    public ResponseEntity<DepartmentRoleResponseDto> create(@Valid @RequestBody DepartmentRoleRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(departmentRoleService.createDepartmentRole(dto));
    }

    @PutMapping("/{id}")
    public DepartmentRoleResponseDto update(@PathVariable Long id, @Valid @RequestBody DepartmentRoleRequestDto dto) {
        return departmentRoleService.updateDepartmentRole(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        departmentRoleService.deleteDepartmentRole(id);
        return ResponseEntity.noContent().build();
    }
}
