package com.taskflow.util;

import com.taskflow.exception.ApiException;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;

public final class PasswordRules {
    private PasswordRules() {
    }

    public static void check(String password, String confirm, String field) {
        // BCrypt only accepts 72 bytes.
        if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72
                || !password.matches(".*[A-Za-z].*") || !password.matches(".*[0-9].*")) {
            throw ApiException.field(HttpStatus.BAD_REQUEST, field,
                    "Use 8-72 characters with at least one letter and one number");
        }
        if (!password.equals(confirm)) {
            throw ApiException.field(HttpStatus.BAD_REQUEST, "confirmPassword", "Passwords do not match");
        }
    }
}
