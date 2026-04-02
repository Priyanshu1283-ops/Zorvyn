package com.zorvyn.project.controller;

import com.zorvyn.project.dto.request.AdminRegisterRequest;
import com.zorvyn.project.dto.request.LoginRequest;
import com.zorvyn.project.dto.request.RegisterRequest;
import com.zorvyn.project.dto.response.AuthResponse;
import com.zorvyn.project.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/register-admin")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registerAdmin(@Valid @RequestBody AdminRegisterRequest request) {
        return authService.registerAdmin(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/admin-secret")
    public Map<String, String> getAdminSecret() {
        return Map.of("adminSecret", authService.getAdminSecret());
    }
}
