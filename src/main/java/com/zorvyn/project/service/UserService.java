package com.zorvyn.project.service;

import com.zorvyn.project.dto.request.UserUpdateRequest;
import com.zorvyn.project.dto.response.PagedResponse;
import com.zorvyn.project.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {
    PagedResponse<UserResponse> getAllUsers(Pageable pageable);
    UserResponse getUserById(Long id);
    UserResponse updateUser(Long id, UserUpdateRequest request);
    void deleteUser(Long id);
}
