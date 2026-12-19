package com.taskflow.service;

import com.taskflow.dto.RegisterRequest;
import com.taskflow.dto.UserDto;
import com.taskflow.entity.ManagerInvitation;
import com.taskflow.entity.Role;
import com.taskflow.entity.User;
import com.taskflow.exception.ApiException;
import com.taskflow.repository.ManagerInvitationRepository;
import com.taskflow.repository.UserRepository;
import com.taskflow.util.PasswordRules;
import com.taskflow.util.TokenUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Locale;

@Service
public class UserService {
    private final UserRepository users;
    private final ManagerInvitationRepository invitations;
    private final PasswordEncoder encoder;
    private final Clock clock;

    public UserService(UserRepository users, ManagerInvitationRepository invitations,
                       PasswordEncoder encoder, Clock clock) {
        this.users = users;
        this.invitations = invitations;
        this.encoder = encoder;
        this.clock = clock;
    }

    @Transactional
    public UserDto register(RegisterRequest request) {
        PasswordRules.check(request.password(), request.confirmPassword(), "password");
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        // Check the invitation first, so uninvited people learn nothing about existing accounts.
        if (request.role() == Role.MANAGER) {
            redeemInvitation(request.invitationCode(), email);
        }
        if (users.existsByEmailIgnoreCase(email)) {
            throw ApiException.field(HttpStatus.CONFLICT, "email", "This email is already registered");
        }
        if (users.existsByUsernameIgnoreCase(request.username())) {
            throw ApiException.field(HttpStatus.CONFLICT, "username", "This username is taken");
        }
        User user = new User();
        user.setEmail(email);
        user.setUsername(request.username());
        user.setPassword(encoder.encode(request.password()));
        user.setPhoneNumber(request.phoneNumber());
        user.setRole(request.role());
        user.setApproved(true); // managers only get this far with a valid invitation
        user.setCreatedAt(clock.instant());
        return UserDto.from(users.save(user));
    }

    private void redeemInvitation(String code, String email) {
        ApiException invalid = ApiException.field(HttpStatus.FORBIDDEN, "invitationCode",
                "A valid manager invitation for this email is required");
        if (code == null || code.isBlank()) {
            throw invalid;
        }
        ManagerInvitation invitation = invitations.findByCodeHash(TokenUtil.sha256(code.trim()))
                .orElseThrow(() -> invalid);
        if (invitation.isUsed() || invitation.getExpiresAt().isBefore(clock.instant())
                || !invitation.getEmail().equalsIgnoreCase(email)) {
            throw invalid;
        }
        invitation.setUsed(true);
    }

    @Transactional(readOnly = true)
    public UserDto get(Long id) {
        return users.findById(id).map(UserDto::from)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @Transactional(readOnly = true)
    public List<UserDto> employees() {
        return users.findByRoleAndApprovedTrueOrderByUsernameAsc(Role.EMPLOYEE).stream()
                .map(UserDto::from).toList();
    }
}
