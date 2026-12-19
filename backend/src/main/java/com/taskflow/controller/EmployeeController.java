package com.taskflow.controller;

import com.taskflow.dto.ApiResponse;
import com.taskflow.dto.ProjectDto;
import com.taskflow.dto.StatusUpdateRequest;
import com.taskflow.security.AppUserPrincipal;
import com.taskflow.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employee/projects")
public class EmployeeController {
    private final ProjectService projectService;

    public EmployeeController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ApiResponse<List<ProjectDto>> list(@AuthenticationPrincipal AppUserPrincipal user) {
        return ApiResponse.ok("OK", projectService.listForEmployee(user.id()));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProjectDto> get(@AuthenticationPrincipal AppUserPrincipal user, @PathVariable("id") Long id) {
        return ApiResponse.ok("OK", projectService.getForEmployee(user.id(), id));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<ProjectDto> updateStatus(@AuthenticationPrincipal AppUserPrincipal user,
                                                @PathVariable("id") Long id,
                                                @Valid @RequestBody StatusUpdateRequest request) {
        return ApiResponse.ok("Status updated", projectService.updateStatus(user.id(), id, request.status()));
    }
}
