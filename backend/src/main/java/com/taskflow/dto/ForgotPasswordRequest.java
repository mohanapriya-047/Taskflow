package com.taskflow.dto;

import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(@NotBlank(message = "Enter your email or username") String identifier) {
}
