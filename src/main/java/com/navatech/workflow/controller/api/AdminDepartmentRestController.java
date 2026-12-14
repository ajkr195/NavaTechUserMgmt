package com.navatech.workflow.controller.api;

import com.navatech.workflow.dto.DepartmentRequestDto;
import com.navatech.workflow.dto.DepartmentResponseDto;
import com.navatech.workflow.service.AppDepartmentService;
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
@RequestMapping("/api/admin/departments")
@RequiredArgsConstructor
public class AdminDepartmentRestController {

    private final AppDepartmentService departmentService;

    @GetMapping
    public PagedModel<DepartmentResponseDto> list(
        @RequestParam(required = false) Long enterpriseId,
        @RequestParam(required = false) String search,
        @RequestParam(required = false) Boolean active,
        @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return departmentService.getDepartments(enterpriseId, search, active, pageable);
    }

    @GetMapping("/{id}")
    public DepartmentResponseDto getOne(@PathVariable Long id) {
        return departmentService.getDepartmentById(id);
    }

    @PostMapping
    public ResponseEntity<DepartmentResponseDto> create(@Valid @RequestBody DepartmentRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(departmentService.createDepartment(dto));
    }

    @PutMapping("/{id}")
    public DepartmentResponseDto update(@PathVariable Long id, @Valid @RequestBody DepartmentRequestDto dto) {
        return departmentService.updateDepartment(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }
}
