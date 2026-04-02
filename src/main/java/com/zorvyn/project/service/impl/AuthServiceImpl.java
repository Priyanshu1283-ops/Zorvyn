package com.zorvyn.project.service.impl;

import com.zorvyn.project.dto.request.AdminRegisterRequest;
import com.zorvyn.project.dto.request.LoginRequest;
import com.zorvyn.project.dto.request.RegisterRequest;
import com.zorvyn.project.dto.response.AuthResponse;
import com.zorvyn.project.entity.User;
import com.zorvyn.project.enums.Role;
import com.zorvyn.project.enums.UserStatus;
import com.zorvyn.project.exception.BadRequestException;
import com.zorvyn.project.exception.ResourceNotFoundException;
import com.zorvyn.project.exception.ConflictException;
import com.zorvyn.project.repository.UserRepository;
import com.zorvyn.project.security.JwtUtil;
import com.zorvyn.project.service.AuthService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    @Value("${app.admin.secret:}")
    private String configuredAdminSecret;

    private volatile String effectiveAdminSecret;

    @PostConstruct
    void initAdminSecret() {
        if (configuredAdminSecret == null || configuredAdminSecret.isBlank()) {
            effectiveAdminSecret = UUID.randomUUID().toString();
            log.warn("==========================================================");
            log.warn("  No ADMIN_SECRET configured. Auto-generated secret:");
            log.warn("  ADMIN_SECRET: {}", effectiveAdminSecret);
            log.warn("  Use this to call POST /api/auth/register-admin");
            log.warn("==========================================================");
        } else {
            effectiveAdminSecret = configuredAdminSecret;
            log.info("Admin secret loaded from environment variable.");
        }
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        assertUsernameAndEmailFree(request.username(), request.email());
        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.VIEWER)
                .status(UserStatus.ACTIVE)
                .build();
        userRepository.save(user);
        return buildAuthResponse(user);
    }

    @Override
    public AuthResponse registerAdmin(AdminRegisterRequest request) {
        if (!effectiveAdminSecret.equals(request.adminSecret())) {
            throw new BadRequestException("Invalid admin secret");
        }
        assertUsernameAndEmailFree(request.username(), request.email());
        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();
        userRepository.save(user);
        return buildAuthResponse(user);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (Exception e) {
            throw new BadRequestException("Invalid username or password");
        }
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BadRequestException("User account is inactive");
        }
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        return new AuthResponse(jwtUtil.generateToken(userDetails), user.getUsername(), user.getRole());
    }

    public String getAdminSecret() {
        if (configuredAdminSecret != null && !configuredAdminSecret.isBlank()) {
            throw new ResourceNotFoundException("Not available in production mode");
        }
        return effectiveAdminSecret;
    }

    private void assertUsernameAndEmailFree(String username, String email) {
        if (userRepository.existsByUsername(username)) throw new ConflictException("Username already taken");
        if (userRepository.existsByEmail(email)) throw new ConflictException("Email already registered");
    }

    // Builds token directly from the in-memory user — no extra DB hit
    private AuthResponse buildAuthResponse(User user) {
        UserDetails principal = new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
        return new AuthResponse(jwtUtil.generateToken(principal), user.getUsername(), user.getRole());
    }
}
