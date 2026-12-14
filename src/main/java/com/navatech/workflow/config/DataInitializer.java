package com.navatech.workflow.config;

import com.navatech.workflow.entity.*;
import com.navatech.workflow.enums.AppDepartmentRoleType;
import com.navatech.workflow.enums.AppRoleType;
import com.navatech.workflow.enums.NotificationStatus;
import com.navatech.workflow.enums.NotificationType;
import com.navatech.workflow.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final AppEnterpriseRepository enterpriseRepository;
    private final AppDepartmentRepository departmentRepository;
    private final AppDepartmentRoleRepository departmentRoleRepository;
    private final AppUserRepository userRepository;
    private final AppNotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (enterpriseRepository.count() > 0 || userRepository.count() > 0) {
            return;
        }

        log.info("Initializing 01 AppAdmin, 10 Enterprises, 100 Departments/Enterprise (100), and 10 Roles/Department (1,000)...");

        String[] regions = {"North America", "EMEA Hub", "APAC Operations", "Latin America"};
        AppDepartmentRoleType[] roleTypes = AppDepartmentRoleType.values();

        List<AppEnterprise> enterprises = new ArrayList<>(5);
        for (int e = 1; e <= 10; e++) {
            String code = String.format("ENT-%03d", e);
            AppEnterprise enterprise = AppEnterprise.builder()
                .name(e == 1 ? "NavaTech Global HQ" : String.format("Enterprise Organization %03d", e))
                .code(code)
                .region(regions[(e - 1) % regions.length])
                .contactEmail(String.format("ops@ent%03d.navatech.io", e))
                .active(true)
                .build();
            enterprises.add(enterprise);
        }
        enterprises = enterpriseRepository.saveAll(enterprises);

        List<AppDepartment> allDepartments = new ArrayList<>(10);
        for (AppEnterprise enterprise : enterprises) {
            for (int d = 1; d <= 10; d++) {
                AppDepartment dept = AppDepartment.builder()
                    .enterprise(enterprise)
                    .name(String.format("Department %03d (%s)", d, enterprise.getCode()))
                    .code(String.format("DEPT-%03d", d))
                    .description("Operational division " + d + " under " + enterprise.getName())
                    .active(true)
                    .build();
                allDepartments.add(dept);
            }
        }
        allDepartments = departmentRepository.saveAll(allDepartments);

        List<AppDepartmentRole> roleBatch = new ArrayList<>(5);
        for (AppDepartment dept : allDepartments) {
            for (int r = 1; r <= 10; r++) {
                AppDepartmentRoleType type = roleTypes[(r - 1) % roleTypes.length];
                AppDepartmentRole role = AppDepartmentRole.builder()
                    .department(dept)
                    .roleTitle(String.format("%s - Tier %02d", type.name(), r))
                    .roleType(type)
                    .description(type.name() + " responsibility track " + r)
                    .active(true)
                    .build();
                roleBatch.add(role);

                if (roleBatch.size() >= 5) {
                    departmentRoleRepository.saveAll(roleBatch);
                    roleBatch.clear();
                }
            }
        }
        if (!roleBatch.isEmpty()) {
            departmentRoleRepository.saveAll(roleBatch);
            roleBatch.clear();
        }

        AppEnterprise primaryEnterprise = enterprises.get(0);
        AppDepartment primaryDept = allDepartments.get(0);
        List<AppDepartmentRole> primaryRoles = departmentRoleRepository
            .findAllByDepartmentIdAndActiveTrueOrderByRoleTitleAsc(primaryDept.getId());

        AppUser adminUser = AppUser.builder()
            .firstName("Nava")
            .lastName("Admin")
            .email("admin@navatech.io")
            .password(passwordEncoder.encode("Admin@123"))
            .enabled(true)
            .enterprise(primaryEnterprise)
            .roles(Set.of(AppRoleType.AppAdmin))
            .departments(Set.of(primaryDept))
            .departmentRoles(primaryRoles.isEmpty() ? Set.of() : Set.of(primaryRoles.get(0)))
            .build();
        userRepository.save(adminUser);

        AppUser samplePendingUser = AppUser.builder()
            .firstName("Elena")
            .lastName("Vance")
            .email("elena.vance@ent001.navatech.io")
            .password(passwordEncoder.encode("User@123"))
            .enabled(false)
            .enterprise(primaryEnterprise)
            .roles(Set.of(AppRoleType.Viewer))
            .departments(Set.of(primaryDept))
            .build();
        samplePendingUser = userRepository.save(samplePendingUser);

        AppNotification initialNotif = AppNotification.builder()
            .user(samplePendingUser)
            .title("New User Registration Pending Approval")
            .message("Elena Vance (elena.vance@ent001.navatech.io) registered for NavaTech Global HQ and awaits account activation & role assignment.")
            .type(NotificationType.USER_REGISTERED)
            .status(NotificationStatus.ACTION_REQUIRED)
            .build();
        notificationRepository.save(initialNotif);

        log.info("Initialization complete: Login with admin@navatech.io / Admin@123");
    }
}
