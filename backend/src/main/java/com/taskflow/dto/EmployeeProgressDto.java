package com.taskflow.dto;

import java.time.Instant;
import java.util.List;

public record EmployeeProgressDto(Long employeeId, String employeeName, int assigned, int completed,
                                  int pending, int overdue, int completionPercent, Instant lastUpdated,
                                  List<ProjectDto> projects) {
}
