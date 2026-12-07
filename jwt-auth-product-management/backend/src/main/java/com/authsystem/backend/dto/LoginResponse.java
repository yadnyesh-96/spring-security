package com.authsystem.backend.dto;

import com.authsystem.backend.enums.Role;

public record LoginResponse(

    String accessToken,

    String tokenType,

    long expiresIn,

    String username,

    String email,

    Role role,

    String message
    
) {}
