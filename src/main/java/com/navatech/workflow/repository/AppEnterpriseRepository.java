package com.navatech.workflow.repository;

import com.navatech.workflow.entity.AppEnterprise;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AppEnterpriseRepository extends JpaRepository<AppEnterprise, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByCodeIgnoreCase(String code);

    @Query("""
        SELECT e FROM AppEnterprise e
        WHERE (:search IS NULL OR :search = ''
               OR LOWER(e.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(e.code) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(e.region) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:active IS NULL OR e.active = :active)
    """)
    Page<AppEnterprise> searchEnterprises(
        @Param("search") String search,
        @Param("active") Boolean active,
        Pageable pageable
    );

    List<AppEnterprise> findAllByActiveTrueOrderByNameAsc();
}
