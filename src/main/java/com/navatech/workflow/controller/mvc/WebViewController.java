package com.navatech.workflow.controller.mvc;

import com.navatech.workflow.enums.AppDepartmentRoleType;
import com.navatech.workflow.enums.AppRoleType;
import com.navatech.workflow.repository.AppDepartmentRepository;
import com.navatech.workflow.repository.AppDepartmentRoleRepository;
import com.navatech.workflow.repository.AppEnterpriseRepository;
import com.navatech.workflow.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class WebViewController {

    private final AppEnterpriseRepository enterpriseRepository;
    private final AppDepartmentRepository departmentRepository;
    private final AppDepartmentRoleRepository departmentRoleRepository;
    private final AppUserRepository userRepository;

    @GetMapping("/")
    public String root(Authentication auth) {
        if (auth != null && auth.isAuthenticated()) {
            boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_AppAdmin"));
            return isAdmin ? "redirect:/admin/dashboard" : "redirect:/workspace";
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model, Authentication auth) {
        model.addAttribute("currentUserEmail", auth.getName());
        model.addAttribute("enterpriseCount", enterpriseRepository.count());
        model.addAttribute("departmentCount", departmentRepository.count());
        model.addAttribute("departmentRoleCount", departmentRoleRepository.count());
        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("appRoles", AppRoleType.values());
        model.addAttribute("deptRoleTypes", AppDepartmentRoleType.values());
        return "admin/dashboard";
    }

    @GetMapping("/workspace")
    public String userWorkspace(Model model, Authentication auth) {
        model.addAttribute("currentUserEmail", auth.getName());
        return "workspace";
    }
}
