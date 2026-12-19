package com.taskflow.service;

import com.taskflow.dto.ProjectDto;
import com.taskflow.dto.ProjectRequest;
import com.taskflow.entity.*;
import com.taskflow.exception.ApiException;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Every lookup includes the signed-in user's id, so someone else's project is simply "not found".
 */
@Service
@Transactional
public class ProjectService {
    private final ProjectRepository projects;
    private final UserRepository users;
    private final Clock clock;

    public ProjectService(ProjectRepository projects, UserRepository users, Clock clock) {
        this.projects = projects;
        this.users = users;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<ProjectDto> listForManager(Long managerId, String search, ProjectStatus status,
                                           Priority priority, Long employeeId, boolean overdueOnly) {
        String term = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return projects.findAllForManager(managerId).stream()
                .map(this::toDto)
                .filter(p -> term.isEmpty()
                        || p.projectName().toLowerCase(Locale.ROOT).contains(term)
                        || p.description().toLowerCase(Locale.ROOT).contains(term)
                        || p.assignedEmployeeName().toLowerCase(Locale.ROOT).contains(term))
                .filter(p -> status == null || p.status() == status)
                .filter(p -> priority == null || p.priority() == priority)
                .filter(p -> employeeId == null || p.assignedEmployeeId().equals(employeeId))
                .filter(p -> !overdueOnly || p.overdue())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectDto> listForEmployee(Long employeeId) {
        return projects.findAllForEmployee(employeeId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ProjectDto getForManager(Long managerId, Long projectId) {
        return toDto(ownedByManager(managerId, projectId));
    }

    @Transactional(readOnly = true)
    public ProjectDto getForEmployee(Long employeeId, Long projectId) {
        return toDto(assignedToEmployee(employeeId, projectId));
    }

    public ProjectDto create(Long managerId, ProjectRequest request) {
        Project project = new Project();
        project.setManager(users.getReferenceById(managerId));
        project.setStatus(ProjectStatus.NOT_STARTED);
        project.setCreatedAt(clock.instant());
        apply(project, request);
        return toDto(projects.save(project));
    }

    /** Status is deliberately left alone: only the assigned employee changes it. */
    public ProjectDto update(Long managerId, Long projectId, ProjectRequest request) {
        Project project = ownedByManager(managerId, projectId);
        apply(project, request);
        return toDto(project);
    }

    public void delete(Long managerId, Long projectId) {
        projects.delete(ownedByManager(managerId, projectId));
    }

    public ProjectDto updateStatus(Long employeeId, Long projectId, ProjectStatus status) {
        Project project = assignedToEmployee(employeeId, projectId);
        if (project.getStatus() != status) {
            project.setStatus(status);
            project.setUpdatedAt(clock.instant());
        }
        return toDto(project);
    }

    private void apply(Project project, ProjectRequest request) {
        if (request.deadline().isBefore(request.startDate())) {
            throw ApiException.field(HttpStatus.BAD_REQUEST, "deadline", "Deadline cannot be before the start date");
        }
        User employee = users.findById(request.assignedEmployeeId())
                .filter(u -> u.getRole() == Role.EMPLOYEE && u.isApproved())
                .orElseThrow(() -> ApiException.field(HttpStatus.BAD_REQUEST, "assignedEmployeeId",
                        "Choose a valid employee"));
        project.setProjectName(request.projectName().trim());
        project.setDescription(request.description().trim());
        project.setAssignedEmployee(employee);
        project.setStartDate(request.startDate());
        project.setDeadline(request.deadline());
        project.setPriority(request.priority());
        project.setUpdatedAt(clock.instant());
    }

    private Project ownedByManager(Long managerId, Long projectId) {
        return projects.findByIdAndManagerId(projectId, managerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private Project assignedToEmployee(Long employeeId, Long projectId) {
        return projects.findByIdAndAssignedEmployeeId(projectId, employeeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private ProjectDto toDto(Project project) {
        return ProjectDto.from(project, LocalDate.now(clock));
    }
}
