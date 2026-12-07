package com.authsystem.backend.model;

import java.time.Instant;

public class OtpDetails {

    private final String otp;
    private final Instant expiresAt;
    private int failedAttempts;

    public OtpDetails(String otp, Instant expiresAt) {
        this.otp = otp;
        this.expiresAt = expiresAt;
        this.failedAttempts = 0;
    }

    public String getOtp() {
        return otp;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public void incrementFailedAttempts() {
        this.failedAttempts++;
    }

    public boolean isExpired() {
        return !Instant.now().isBefore(expiresAt);
    }
}