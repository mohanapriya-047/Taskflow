package com.taskflow.dto;

import com.taskflow.entity.Role;
import com.taskflow.entity.User;

public record UserDto(Long id, String username, String email, String phoneNumber, Role role) {
    public static UserDto from(User u) {
        return new UserDto(u.getId(), u.getUsername(), u.getEmail(), u.getPhoneNumber(), u.getRole());
    }
}
