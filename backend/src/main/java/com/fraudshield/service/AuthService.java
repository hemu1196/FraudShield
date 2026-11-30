package com.fraudshield.service;

import com.fraudshield.dto.AuthDtos.*;
import com.fraudshield.entity.RoleEntity;
import com.fraudshield.entity.UserEntity;
import com.fraudshield.repository.RoleRepository;
import com.fraudshield.repository.UserRepository;
import com.fraudshield.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuditLogService auditLogService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider tokenProvider,
            AuditLogService auditLogService
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.auditLogService = auditLogService;
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        String jwt = tokenProvider.generateToken(authentication);
        UserEntity user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new RuntimeException("User not found"));

        auditLogService.record(user.getUsername(), "LOGIN", "USER", String.valueOf(user.getId()), "Successful login", null);

        return AuthResponse.of(jwt, user.getUsername(), user.getRole().getName(), user.getFullName());
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username is already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already in use");
        }

        String targetRole = request.role() != null ? request.role() : "ROLE_FRAUD_ANALYST";
        if (!targetRole.startsWith("ROLE_")) {
            targetRole = "ROLE_" + targetRole;
        }

        RoleEntity role = roleRepository.findByName(targetRole)
                .orElseGet(() -> roleRepository.save(new RoleEntity(request.role(), "Auto-created role")));

        UserEntity user = new UserEntity();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setFullName(request.fullName());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setEnabled(true);

        userRepository.save(user);

        String jwt = tokenProvider.generateTokenFromUsername(user.getUsername(), role.getName());
        auditLogService.record(user.getUsername(), "REGISTER", "USER", String.valueOf(user.getId()), "Registered user", null);

        return AuthResponse.of(jwt, user.getUsername(), role.getName(), user.getFullName());
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile(String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().getName(),
                user.isEnabled()
        );
    }
}
