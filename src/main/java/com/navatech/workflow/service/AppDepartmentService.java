package com.navatech.workflow.service;

import com.navatech.workflow.dto.DepartmentRequestDto;
import com.navatech.workflow.dto.DepartmentResponseDto;
import com.navatech.workflow.dto.LookupOptionDto;
import com.navatech.workflow.entity.AppDepartment;
import com.navatech.workflow.entity.AppEnterprise;
import com.navatech.workflow.repository.AppDepartmentRepository;
import com.navatech.workflow.repository.AppEnterpriseRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AppDepartmentService {

    private final AppDepartmentRepository departmentRepository;
    private final AppEnterpriseRepository enterpriseRepository;

    @Transactional(readOnly = true)
    public PagedModel<DepartmentResponseDto> getDepartments(Long enterpriseId, String search, Boolean active, Pageable pageable) {
        Page<DepartmentResponseDto> page = departmentRepository
            .searchDepartments(enterpriseId, search, active, pageable)
            .map(this::toDto);
        return new PagedModel<>(page);
    }

    @Transactional(readOnly = true)
    public DepartmentResponseDto getDepartmentById(Long id) {
        AppDepartment dept = departmentRepository.findWithEnterpriseById(id)
            .orElseThrow(() -> new EntityNotFoundException("Department not found with id: " + id));
        return toDto(dept);
    }

    @Transactional(readOnly = true)
    public List<LookupOptionDto> getDepartmentsByEnterprise(Long enterpriseId) {
        if (enterpriseId == null) {
            return List.of();
        }
        return departmentRepository.findAllByEnterpriseIdAndActiveTrueOrderByNameAsc(enterpriseId).stream()
            .map(d -> LookupOptionDto.builder()
                .id(d.getId())
                .label(d.getName())
                .code(d.getCode())
                .build())
            .toList();
    }

    @Transactional
    public DepartmentResponseDto createDepartment(DepartmentRequestDto dto) {
        AppEnterprise enterprise = enterpriseRepository.findById(dto.getEnterpriseId())
            .orElseThrow(() -> new EntityNotFoundException("Enterprise not found with id: " + dto.getEnterpriseId()));

        if (departmentRepository.existsByEnterpriseIdAndCodeIgnoreCase(enterprise.getId(), dto.getCode().trim())) {
            throw new IllegalArgumentException("Department code already exists in this enterprise.");
        }

        AppDepartment department = AppDepartment.builder()
            .enterprise(enterprise)
            .name(dto.getName().trim())
            .code(dto.getCode().trim().toUpperCase())
            .description(dto.getDescription())
            .active(dto.isActive())
            .build();

        return toDto(departmentRepository.save(department));
    }

    @Transactional
    public DepartmentResponseDto updateDepartment(Long id, DepartmentRequestDto dto) {
        AppDepartment department = departmentRepository.findWithEnterpriseById(id)
            .orElseThrow(() -> new EntityNotFoundException("Department not found with id: " + id));

        AppEnterprise enterprise = enterpriseRepository.findById(dto.getEnterpriseId())
            .orElseThrow(() -> new EntityNotFoundException("Enterprise not found with id: " + dto.getEnterpriseId()));

        department.setEnterprise(enterprise);
        department.setName(dto.getName().trim());
        department.setCode(dto.getCode().trim().toUpperCase());
        department.setDescription(dto.getDescription());
        department.setActive(dto.isActive());

        return toDto(departmentRepository.save(department));
    }

    @Transactional
    public void deleteDepartment(Long id) {
        AppDepartment department = departmentRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Department not found with id: " + id));
        departmentRepository.delete(department);
    }

    private DepartmentResponseDto toDto(AppDepartment d) {
        return DepartmentResponseDto.builder()
            .id(d.getId())
            .enterpriseId(d.getEnterprise().getId())
            .enterpriseName(d.getEnterprise().getName())
            .name(d.getName())
            .code(d.getCode())
            .description(d.getDescription())
            .active(d.isActive())
            .roleCount(d.getDepartmentRoles() != null ? d.getDepartmentRoles().size() : 0)
            .userCount(d.getUsers() != null ? d.getUsers().size() : 0)
            .createdAt(d.getCreatedAt())
            .build();
    }
}
