package com.taskflow.service;

import com.taskflow.dto.DashboardDto;
import com.taskflow.dto.EmployeeProgressDto;
import com.taskflow.dto.ProjectDto;
import com.taskflow.entity.ProjectStatus;
import com.taskflow.entity.Role;
import com.taskflow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final ProjectService projectService;
    private final UserRepository users;

    public DashboardService(ProjectService projectService, UserRepository users) {
        this.projectService = projectService;
        this.users = users;
    }

    public DashboardDto manager(Long managerId) {
        return summarise(projectService.listForManager(managerId, null, null, null, null, false),
                users.countByRoleAndApprovedTrue(Role.EMPLOYEE));
    }

    public DashboardDto employee(Long employeeId) {
        return summarise(projectService.listForEmployee(employeeId), null);
    }

    /** One row per employee, counting only this manager's projects. */
    public List<EmployeeProgressDto> progress(Long managerId) {
        Map<Long, List<ProjectDto>> byEmployee =
                projectService.listForManager(managerId, null, null, null, null, false).stream()
                        .collect(Collectors.groupingBy(ProjectDto::assignedEmployeeId));
        return users.findByRoleAndApprovedTrueOrderByUsernameAsc(Role.EMPLOYEE).stream()
                .map(employee -> {
                    List<ProjectDto> list = byEmployee.getOrDefault(employee.getId(), List.of());
                    int completed = (int) count(list, ProjectStatus.COMPLETED);
                    int overdue = (int) list.stream().filter(ProjectDto::overdue).count();
                    int percent = list.isEmpty() ? 0 : Math.round(completed * 100f / list.size());
                    Instant lastUpdated = list.stream().map(ProjectDto::updatedAt)
                            .max(Comparator.naturalOrder()).orElse(null);
                    return new EmployeeProgressDto(employee.getId(), employee.getUsername(), list.size(),
                            completed, list.size() - completed, overdue, percent, lastUpdated, list);
                })
                .toList();
    }

    private DashboardDto summarise(List<ProjectDto> list, Long totalEmployees) {
        return new DashboardDto(list.size(),
                count(list, ProjectStatus.COMPLETED),
                count(list, ProjectStatus.IN_PROGRESS),
                count(list, ProjectStatus.NOT_STARTED),
                list.stream().filter(ProjectDto::overdue).count(),
                totalEmployees);
    }

    private long count(List<ProjectDto> list, ProjectStatus status) {
        return list.stream().filter(p -> p.status() == status).count();
    }
}
