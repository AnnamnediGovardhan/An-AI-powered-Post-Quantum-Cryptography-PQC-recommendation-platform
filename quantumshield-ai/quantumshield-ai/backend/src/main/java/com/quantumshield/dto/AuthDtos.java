package com.quantumshield.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public final class AuthDtos {
    public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 100) String username,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 100) String password,
        Set<String> roles) {}

    public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password) {}

    public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        String username,
        Set<String> roles) {}
}
