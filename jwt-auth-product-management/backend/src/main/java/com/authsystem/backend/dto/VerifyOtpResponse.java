package com.authsystem.backend.dto;

public record VerifyOtpResponse(

    String email,
    boolean verified,
    String message
) {}
