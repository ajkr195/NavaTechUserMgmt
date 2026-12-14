package com.navatech.workflow.repository;

import com.navatech.workflow.entity.AppDepartmentRole;
import com.navatech.workflow.enums.AppDepartmentRoleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AppDepartmentRoleRepository extends JpaRepository<AppDepartmentRole, Long> {

    boolean existsByDepartmentIdAndRoleTitleIgnoreCase(Long departmentId, String roleTitle);

    @EntityGraph(attributePaths = {"department", "department.enterprise"})
    Optional<AppDepartmentRole> findWithHierarchyById(Long id);

    @EntityGraph(attributePaths = {"department", "department.enterprise"})
    @Query("""
        SELECT r FROM AppDepartmentRole r
        WHERE (:enterpriseId IS NULL OR r.department.enterprise.id = :enterpriseId)
          AND (:departmentId IS NULL OR r.department.id = :departmentId)
          AND (:roleType IS NULL OR r.roleType = :roleType)
          AND (:search IS NULL OR :search = ''
               OR LOWER(r.roleTitle) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(r.department.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(r.department.enterprise.name) LIKE LOWER(CONCAT('%', :search, '%')))
    """)
    Page<AppDepartmentRole> searchDepartmentRoles(
        @Param("enterpriseId") Long enterpriseId,
        @Param("departmentId") Long departmentId,
        @Param("roleType") AppDepartmentRoleType roleType,
        @Param("search") String search,
        Pageable pageable
    );

    List<AppDepartmentRole> findAllByDepartmentIdAndActiveTrueOrderByRoleTitleAsc(Long departmentId);

    @EntityGraph(attributePaths = {"department"})
    List<AppDepartmentRole> findAllByDepartmentIdInAndActiveTrueOrderByDepartmentNameAscRoleTitleAsc(List<Long> departmentIds);
}
