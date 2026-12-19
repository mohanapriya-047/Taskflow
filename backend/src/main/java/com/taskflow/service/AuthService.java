package com.taskflow.service;

import com.taskflow.dto.*;
import com.taskflow.entity.OtpPurpose;
import com.taskflow.entity.Role;
import com.taskflow.entity.User;
import com.taskflow.exception.ApiException;
import com.taskflow.repository.UserRepository;
import com.taskflow.security.AppUserPrincipal;
import com.taskflow.security.JwtService;
import com.taskflow.util.PasswordRules;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final String BAD_LOGIN = "Invalid username, password or role";

    private final AuthenticationManager authenticationManager;
    private final UserRepository users;
    private final OtpService otpService;
    private final JwtService jwtService;
    private final PasswordEncoder encoder;

    public AuthService(AuthenticationManager authenticationManager, UserRepository users, OtpService otpService,
                       JwtService jwtService, PasswordEncoder encoder) {
        this.authenticationManager = authenticationManager;
        this.users = users;
        this.otpService = otpService;
        this.jwtService = jwtService;
        this.encoder = encoder;
    }

    public LoginResponse login(LoginRequest request) {
        AppUserPrincipal principal;
        try {
            principal = (AppUserPrincipal) authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())).getPrincipal();
        } catch (AuthenticationException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, BAD_LOGIN);
        }
        if (principal.role() != request.role()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, BAD_LOGIN);
        }
        User user = users.findById(principal.id())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, BAD_LOGIN));
        if (user.getRole() == Role.EMPLOYEE) {
            return new LoginResponse(false, jwtService.create(user), null, UserDto.from(user));
        }
        try {
            String challenge = otpService.issue(user, OtpPurpose.MANAGER_LOGIN);
            return new LoginResponse(true, null, challenge, null);
        } catch (MailException e) {
            log.error("Could not send login code to user id {} ({})", user.getId(), e.getClass().getSimpleName());
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "We could not send the verification email. Please try again later.");
        }
    }

    public LoginResponse verifyManagerOtp(VerifyManagerOtpRequest request) {
        User user = otpService.verifyManagerLogin(request.challengeToken(), request.otp());
        if (user.getRole() != Role.MANAGER || !user.isApproved()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Manager access is not authorised");
        }
        return new LoginResponse(false, jwtService.create(user), null, UserDto.from(user));
    }

    /** Behaves the same whether or not the account exists. */
    public void forgotPassword(ForgotPasswordRequest request) {
        findEmployee(request.identifier()).ifPresent(user -> {
            try {
                otpService.issue(user, OtpPurpose.PASSWORD_RESET);
            } catch (ApiException | MailException e) {
                log.warn("Reset code not sent for user id {} ({})", user.getId(), e.getClass().getSimpleName());
            }
        });
    }

    public ResetTokenResponse verifyResetOtp(VerifyResetOtpRequest request) {
        User user = findEmployee(request.identifier())
                .orElseThrow(() -> ApiException.badRequest("The code is invalid or has expired"));
        return new ResetTokenResponse(otpService.verifyPasswordReset(user, request.otp()));
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordRules.check(request.newPassword(), request.confirmPassword(), "newPassword");
        User user = otpService.consumeResetToken(request.resetToken());
        user.setPassword(encoder.encode(request.newPassword()));
        user.setTokenVersion(user.getTokenVersion() + 1);
    }

    private Optional<User> findEmployee(String identifier) {
        String value = identifier.trim();
        Optional<User> user = value.contains("@")
                ? users.findByEmailIgnoreCase(value)
                : users.findByUsernameIgnoreCase(value);
        return user.filter(u -> u.getRole() == Role.EMPLOYEE && u.isApproved());
    }
}
