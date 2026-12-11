package com.project.tms.util;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = newJwtUtil("test-secret-that-is-at-least-32-bytes-long");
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

    private static JwtUtil newJwtUtil(String secret) {
        JwtUtil util = new JwtUtil();
        ReflectionTestUtils.setField(util, "secret", secret);
        util.init();
        return util;
    }
}
