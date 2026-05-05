package com.jobportal.dto;

import com.jobportal.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AuthDtos {
    public record RegisterRequest(
            @NotNull @Size(min = 2, max = 120) String name,
            @NotNull @Email String email,
            @NotNull @Size(min = 6, max = 80) String password,
            @NotNull Role role
    ) {}

    public record LoginRequest(
            @NotNull @Email String email,
            @NotNull String password
    ) {}

    public record AuthResponse(String token, UserResponse user) {}
}
