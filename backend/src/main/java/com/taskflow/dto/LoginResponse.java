package com.taskflow.dto;

/** Either a JWT (employees, verified managers) or an OTP challenge (managers). */
public record LoginResponse(boolean otpRequired, String token, String challengeToken, UserDto user) {
}
