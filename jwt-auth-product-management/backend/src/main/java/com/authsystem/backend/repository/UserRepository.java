package com.authsystem.backend.repository;

import com.authsystem.backend.model.User;
import org.springframework.stereotype.Repository;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class UserRepository {

    private final Map<String, User> users =
            new ConcurrentHashMap<>();

    public boolean save(User user) {

        return users.putIfAbsent(
                normalizeEmail(user.getEmail()),
                user
        ) == null;
    }

    public Optional<User> findByEmail(String email) {

        return Optional.ofNullable(
                users.get(normalizeEmail(email))
        );
    }

    public boolean existsByEmail(String email) {

        return users.containsKey(normalizeEmail(email));
    }

    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }
}