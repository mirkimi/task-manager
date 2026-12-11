package com.project.tms.util;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    private static final String SECRET = "test-secret-that-is-at-least-32-bytes-long";

    @BeforeEach
    void setUp() {
        jwtUtil = newJwtUtil(SECRET);
    }

    @Test
    void generatedTokenVerifiesAndCarriesUsername() {
        String token = jwtUtil.generateToken("alice");

        assertThat(jwtUtil.getUsername(token)).isEqualTo("alice");
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwtUtil.generateToken("alice");
        String tampered = token.substring(0, token.length() - 2) + (token.endsWith("A") ? "BB" : "AA");

        assertThatThrownBy(() -> jwtUtil.getUsername(tampered)).isInstanceOf(JwtException.class);
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        String foreignToken = newJwtUtil("a-completely-different-secret-of-32-bytes").generateToken("alice");

        assertThatThrownBy(() -> jwtUtil.getUsername(foreignToken)).isInstanceOf(JwtException.class);
    }

    @Test
    void longSecretStillRoundTrips() {
        // 64-byte secret: signWith(key) alone would pick HS512, which the HS256-only parser rejects.
        JwtUtil longKeyUtil = newJwtUtil("a".repeat(64));

        assertThat(longKeyUtil.getUsername(longKeyUtil.generateToken("alice"))).isEqualTo("alice");
    }

    @Test
    void compressedTokenIsRejectedEvenWithValidSignature() {
        String compressed = Jwts.builder()
                .subject("alice")
                .claim("padding", "x".repeat(10_000))
                .compressWith(Jwts.ZIP.DEF)
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();

        assertThatThrownBy(() -> jwtUtil.getUsername(compressed)).isInstanceOf(JwtException.class);
    }

    @Test
    void compressedJweIsRejected() {
        // The CVE-2026-142242 shape: a compressed JWE encrypted with RSA-OAEP to a public key.
        KeyPair recipient = Jwts.SIG.RS256.keyPair().build();
        String jwe = Jwts.builder()
                .subject("alice")
                .claim("padding", "x".repeat(10_000))
                .compressWith(Jwts.ZIP.DEF)
                .encryptWith(recipient.getPublic(), Jwts.KEY.RSA_OAEP_256, Jwts.ENC.A256GCM)
                .compact();

        assertThatThrownBy(() -> jwtUtil.getUsername(jwe)).isInstanceOf(JwtException.class);
    }

    private static JwtUtil newJwtUtil(String secret) {
        JwtUtil util = new JwtUtil();
        ReflectionTestUtils.setField(util, "secret", secret);
        util.init();
        return util;
    }
}
