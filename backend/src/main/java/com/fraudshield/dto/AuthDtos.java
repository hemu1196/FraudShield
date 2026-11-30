package com.fraudshield.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank(message = "Username is required") String username,
            @NotBlank(message = "Password is required") String password
    ) implements Serializable {}

    public record RegisterRequest(
            @NotBlank(message = "Username is required") String username,
            @Email(message = "Valid email is required") String email,
            @NotBlank(message = "Password is required") String password,
            @NotBlank(message = "Full name is required") String fullName,
            String role // ADMIN, FRAUD_ANALYST, AUDITOR
    ) implements Serializable {}

    public record AuthResponse(
            String token,
            String tokenType,
            String username,
            String role,
            String fullName
    ) implements Serializable {
        public static AuthResponse of(String token, String username, String role, String fullName) {
            return new AuthResponse(token, "Bearer", username, role, fullName);
        }
    }

    public record UserProfileResponse(
            Long id,
            String username,
            String email,
            String fullName,
            String role,
            boolean enabled
    ) implements Serializable {}
}
