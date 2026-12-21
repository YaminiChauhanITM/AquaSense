package com.example.backend.security;

import com.example.backend.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long accessMinutes;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.access-minutes:15}") long accessMinutes) {
        if (secret == null || secret.length() < 32) throw new IllegalArgumentException("APP_JWT_SECRET must contain at least 32 characters");
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessMinutes = accessMinutes;
    }

    public String generateAccessToken(User user) {
        Instant now=Instant.now();
        return Jwts.builder().subject(user.getUsername()).claim("uid",user.getId())
                .claim("role",user.getRole().name()).issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessMinutes*60))).signWith(key).compact();
    }

    public Jws<Claims> validate(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
    }
}
