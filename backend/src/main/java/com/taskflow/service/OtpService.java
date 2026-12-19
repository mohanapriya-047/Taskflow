package com.taskflow.service;

import com.taskflow.entity.OtpPurpose;
import com.taskflow.entity.OtpVerification;
import com.taskflow.entity.User;
import com.taskflow.exception.ApiException;
import com.taskflow.repository.OtpRepository;
import com.taskflow.util.TokenUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class OtpService {
    private static final String BAD_CODE = "The code is invalid or has expired";

    private final OtpRepository otps;
    private final PasswordEncoder encoder;
    private final EmailService emailService;
    private final Clock clock;
    private final long expiryMinutes;
    private final int maxAttempts;
    private final long cooldownSeconds;
    private final long maxPerHour;
    private final long resetTokenMinutes;

    public OtpService(OtpRepository otps, PasswordEncoder encoder, EmailService emailService, Clock clock,
                      @Value("${app.otp.expiry-minutes}") long expiryMinutes,
                      @Value("${app.otp.max-attempts}") int maxAttempts,
                      @Value("${app.otp.resend-cooldown-seconds}") long cooldownSeconds,
                      @Value("${app.otp.max-per-hour}") long maxPerHour,
                      @Value("${app.otp.reset-token-minutes}") long resetTokenMinutes) {
        this.otps = otps;
        this.encoder = encoder;
        this.emailService = emailService;
        this.clock = clock;
        this.expiryMinutes = expiryMinutes;
        this.maxAttempts = maxAttempts;
        this.cooldownSeconds = cooldownSeconds;
        this.maxPerHour = maxPerHour;
        this.resetTokenMinutes = resetTokenMinutes;
    }

    /**
     * Emails a new code and returns the challenge token for this login attempt.
     * Only the newest code per user and purpose is accepted.
     * If the email fails, the transaction rolls back and no code is stored.
     */
    @Transactional
    public String issue(User user, OtpPurpose purpose) {
        Instant now = clock.instant();
        boolean tooSoon = otps.findFirstByUserIdAndPurposeOrderByIdDesc(user.getId(), purpose)
                .map(last -> last.getCreatedAt().plusSeconds(cooldownSeconds).isAfter(now))
                .orElse(false);
        if (tooSoon || otps.countByUserIdAndPurposeAndCreatedAtAfter(
                user.getId(), purpose, now.minus(Duration.ofHours(1))) >= maxPerHour) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "Too many code requests. Please wait before trying again.");
        }
        String code = TokenUtil.sixDigitCode();
        String challenge = TokenUtil.randomToken();
        OtpVerification otp = new OtpVerification();
        otp.setUser(user);
        otp.setPurpose(purpose);
        otp.setOtpHash(encoder.encode(code));
        otp.setChallengeHash(TokenUtil.sha256(challenge));
        otp.setExpiryTime(now.plus(Duration.ofMinutes(expiryMinutes)));
        otp.setCreatedAt(now);
        otps.save(otp);
        emailService.sendOtp(user.getEmail(), code, purpose, expiryMinutes);
        return challenge;
    }

    // noRollbackFor keeps the failed-attempt count when the code is wrong.
    @Transactional(noRollbackFor = ApiException.class)
    public User verifyManagerLogin(String challengeToken, String code) {
        Long id = otps.findIdByChallengeHash(TokenUtil.sha256(challengeToken))
                .orElseThrow(() -> ApiException.badRequest(BAD_CODE));
        OtpVerification otp = otps.lockById(id).orElseThrow(() -> ApiException.badRequest(BAD_CODE));
        if (otp.getPurpose() != OtpPurpose.MANAGER_LOGIN) {
            throw ApiException.badRequest(BAD_CODE);
        }
        check(otp, code);
        User user = otp.getUser();
        user.getRole(); // load before the transaction ends
        return user;
    }

    /** Returns a single-use token that allows one password reset. */
    @Transactional(noRollbackFor = ApiException.class)
    public String verifyPasswordReset(User user, String code) {
        Long id = otps.findFirstByUserIdAndPurposeOrderByIdDesc(user.getId(), OtpPurpose.PASSWORD_RESET)
                .map(OtpVerification::getId)
                .orElseThrow(() -> ApiException.badRequest(BAD_CODE));
        OtpVerification otp = otps.lockById(id).orElseThrow(() -> ApiException.badRequest(BAD_CODE));
        check(otp, code);
        String token = TokenUtil.randomToken();
        otp.setResetTokenHash(TokenUtil.sha256(token));
        otp.setResetTokenExpiry(clock.instant().plus(Duration.ofMinutes(resetTokenMinutes)));
        return token;
    }

    /** Must run inside the caller's transaction so the token is used up with the password change. */
    @Transactional
    public User consumeResetToken(String token) {
        String expired = "Your reset session has expired. Request a new code.";
        Long id = otps.findIdByResetTokenHash(TokenUtil.sha256(token))
                .orElseThrow(() -> ApiException.badRequest(expired));
        OtpVerification otp = otps.lockById(id).orElseThrow(() -> ApiException.badRequest(expired));
        if (otp.getResetTokenHash() == null || otp.getResetTokenExpiry().isBefore(clock.instant())
                || !isNewest(otp)) {
            throw ApiException.badRequest(expired);
        }
        otp.setResetTokenHash(null);
        return otp.getUser();
    }

    private void check(OtpVerification otp, String code) {
        if (otp.isVerified() || !isNewest(otp) || otp.getExpiryTime().isBefore(clock.instant())) {
            throw ApiException.badRequest(BAD_CODE);
        }
        if (otp.getAttempts() >= maxAttempts) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many wrong attempts. Request a new code.");
        }
        if (!encoder.matches(code, otp.getOtpHash())) {
            otp.setAttempts(otp.getAttempts() + 1);
            throw ApiException.badRequest(BAD_CODE);
        }
        otp.setVerified(true);
    }

    private boolean isNewest(OtpVerification otp) {
        return otps.findFirstByUserIdAndPurposeOrderByIdDesc(otp.getUser().getId(), otp.getPurpose())
                .map(newest -> newest.getId().equals(otp.getId()))
                .orElse(false);
    }
}
