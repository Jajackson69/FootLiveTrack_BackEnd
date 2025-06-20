package com.footlivetrack.demo.util;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.domain.IdentityDocumentType;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;
    private User user;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        user = User.builder()
                .names(List.of("Test", "User"))
                .email("test@e.com")
                .password("password")
                .verified(true)
                .birthDate(LocalDate.of(1990, 1, 1))
                .country("US")
                .city("New York")
                .phoneCountryCode("+1")
                .phoneNumber("1234567890")
                .addressLine1("123 Main St")
                .zipCode("10001")
                .addressVerified(false)
                .identityDocumentType(IdentityDocumentType.PASSPORT)
                .identityDocumentNumber("AB123456")
                .role(com.footlivetrack.demo.domain.Role.BETTER)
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
        assertEquals("BETTER", claims.get("role"));
    }

    @Test
    void validateToken_invalidToken_returnsFalse() {
        assertFalse(jwtUtil.validateToken("this.is.not.a.valid.token"));
    }
}
