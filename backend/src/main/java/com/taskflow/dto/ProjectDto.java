package com.taskflow.dto;

import com.taskflow.entity.Priority;
import com.taskflow.entity.Project;
import com.taskflow.entity.ProjectStatus;

import java.time.Instant;
import java.time.LocalDate;

public record ProjectDto(Long id, String projectName, String description,
                         Long assignedEmployeeId, String assignedEmployeeName,
                         Long managerId, String managerName,
                         LocalDate startDate, LocalDate deadline,
                         Priority priority, ProjectStatus status, boolean overdue,
                         Instant createdAt, Instant updatedAt) {
    public static ProjectDto from(Project p, LocalDate today) {
        boolean overdue = p.getStatus() != ProjectStatus.COMPLETED && p.getDeadline().isBefore(today);
        return new ProjectDto(p.getId(), p.getProjectName(), p.getDescription(),
                p.getAssignedEmployee().getId(), p.getAssignedEmployee().getUsername(),
                p.getManager().getId(), p.getManager().getUsername(),
                p.getStartDate(), p.getDeadline(), p.getPriority(), p.getStatus(), overdue,
                p.getCreatedAt(), p.getUpdatedAt());
    }
}
