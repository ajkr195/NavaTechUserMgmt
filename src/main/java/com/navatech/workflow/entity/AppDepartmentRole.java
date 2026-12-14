package com.navatech.workflow.entity;

import com.navatech.workflow.enums.AppDepartmentRoleType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
    name = "app_department_roles",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_dept_role_title", columnNames = {"department_id", "role_title"})
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AppDepartmentRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = "role_title", nullable = false, length = 120)
    private String roleTitle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private AppDepartmentRoleType roleType;

    @Column(length = 300)
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private AppDepartment department;

    @ManyToMany(mappedBy = "departmentRoles", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<AppUser> users = new HashSet<>();

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
