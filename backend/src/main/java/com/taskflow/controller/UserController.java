package com.taskflow.controller;

import com.taskflow.dto.ApiResponse;
import com.taskflow.dto.UserDto;
import com.taskflow.security.AppUserPrincipal;
import com.taskflow.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ApiResponse<UserDto> me(@AuthenticationPrincipal AppUserPrincipal user) {
        return ApiResponse.ok("OK", userService.get(user.id()));
    }
}
