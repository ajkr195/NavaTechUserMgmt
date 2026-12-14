package com.navatech.workflow.repository;

import com.navatech.workflow.entity.AppUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    boolean existsByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = {"roles"})
    Optional<AppUser> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = {"enterprise", "roles", "departments", "departmentRoles", "departmentRoles.department"})
    Optional<AppUser> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"enterprise", "roles", "departments", "departmentRoles", "departmentRoles.department"})
    @Query("""
        SELECT DISTINCT u FROM AppUser u
        WHERE (:enterpriseId IS NULL OR u.enterprise.id = :enterpriseId)
          AND (:enabled IS NULL OR u.enabled = :enabled)
          AND (:search IS NULL OR :search = ''
               OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))
    """)
    Page<AppUser> searchUsers(
        @Param("enterpriseId") Long enterpriseId,
        @Param("enabled") Boolean enabled,
        @Param("search") String search,
        Pageable pageable
    );
}
