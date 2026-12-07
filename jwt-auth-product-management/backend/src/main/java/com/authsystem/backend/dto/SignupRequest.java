package com.authsystem.backend.dto;

import com.authsystem.backend.enums.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignupRequest(
    @NotBlank(message = "Username is required")
    @Size(
        min = 8,
        max = 50,
        message = "Username must contain 8 to 50 characters"
    )
    String username,

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    @Pattern(
        regexp = "^(?=.*_)(?=.*@).+$",
        message = "Email must contain @ and _"
    )
    String email,

    @NotBlank(message = "Password is required")
    @Size(
        min = 8,
        max = 12,
        message = "Password must contain 8 to 12 characters"
    )
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^a-zA-Z0-9\\s])\\S+$",
        message = "Password must contain uppercase, lowercase, number and special character without spaces"
    )
    String password,

    @NotNull(message = "User role is required")
    Role role
) {}
