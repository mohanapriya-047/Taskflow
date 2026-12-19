package com.taskflow.controller;

import com.taskflow.dto.ApiResponse;
import com.taskflow.dto.DashboardDto;
import com.taskflow.security.AppUserPrincipal;
import com.taskflow.service.DashboardService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/api/employee/dashboard")
    public ApiResponse<DashboardDto> employee(@AuthenticationPrincipal AppUserPrincipal user) {
        return ApiResponse.ok("OK", dashboardService.employee(user.id()));
    }

    @GetMapping("/api/manager/dashboard")
    public ApiResponse<DashboardDto> manager(@AuthenticationPrincipal AppUserPrincipal user) {
        return ApiResponse.ok("OK", dashboardService.manager(user.id()));
    }
}
