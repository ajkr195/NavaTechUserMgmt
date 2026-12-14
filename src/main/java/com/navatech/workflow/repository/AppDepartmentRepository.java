package com.navatech.workflow.repository;

import com.navatech.workflow.entity.AppDepartment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AppDepartmentRepository extends JpaRepository<AppDepartment, Long> {

    boolean existsByEnterpriseIdAndCodeIgnoreCase(Long enterpriseId, String code);

    @EntityGraph(attributePaths = {"enterprise"})
    Optional<AppDepartment> findWithEnterpriseById(Long id);

    @EntityGraph(attributePaths = {"enterprise"})
    @Query("""
        SELECT d FROM AppDepartment d
        WHERE (:enterpriseId IS NULL OR d.enterprise.id = :enterpriseId)
          AND (:search IS NULL OR :search = ''
               OR LOWER(d.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(d.code) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(d.enterprise.name) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:active IS NULL OR d.active = :active)
    """)
    Page<AppDepartment> searchDepartments(
        @Param("enterpriseId") Long enterpriseId,
        @Param("search") String search,
        @Param("active") Boolean active,
        Pageable pageable
    );

    List<AppDepartment> findAllByEnterpriseIdAndActiveTrueOrderByNameAsc(Long enterpriseId);
}
