package com.navatech.workflow.service;

import com.navatech.workflow.dto.LookupOptionDto;
import com.navatech.workflow.dto.UserRegistrationRequestDto;
import com.navatech.workflow.dto.UserRequestDto;
import com.navatech.workflow.dto.UserResponseDto;
import com.navatech.workflow.entity.AppDepartment;
import com.navatech.workflow.entity.AppDepartmentRole;
import com.navatech.workflow.entity.AppEnterprise;
import com.navatech.workflow.entity.AppUser;
import com.navatech.workflow.enums.AppRoleType;
import com.navatech.workflow.enums.NotificationStatus;
import com.navatech.workflow.enums.NotificationType;
import com.navatech.workflow.repository.AppDepartmentRepository;
import com.navatech.workflow.repository.AppDepartmentRoleRepository;
import com.navatech.workflow.repository.AppEnterpriseRepository;
import com.navatech.workflow.repository.AppUserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppUserService {

    private final AppUserRepository userRepository;
    private final AppEnterpriseRepository enterpriseRepository;
    private final AppDepartmentRepository departmentRepository;
    private final AppDepartmentRoleRepository departmentRoleRepository;
    private final AppNotificationService notificationService;
    private final EmailNotificationService emailNotificationService;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public PagedModel<UserResponseDto> getUsers(Long enterpriseId, Boolean enabled, String search, Pageable pageable) {
        Page<UserResponseDto> page = userRepository
            .searchUsers(enterpriseId, enabled, search, pageable)
            .map(this::toDto);
        return new PagedModel<>(page);
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserById(Long id) {
        AppUser user = userRepository.findDetailedById(id)
            .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
        return toDto(user);
    }

    @Transactional
    public UserResponseDto registerPublicUser(UserRegistrationRequestDto dto) {
        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        AppEnterprise enterprise = enterpriseRepository.findById(dto.getEnterpriseId())
            .orElseThrow(() -> new EntityNotFoundException("Selected enterprise does not exist."));

        Set<AppDepartment> departments = new HashSet<>();
        if (dto.getRequestedDepartmentId() != null) {
            AppDepartment dept = departmentRepository.findWithEnterpriseById(dto.getRequestedDepartmentId())
                .orElseThrow(() -> new EntityNotFoundException("Selected department does not exist."));
            if (!dept.getEnterprise().getId().equals(enterprise.getId())) {
                throw new IllegalArgumentException("Selected department does not belong to the chosen enterprise.");
            }
            departments.add(dept);
        }

        AppUser user = AppUser.builder()
            .firstName(dto.getFirstName().trim())
            .lastName(dto.getLastName().trim())
            .email(normalizedEmail)
            .password(passwordEncoder.encode(dto.getPassword()))
            .enabled(false)
            .enterprise(enterprise)
            .roles(Set.of(AppRoleType.Viewer))
            .departments(departments)
            .build();

        AppUser saved = userRepository.save(user);

        notificationService.logUserActivity(
            saved,
            "New User Registration: " + saved.getFirstName() + " " + saved.getLastName(),
            saved.getFirstName() + " " + saved.getLastName() + " (" + saved.getEmail() + ") registered under "
                + enterprise.getName() + " and requires AppAdmin activation & role assignment.",
            NotificationType.USER_REGISTERED,
            NotificationStatus.ACTION_REQUIRED
        );

        emailNotificationService.sendWorkflowEmail(
            saved.getEmail(),
            "Registration Received - NavaTech Workflow",
            "Hello " + saved.getFirstName() + ", your registration has been submitted and is awaiting administrator approval."
        );

        return toDto(saved);
    }

    @Transactional
    public UserResponseDto createUserByAdmin(UserRequestDto dto, String adminEmail) {
        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Email address is already registered.");
        }
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new IllegalArgumentException("Initial password is required when creating a user.");
        }

        AppUser user = new AppUser();
        user.setFirstName(dto.getFirstName().trim());
        user.setLastName(dto.getLastName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEnabled(dto.isEnabled());

        applyHierarchyAndRoles(user, dto);
        AppUser saved = userRepository.save(user);

        notificationService.logUserActivity(
            saved,
            "User Provisioned by Admin",
            "AppAdmin (" + adminEmail + ") created user " + saved.getEmail() + ".",
            NotificationType.USER_UPDATED,
            NotificationStatus.RESOLVED
        );

        return toDto(saved);
    }

    @Transactional
    public UserResponseDto updateUserByAdmin(Long id, UserRequestDto dto, String adminEmail) {
        AppUser user = userRepository.findDetailedById(id)
            .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));

        boolean wasDisabled = !user.isEnabled();
        user.setFirstName(dto.getFirstName().trim());
        user.setLastName(dto.getLastName().trim());
        user.setEmail(dto.getEmail().trim().toLowerCase());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        user.setEnabled(dto.isEnabled());

        applyHierarchyAndRoles(user, dto);
        AppUser saved = userRepository.save(user);

        if (wasDisabled && saved.isEnabled()) {
            notificationService.logUserActivity(
                saved,
                "User Account Enabled",
                "AppAdmin (" + adminEmail + ") enabled " + saved.getEmail() + ".",
                NotificationType.ACCOUNT_ENABLED,
                NotificationStatus.RESOLVED
            );
            emailNotificationService.sendWorkflowEmail(
                saved.getEmail(),
                "Your NavaTech Account is Active",
                "Hello " + saved.getFirstName() + ", your account has been activated by an administrator."
            );
        }

        return toDto(saved);
    }

    @Transactional
    public UserResponseDto toggleUserStatus(Long id, boolean enabled, String adminEmail) {
        AppUser user = userRepository.findDetailedById(id)
            .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));

        user.setEnabled(enabled);
        AppUser saved = userRepository.save(user);

        notificationService.logUserActivity(
            saved,
            enabled ? "User Account Enabled" : "User Account Disabled",
            "AppAdmin (" + adminEmail + ") set enabled=" + enabled + " for " + saved.getEmail() + ".",
            enabled ? NotificationType.ACCOUNT_ENABLED : NotificationType.ACCOUNT_DISABLED,
            NotificationStatus.RESOLVED
        );

        if (enabled) {
            emailNotificationService.sendWorkflowEmail(
                saved.getEmail(),
                "Your NavaTech Account is Active",
                "Hello " + saved.getFirstName() + ", your account has been enabled. You may now sign in."
            );
        }

        return toDto(saved);
    }

    @Transactional
    public void deleteUser(Long id) {
        AppUser user = userRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
        userRepository.delete(user);
    }

    private void applyHierarchyAndRoles(AppUser user, UserRequestDto dto) {
        AppEnterprise enterprise = null;
        if (dto.getEnterpriseId() != null) {
            enterprise = enterpriseRepository.findById(dto.getEnterpriseId())
                .orElseThrow(() -> new EntityNotFoundException("Enterprise not found with id: " + dto.getEnterpriseId()));
        }
        user.setEnterprise(enterprise);
        user.setRoles(new HashSet<>(dto.getRoles()));

        Set<AppDepartment> departments = new HashSet<>();
        if (dto.getDepartmentIds() != null && !dto.getDepartmentIds().isEmpty()) {
            if (enterprise == null) {
                throw new IllegalArgumentException("An enterprise must be selected before assigning departments.");
            }
            departments.addAll(departmentRepository.findAllById(dto.getDepartmentIds()));
            Long entId = enterprise.getId();
            boolean hasForeignDept = departments.stream().anyMatch(d -> !d.getEnterprise().getId().equals(entId));
            if (hasForeignDept) {
                throw new IllegalArgumentException("All assigned departments must belong to the selected enterprise.");
            }
        }
        user.setDepartments(departments);

        Set<AppDepartmentRole> departmentRoles = new HashSet<>();
        if (dto.getDepartmentRoleIds() != null && !dto.getDepartmentRoleIds().isEmpty()) {
            if (departments.isEmpty()) {
                throw new IllegalArgumentException("At least one department must be assigned before assigning department roles.");
            }
            Set<Long> validDeptIds = departments.stream().map(AppDepartment::getId).collect(Collectors.toSet());
            departmentRoles.addAll(departmentRoleRepository.findAllById(dto.getDepartmentRoleIds()));
            boolean hasForeignRole = departmentRoles.stream().anyMatch(r -> !validDeptIds.contains(r.getDepartment().getId()));
            if (hasForeignRole) {
                throw new IllegalArgumentException("All assigned department roles must belong to the user's assigned departments.");
            }
        }
        user.setDepartmentRoles(departmentRoles);
    }

    public UserResponseDto toDto(AppUser u) {
        List<LookupOptionDto> deptDtos = u.getDepartments().stream()
            .sorted(Comparator.comparing(AppDepartment::getName))
            .map(d -> LookupOptionDto.builder()
                .id(d.getId())
                .label(d.getName())
                .code(d.getCode())
                .build())
            .toList();

        List<LookupOptionDto> deptRoleDtos = u.getDepartmentRoles().stream()
            .sorted(Comparator.comparing(AppDepartmentRole::getRoleTitle))
            .map(r -> LookupOptionDto.builder()
                .id(r.getId())
                .label(r.getRoleTitle() + " (" + r.getRoleType().name() + ")")
                .code(r.getRoleType().name())
                .parentName(r.getDepartment() != null ? r.getDepartment().getName() : "")
                .build())
            .toList();

        return UserResponseDto.builder()
            .id(u.getId())
            .firstName(u.getFirstName())
            .lastName(u.getLastName())
            .fullName(u.getFirstName() + " " + u.getLastName())
            .email(u.getEmail())
            .enabled(u.isEnabled())
            .enterpriseId(u.getEnterprise() != null ? u.getEnterprise().getId() : null)
            .enterpriseName(u.getEnterprise() != null ? u.getEnterprise().getName() : "Unassigned")
            .roles(new HashSet<>(u.getRoles()))
            .departments(deptDtos)
            .departmentRoles(deptRoleDtos)
            .createdAt(u.getCreatedAt())
            .build();
    }
}
