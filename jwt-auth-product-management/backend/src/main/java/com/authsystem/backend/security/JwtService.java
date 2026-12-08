package com.authsystem.backend.security;

import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.authsystem.backend.model.User;
import com.authsystem.backend.repository.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final SecretKey signingKey;

    private final long expirationMs;

    private final String issuer;

    private final UserRepository userRepository;

    private final TokenRevocationService tokenRevocationService;

    public JwtService(

            @Value("${app.jwt.secret}") 
            String secret,

            @Value("${app.jwt.expiration-ms}") 
            long expirationMs,

            @Value("${app.jwt.issuer}") 
            String issuer,

            UserRepository userRepository,

            TokenRevocationService tokenRevocationService) {

        this.signingKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret));

        this.expirationMs = expirationMs;

        this.issuer = issuer;

        this.userRepository = userRepository;

        this.tokenRevocationService = tokenRevocationService;
    }

    public String generateToken(User user) {

        Date issuedAt = new Date();

        Date expiration = new Date(
                issuedAt.getTime() + expirationMs);

        return Jwts.builder()

                .subject(user.getEmail())

                .issuer(issuer)

                .id(UUID.randomUUID().toString())

                .claim("userId", user.getId().toString())

                .claim("role", user.getRole().name())

                .issuedAt(issuedAt)

                .expiration(expiration)

                .signWith(signingKey, Jwts.SIG.HS256)

                .compact();
    }

    public Claims extractAllClaims(String token) {

        return Jwts.parser()

                .verifyWith(signingKey)

                .requireIssuer(issuer)

                .build()

                .parseSignedClaims(token)

                .getPayload();
    }

    public String extractUsername(String token) {

        return extractAllClaims(token).getSubject();

    }

    public String extractTokenId(String token) {

        return extractAllClaims(token).getId();

    }

    public Date extractExpiration(String token) {

        return extractAllClaims(token).getExpiration();

    }

    public boolean isTokenValid(
            String token,
            UserDetails userDetails) {

        try {

            return isTokenValid(
                    extractAllClaims(token),
                    userDetails);

        } catch (JwtException | IllegalArgumentException ex) {

            return false;
        }
    }

    public boolean isTokenValid(
            Claims claims,
            UserDetails userDetails) {

        String email = claims.getSubject();

        String tokenId = claims.getId();

        String userId = claims.get(
                "userId",
                String.class);

        Date expiration = claims.getExpiration();

        if (email == null
                || email.isBlank()
                || tokenId == null
                || tokenId.isBlank()
                || userId == null
                || userId.isBlank()
                || expiration == null
                || !expiration.after(new Date())) {

            return false;
        }

        if (tokenRevocationService.isTokenRevoked(tokenId)) {

            return false;
        }

        return userDetails.getUsername().equals(email)

                && userDetails.isEnabled()

                && userDetails.isAccountNonLocked()

                && userDetails.isAccountNonExpired()

                && userDetails.isCredentialsNonExpired()

                && userRepository.findByEmail(email)

                        .map(user -> user.getId().toString().equals(userId))

                        .orElse(false);
    }

    public long getExpirationMs() {
        return expirationMs;
    }

}
