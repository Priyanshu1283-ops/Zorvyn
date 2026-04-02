package com.zorvyn.project.dto.request;

import com.zorvyn.project.enums.Role;
import com.zorvyn.project.enums.UserStatus;

public record UserUpdateRequest(
        Role role,
        UserStatus status
) {}
