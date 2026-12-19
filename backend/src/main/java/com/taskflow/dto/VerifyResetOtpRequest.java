package com.taskflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record VerifyResetOtpRequest(
        @NotBlank(message = "Enter your email or username") String identifier,
        @NotBlank(message = "Code is required") @Pattern(regexp = "^[0-9]{6}$", message = "Enter the 6-digit code") String otp) {
}
