package com.authsystem.backend.dto;

import java.util.UUID;

import com.authsystem.backend.enums.Role;

public record SignupResponse(

    UUID userId,
    String username,
    String email,
    Role role,
    boolean verified,
    String message
    
) {}
