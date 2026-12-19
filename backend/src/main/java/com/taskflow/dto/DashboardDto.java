package com.taskflow.dto;

/** totalEmployees is null on the employee dashboard. */
public record DashboardDto(long total, long completed, long inProgress, long notStarted, long overdue,
                           Long totalEmployees) {
}
