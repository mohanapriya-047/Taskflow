package com.taskflow.controller;

import com.taskflow.dto.ApiResponse;
import com.taskflow.dto.EmployeeProgressDto;
import com.taskflow.dto.UserDto;
import com.taskflow.security.AppUserPrincipal;
import com.taskflow.service.DashboardService;
import com.taskflow.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/manager")
public class ManagerController {
    private final UserService userService;
    private final DashboardService dashboardService;

    public ManagerController(UserService userService, DashboardService dashboardService) {
        this.userService = userService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/employees")
    public ApiResponse<List<UserDto>> employees() {
        return ApiResponse.ok("OK", userService.employees());
    }

    @GetMapping("/progress")
    public ApiResponse<List<EmployeeProgressDto>> progress(@AuthenticationPrincipal AppUserPrincipal user) {
        return ApiResponse.ok("OK", dashboardService.progress(user.id()));
    }
}
