package com.zorvyn.project.dto.response;

import com.zorvyn.project.enums.Role;
import com.zorvyn.project.enums.UserStatus;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String email,
        Role role,
        UserStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
