package com.authsystem.backend.security;

import java.util.Date;
import java.util.UUID;
import java.util.Base64.Decoder;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.authsystem.backend.model.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final SecretKey signingKey;

    private final long expirationMs;

    private final String issuer;

    public JwtService(

            @Value("${app.jwt.secret}") String secret,

            @Value("${app.jwt.expiration-ms}") long expirationMs,

            @Value("${app.jwt.issuer}") String issuer) {

        this.signingKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret));

        this.expirationMs = expirationMs;

        this.issuer = issuer;
    }

    public String generateToken(User user) {

        Date issuedAt = new Date();

        Date expiration = new Date(
                issuedAt.getTime() + expirationMs);

        return Jwts.builder()

                .subject(user.getEmail())

                .issuer(issuer)

                .id(UUID.randomUUID().toString())

                .claim("role", user.getRole().name())

                .issuedAt(issuedAt)

                .expiration(expiration)

                .signWith(signingKey, Jwts.SIG.HS256)

                .compact();
    }

    public Claims extractAllClaims(String token){

            return Jwts.parser()

                    .verifyWith(signingKey)

                    .requireIssuer(issuer)

                    .build()

                    .parseSignedClaims(token)

                    .getPayload();
    }

    public String extractUsername(String token){

        return extractAllClaims(token).getSubject();
    
    }

    public String extractTokenId(String token){
    
        return extractAllClaims(token).getId();
    
    }

    public Date extractExpiration(String token){
        
        return extractAllClaims(token).getExpiration();

    }

    public boolean isTokenValid(
        String token,
        UserDetails userDetails
    ){
        try{
            Claims claims = extractAllClaims(token);

            String username = claims.getSubject();

            Date expiration = claims.getExpiration();

            return userDetails.getUsername().equals(username)
                    && expiration != null
                    && expiration.after(new Date())
                    && userDetails.isEnabled()
                    && userDetails.isAccountNonLocked()
                    && userDetails.isAccountNonExpired()
                    && userDetails.isCredentialsNonExpired();

        } catch (JwtException | IllegalArgumentException ex){
            return false;
        }
    }

    public long getExpirationMs(){
        return expirationMs;
    }

}
