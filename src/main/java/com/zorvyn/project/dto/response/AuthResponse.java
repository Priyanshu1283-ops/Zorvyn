package com.zorvyn.project.dto.response;

import com.zorvyn.project.enums.Role;

public record AuthResponse(
        String token,
        String username,
        Role role
) {}
