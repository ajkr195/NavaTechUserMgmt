package com.navatech.workflow.service;

import com.navatech.workflow.dto.DepartmentRoleRequestDto;
import com.navatech.workflow.dto.DepartmentRoleResponseDto;
import com.navatech.workflow.dto.LookupOptionDto;
import com.navatech.workflow.entity.AppDepartment;
import com.navatech.workflow.entity.AppDepartmentRole;
import com.navatech.workflow.enums.AppDepartmentRoleType;
import com.navatech.workflow.repository.AppDepartmentRepository;
import com.navatech.workflow.repository.AppDepartmentRoleRepository;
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
public class AppDepartmentRoleService {

    private final AppDepartmentRoleRepository departmentRoleRepository;
    private final AppDepartmentRepository departmentRepository;

    @Transactional(readOnly = true)
    public PagedModel<DepartmentRoleResponseDto> getDepartmentRoles(
        Long enterpriseId,
        Long departmentId,
        AppDepartmentRoleType roleType,
        String search,
        Pageable pageable
    ) {
        Page<DepartmentRoleResponseDto> page = departmentRoleRepository
            .searchDepartmentRoles(enterpriseId, departmentId, roleType, search, pageable)
            .map(this::toDto);
        return new PagedModel<>(page);
    }

    @Transactional(readOnly = true)
    public DepartmentRoleResponseDto getDepartmentRoleById(Long id) {
        AppDepartmentRole role = departmentRoleRepository.findWithHierarchyById(id)
            .orElseThrow(() -> new EntityNotFoundException("Department role not found with id: " + id));
        return toDto(role);
    }

    @Transactional(readOnly = true)
    public List<LookupOptionDto> getRolesByDepartmentIds(List<Long> departmentIds) {
        if (departmentIds == null || departmentIds.isEmpty()) {
            return List.of();
        }
        return departmentRoleRepository
            .findAllByDepartmentIdInAndActiveTrueOrderByDepartmentNameAscRoleTitleAsc(departmentIds)
            .stream()
            .map(r -> LookupOptionDto.builder()
                .id(r.getId())
                .label(r.getRoleTitle() + " (" + r.getRoleType().name() + ")")
                .code(r.getRoleType().name())
                .parentName(r.getDepartment().getName())
                .build())
            .toList();
    }

    @Transactional
    public DepartmentRoleResponseDto createDepartmentRole(DepartmentRoleRequestDto dto) {
        AppDepartment department = departmentRepository.findWithEnterpriseById(dto.getDepartmentId())
            .orElseThrow(() -> new EntityNotFoundException("Department not found with id: " + dto.getDepartmentId()));

        if (departmentRoleRepository.existsByDepartmentIdAndRoleTitleIgnoreCase(department.getId(), dto.getRoleTitle().trim())) {
            throw new IllegalArgumentException("A role with this title already exists in the selected department.");
        }

        AppDepartmentRole role = AppDepartmentRole.builder()
            .department(department)
            .roleTitle(dto.getRoleTitle().trim())
            .roleType(dto.getRoleType())
            .description(dto.getDescription())
            .active(dto.isActive())
            .build();

        return toDto(departmentRoleRepository.save(role));
    }

    @Transactional
    public DepartmentRoleResponseDto updateDepartmentRole(Long id, DepartmentRoleRequestDto dto) {
        AppDepartmentRole role = departmentRoleRepository.findWithHierarchyById(id)
            .orElseThrow(() -> new EntityNotFoundException("Department role not found with id: " + id));

        AppDepartment department = departmentRepository.findWithEnterpriseById(dto.getDepartmentId())
            .orElseThrow(() -> new EntityNotFoundException("Department not found with id: " + dto.getDepartmentId()));

        role.setDepartment(department);
        role.setRoleTitle(dto.getRoleTitle().trim());
        role.setRoleType(dto.getRoleType());
        role.setDescription(dto.getDescription());
        role.setActive(dto.isActive());

        return toDto(departmentRoleRepository.save(role));
    }

    @Transactional
    public void deleteDepartmentRole(Long id) {
        AppDepartmentRole role = departmentRoleRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Department role not found with id: " + id));
        departmentRoleRepository.delete(role);
    }

    private DepartmentRoleResponseDto toDto(AppDepartmentRole r) {
        return DepartmentRoleResponseDto.builder()
            .id(r.getId())
            .enterpriseId(r.getDepartment().getEnterprise().getId())
            .enterpriseName(r.getDepartment().getEnterprise().getName())
            .departmentId(r.getDepartment().getId())
            .departmentName(r.getDepartment().getName())
            .roleTitle(r.getRoleTitle())
            .roleType(r.getRoleType())
            .description(r.getDescription())
            .active(r.isActive())
            .createdAt(r.getCreatedAt())
            .build();
    }
}
