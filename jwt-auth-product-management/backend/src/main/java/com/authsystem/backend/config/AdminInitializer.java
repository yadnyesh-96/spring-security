package com.authsystem.backend.config;

import com.authsystem.backend.enums.Role;
import com.authsystem.backend.dto.SignupRequest;
import com.authsystem.backend.model.User;
import com.authsystem.backend.repository.UserRepository;

import jakarta.validation.Validator;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class AdminInitializer implements ApplicationRunner {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final Validator validator;

    @Value("${app.admin.enabled}")
    private boolean adminEnabled;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    public AdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            Validator validator) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
    }

    @Override
    public void run(ApplicationArguments args) {

        if (!adminEnabled) {
            return;
        }

        SignupRequest adminRequest = new SignupRequest(
                adminUsername,
                adminEmail,
                adminPassword,
                Role.ADMINISTRATOR
        );

        if (!validator.validate(adminRequest).isEmpty()) {

            throw new IllegalStateException(
                    "Invalid administrator configuration"
            );
        }

        String email = adminEmail
                .trim()
                .toLowerCase(Locale.ROOT);

        String passwordHash =
                passwordEncoder.encode(adminPassword);

        User admin = new User(
                adminUsername,
                email,
                passwordHash,
                Role.ADMINISTRATOR
        );

        admin.markAsVerified();

        if (!userRepository.save(admin)) {

            throw new IllegalStateException(
                    "Administrator email already exists"
            );
        }

        System.out.println(
                "Administrator initialized successfully"
        );
    }
}