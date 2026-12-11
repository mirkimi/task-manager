package com.project.tms.util;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtUtil {

    private static final Duration TOKEN_VALIDITY = Duration.ofHours(1);

    @Value("${jwt.secret}")
    private String secret;

    // One key for both signing and verifying, so tokens we issue always verify.
    private SecretKey secretKey;

    private JwtParser parser;

    @PostConstruct
    void init() {
        // HS256 needs at least 32 bytes; this fails at startup instead of on the first login.
        secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        // Accept only what we issue: HS256-signed, uncompressed JWS tokens.
        // Turning off JWE and compression keeps CVE-2026-142242 (unbounded decompression of
        // compressed JWEs, unfixed in jjwt 0.13.0) and similar decompression bombs unreachable.
        parser = Jwts.parser()
                .verifyWith(secretKey)
                .sig().clear().add(Jwts.SIG.HS256).and()
                .key().clear().and()
                .enc().clear().and()
                .zip().clear().and()
                .build();
    }

    public String generateToken(String username) {
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(TOKEN_VALIDITY)))
                // Fixed algorithm: signWith(key) alone picks HS384/HS512 for longer secrets,
                // which the parser above would reject.
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Returns the username in a valid token.
     *
     * @throws JwtException if the token is malformed, tampered with or expired
     */
    public String getUsername(String token) {
        return parser
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public long getExpiresInSeconds() {
        return TOKEN_VALIDITY.toSeconds();
    }
}
