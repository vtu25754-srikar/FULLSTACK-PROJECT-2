package com.jobportal.controller;

import com.jobportal.dto.DashboardDtos.AdminDashboard;
import com.jobportal.dto.JobDtos.JobResponse;
import com.jobportal.dto.UserResponse;
import com.jobportal.service.AdminService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public AdminDashboard dashboard() {
        return adminService.dashboard();
    }

    @GetMapping("/users")
    public List<UserResponse> users() {
        return adminService.users();
    }

    @GetMapping("/jobs")
    public List<JobResponse> jobs() {
        return adminService.jobs();
    }
}
