package com.taskflow.dto;

import com.taskflow.entity.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank(message = "Email is required") @Email(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$", message = "Enter a valid email address") @Size(max = 254) String email,
        @NotBlank(message = "Username is required") @Pattern(regexp = "^[A-Za-z0-9_.]{3,30}$", message = "Use 3-30 letters, digits, dots or underscores") String username,
        @NotBlank(message = "Password is required") String password,
        @NotBlank(message = "Confirm your password") String confirmPassword,
        @NotBlank(message = "Phone number is required") @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Enter 10-15 digits, optionally starting with +") String phoneNumber,
        @NotNull(message = "Role is required") Role role,
        String invitationCode) {
}
