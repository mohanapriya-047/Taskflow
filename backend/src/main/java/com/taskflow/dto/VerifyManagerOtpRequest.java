package com.taskflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record VerifyManagerOtpRequest(
        @NotBlank(message = "Login session is missing") String challengeToken,
        @NotBlank(message = "Code is required") @Pattern(regexp = "^[0-9]{6}$", message = "Enter the 6-digit code") String otp) {
}
