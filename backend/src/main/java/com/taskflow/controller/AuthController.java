package com.taskflow.controller;

import com.taskflow.dto.*;
import com.taskflow.service.AuthService;
import com.taskflow.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserDto> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok("Registration successful. Please sign in.", userService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        String message = response.otpRequired() ? "We emailed you a verification code" : "Signed in";
        return ApiResponse.ok(message, response);
    }

    @PostMapping("/verify-manager-otp")
    public ApiResponse<LoginResponse> verifyManagerOtp(@Valid @RequestBody VerifyManagerOtpRequest request) {
        return ApiResponse.ok("Signed in", authService.verifyManagerOtp(request));
    }

    @PostMapping("/forgot-password")
    public ApiResponse<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ApiResponse.ok("If an employee account matches, a code has been emailed to it.", null);
    }

    @PostMapping("/verify-reset-otp")
    public ApiResponse<ResetTokenResponse> verifyResetOtp(@Valid @RequestBody VerifyResetOtpRequest request) {
        return ApiResponse.ok("Code verified", authService.verifyResetOtp(request));
    }

    @PostMapping("/reset-password")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ApiResponse.ok("Password updated. Please sign in.", null);
    }
}
