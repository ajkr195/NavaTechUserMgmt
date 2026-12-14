package com.navatech.workflow.controller.api;

import com.navatech.workflow.dto.LookupOptionDto;
import com.navatech.workflow.service.AppDepartmentRoleService;
import com.navatech.workflow.service.AppDepartmentService;
import com.navatech.workflow.service.AppEnterpriseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/lookups")
@RequiredArgsConstructor
public class AdminLookupRestController {

    private final AppEnterpriseService enterpriseService;
    private final AppDepartmentService departmentService;
    private final AppDepartmentRoleService departmentRoleService;

    @GetMapping("/enterprises")
    public List<LookupOptionDto> getEnterprises() {
        return enterpriseService.getEnterpriseLookups();
    }

    @GetMapping("/enterprises/{enterpriseId}/departments")
    public List<LookupOptionDto> getDepartmentsByEnterprise(@PathVariable Long enterpriseId) {
        return departmentService.getDepartmentsByEnterprise(enterpriseId);
    }

    @GetMapping("/department-roles")
    public List<LookupOptionDto> getRolesByDepartments(@RequestParam(name = "departmentIds", required = false) List<Long> departmentIds) {
        return departmentRoleService.getRolesByDepartmentIds(departmentIds);
    }
}
