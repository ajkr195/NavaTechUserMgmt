package com.navatech.workflow.controller.api;

import com.navatech.workflow.dto.EnterpriseRequestDto;
import com.navatech.workflow.dto.EnterpriseResponseDto;
import com.navatech.workflow.service.AppEnterpriseService;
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
@RequestMapping("/api/admin/enterprises")
@RequiredArgsConstructor
public class AdminEnterpriseRestController {

    private final AppEnterpriseService enterpriseService;

    @GetMapping
    public PagedModel<EnterpriseResponseDto> list(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) Boolean active,
        @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return enterpriseService.getEnterprises(search, active, pageable);
    }

    @GetMapping("/{id}")
    public EnterpriseResponseDto getOne(@PathVariable Long id) {
        return enterpriseService.getEnterpriseById(id);
    }

    @PostMapping
    public ResponseEntity<EnterpriseResponseDto> create(@Valid @RequestBody EnterpriseRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(enterpriseService.createEnterprise(dto));
    }

    @PutMapping("/{id}")
    public EnterpriseResponseDto update(@PathVariable Long id, @Valid @RequestBody EnterpriseRequestDto dto) {
        return enterpriseService.updateEnterprise(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        enterpriseService.deleteEnterprise(id);
        return ResponseEntity.noContent().build();
    }
}
