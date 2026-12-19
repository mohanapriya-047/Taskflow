package com.taskflow.dto;

import com.taskflow.entity.Priority;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record ProjectRequest(
        @NotBlank(message = "Project name is required") @Size(max = 150, message = "Maximum 150 characters") String projectName,
        @NotBlank(message = "Description is required") @Size(max = 2000, message = "Maximum 2000 characters") String description,
        @NotNull(message = "Choose an employee") Long assignedEmployeeId,
        @NotNull(message = "Start date is required") LocalDate startDate,
        @NotNull(message = "Deadline is required") LocalDate deadline,
        @NotNull(message = "Priority is required") Priority priority) {
}
