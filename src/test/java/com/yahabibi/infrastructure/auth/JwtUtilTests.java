package com.yahabibi.infrastructure.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtUtilTests {

    @Test
    void generateAndParseToken() {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "test-jwt-secret-for-yahabibi");
        ReflectionTestUtils.setField(jwtUtil, "expireDays", 30);
        jwtUtil.init();

        String token = jwtUtil.generateToken(42L);

        assertThat(jwtUtil.parseUserId(token)).isEqualTo(42L);
        assertThat(jwtUtil.parseUserId("bad-token")).isNull();
    }
}
