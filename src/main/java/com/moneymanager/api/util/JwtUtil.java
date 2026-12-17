package com.moneymanager.api.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {

    private static final Duration TOKEN_LIFETIME = Duration.ofDays(7);

    @Value("${jwt.secret.key}")
    private String encodedKey;

    private Key secretKey;

    @PostConstruct
    public void init() {
        if (encodedKey == null || encodedKey.isBlank()) {
            throw new IllegalStateException("JWT_SECRET_KEY environment variable is not set");
        }
        // Keys.hmacShaKeyFor rejects keys shorter than 256 bits.
        secretKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(encodedKey));
    }

    public String generateToken(Long userId, String email) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(email)
                .claim("userId", userId)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plus(TOKEN_LIFETIME)))
                .signWith(secretKey)
                .compact();
    }

    public Claims getClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token).getBody();
    }
}
