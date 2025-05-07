package com.footlivetrack.demo.util;

import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.domain.Role;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;
    private UserEntity user;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        user = UserEntity.builder()
                .email("test@e.com")
                .role(Role.BETTER)
                .build();
    }

    @Test
    void generateToken_and_validateToken_happyPath() {
        String token = jwtUtil.generateToken(user);
        assertNotNull(token);
        assertTrue(jwtUtil.validateToken(token), "validateToken should return true for a freshly generated token");
    }

    @Test
    void getClaims_containsSubjectAndRole() {
        String token = jwtUtil.generateToken(user);
        Claims claims = jwtUtil.getClaims(token);

        assertEquals("test@e.com", claims.getSubject());
        assertEquals("BETTER", claims.get("role", String.class));
    }

    @Test
    void validateToken_invalidToken_returnsFalse() {
        assertFalse(jwtUtil.validateToken("this.is.not.a.valid.token"));
    }
}
