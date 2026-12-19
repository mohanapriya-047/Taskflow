package com.taskflow.controller;

import com.taskflow.dto.ApiResponse;
import com.taskflow.dto.ProjectDto;
import com.taskflow.dto.ProjectRequest;
import com.taskflow.entity.Priority;
import com.taskflow.entity.ProjectStatus;
import com.taskflow.security.AppUserPrincipal;
import com.taskflow.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/manager/projects")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ApiResponse<List<ProjectDto>> list(
            @AuthenticationPrincipal AppUserPrincipal user,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "status", required = false) ProjectStatus status,
            @RequestParam(name = "priority", required = false) Priority priority,
            @RequestParam(name = "employeeId", required = false) Long employeeId,
            @RequestParam(name = "overdue", defaultValue = "false") boolean overdue) {
        return ApiResponse.ok("OK",
                projectService.listForManager(user.id(), search, status, priority, employeeId, overdue));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProjectDto> get(@AuthenticationPrincipal AppUserPrincipal user, @PathVariable("id") Long id) {
        return ApiResponse.ok("OK", projectService.getForManager(user.id(), id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProjectDto> create(@AuthenticationPrincipal AppUserPrincipal user,
                                          @Valid @RequestBody ProjectRequest request) {
        return ApiResponse.ok("Project created", projectService.create(user.id(), request));
    }

    @PutMapping("/{id}")
    public ApiResponse<ProjectDto> update(@AuthenticationPrincipal AppUserPrincipal user,
                                          @PathVariable("id") Long id,
                                          @Valid @RequestBody ProjectRequest request) {
        return ApiResponse.ok("Project updated", projectService.update(user.id(), id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@AuthenticationPrincipal AppUserPrincipal user, @PathVariable("id") Long id) {
        projectService.delete(user.id(), id);
        return ApiResponse.ok("Project deleted", null);
    }
}
