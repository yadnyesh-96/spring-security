package com.authsystem.backend.model;

import com.authsystem.backend.enums.Role;

import java.time.Instant;
import java.util.UUID;

public class User {

    private final UUID id;

    private final String username;

    private final String email;

    private final String passwordHash;

    private final Role role;

    private volatile boolean verified;

    private final Instant createdAt;

    public User(
            String username,
            String email,
            String passwordHash,
            Role role) {

        this.id = UUID.randomUUID();
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.verified = false;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public boolean isVerified() {
        return verified;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void markAsVerified() {
        this.verified = true;
    }
}