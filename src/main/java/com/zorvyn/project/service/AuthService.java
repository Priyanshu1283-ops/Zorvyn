package com.zorvyn.project.service;

import com.zorvyn.project.dto.request.AdminRegisterRequest;
import com.zorvyn.project.dto.request.LoginRequest;
import com.zorvyn.project.dto.request.RegisterRequest;
import com.zorvyn.project.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse registerAdmin(AdminRegisterRequest request);
    AuthResponse login(LoginRequest request);
    String getAdminSecret();
}
