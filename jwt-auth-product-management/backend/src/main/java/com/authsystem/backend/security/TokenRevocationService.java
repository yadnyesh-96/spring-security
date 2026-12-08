package com.authsystem.backend.security;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenRevocationService {

    private final Map<String, Instant> revokedTokens =
            new ConcurrentHashMap<>();

    public void revokeToken(
            String tokenId,
            Instant expiration) {

        if (expiration.isAfter(Instant.now())) {

            revokedTokens.put(tokenId, expiration);
        }
    }

    public boolean isTokenRevoked(String tokenId) {

        Instant expiration = revokedTokens.get(tokenId);

        if (expiration == null) {
            return false;
        }

        if (!expiration.isAfter(Instant.now())) {

            revokedTokens.remove(tokenId, expiration);

            return false;
        }

        return true;
    }

    @Scheduled(fixedDelay = 60000)
    public void removeExpiredTokens() {

        Instant now = Instant.now();

        revokedTokens.entrySet().removeIf(
                entry -> !entry.getValue().isAfter(now)
        );
    }
}