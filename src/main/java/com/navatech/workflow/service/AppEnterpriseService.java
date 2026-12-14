package com.navatech.workflow.service;

import com.navatech.workflow.dto.EnterpriseRequestDto;
import com.navatech.workflow.dto.EnterpriseResponseDto;
import com.navatech.workflow.dto.LookupOptionDto;
import com.navatech.workflow.entity.AppEnterprise;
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
public class AppEnterpriseService {

    private final AppEnterpriseRepository enterpriseRepository;

    @Transactional(readOnly = true)
    public PagedModel<EnterpriseResponseDto> getEnterprises(String search, Boolean active, Pageable pageable) {
        Page<EnterpriseResponseDto> page = enterpriseRepository
            .searchEnterprises(search, active, pageable)
            .map(this::toDto);
        return new PagedModel<>(page);
    }

    @Transactional(readOnly = true)
    public EnterpriseResponseDto getEnterpriseById(Long id) {
        AppEnterprise enterprise = enterpriseRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Enterprise not found with id: " + id));
        return toDto(enterprise);
    }

    @Transactional(readOnly = true)
    public List<LookupOptionDto> getEnterpriseLookups() {
        return enterpriseRepository.findAllByActiveTrueOrderByNameAsc().stream()
            .map(e -> LookupOptionDto.builder()
                .id(e.getId())
                .label(e.getName())
                .code(e.getCode())
                .build())
            .toList();
    }

    @Transactional
    public EnterpriseResponseDto createEnterprise(EnterpriseRequestDto dto) {
        if (enterpriseRepository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new IllegalArgumentException("An enterprise with this name already exists.");
        }
        if (enterpriseRepository.existsByCodeIgnoreCase(dto.getCode().trim())) {
            throw new IllegalArgumentException("An enterprise with this code already exists.");
        }

        AppEnterprise enterprise = AppEnterprise.builder()
            .name(dto.getName().trim())
            .code(dto.getCode().trim().toUpperCase())
            .region(dto.getRegion())
            .contactEmail(dto.getContactEmail())
            .active(dto.isActive())
            .build();

        return toDto(enterpriseRepository.save(enterprise));
    }

    @Transactional
    public EnterpriseResponseDto updateEnterprise(Long id, EnterpriseRequestDto dto) {
        AppEnterprise enterprise = enterpriseRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Enterprise not found with id: " + id));

        enterprise.setName(dto.getName().trim());
        enterprise.setCode(dto.getCode().trim().toUpperCase());
        enterprise.setRegion(dto.getRegion());
        enterprise.setContactEmail(dto.getContactEmail());
        enterprise.setActive(dto.isActive());

        return toDto(enterpriseRepository.save(enterprise));
    }

    @Transactional
    public void deleteEnterprise(Long id) {
        AppEnterprise enterprise = enterpriseRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Enterprise not found with id: " + id));
        enterpriseRepository.delete(enterprise);
    }

    private EnterpriseResponseDto toDto(AppEnterprise e) {
        return EnterpriseResponseDto.builder()
            .id(e.getId())
            .name(e.getName())
            .code(e.getCode())
            .region(e.getRegion())
            .contactEmail(e.getContactEmail())
            .active(e.isActive())
            .departmentCount(e.getDepartments() != null ? e.getDepartments().size() : 0)
            .userCount(e.getUsers() != null ? e.getUsers().size() : 0)
            .createdAt(e.getCreatedAt())
            .build();
    }
}
