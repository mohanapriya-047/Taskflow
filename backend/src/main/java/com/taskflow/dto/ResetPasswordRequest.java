package com.taskflow.dto;

import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(
        @NotBlank(message = "Reset session is missing") String resetToken,
        @NotBlank(message = "Password is required") String newPassword,
        @NotBlank(message = "Confirm your password") String confirmPassword) {
}
