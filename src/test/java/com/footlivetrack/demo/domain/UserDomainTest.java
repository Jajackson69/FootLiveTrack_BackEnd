package com.footlivetrack.demo.domain;

import org.junit.jupiter.api.Test;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

class UserDomainTest {

    @Test
    void verify_transitionsVerifiedFalseToTrue_and_clearsToken() {
        User user = User.builder()
                .id(10L)
                .firstName("Jane")
                .lastName("Doe")
                .email("jane@example.com")
                .password("pwd")
                .verified(false)
                .verificationToken("token123")
                .resetToken(null)
                .balance(0)
                .registrationDate(new Date())
                .role(Role.BETTER)
                .build();

        User verified = user.verify();

        assertTrue(verified.getVerified());
        assertNull(verified.getVerificationToken());
        // original unchanged
        assertFalse(user.getVerified());
        assertEquals("token123", user.getVerificationToken());
    }

    @Test
    void verify_whenAlreadyVerified_throwsException() {
        User user = User.builder()
                .verified(true)
                .verificationToken(null)
                .build();

        assertThrows(IllegalStateException.class, user::verify);
    }

    @Test
    void canLogin_reflectsVerifiedFlag() {
        User u1 = User.builder().verified(false).build();
        User u2 = User.builder().verified(true).build();

        assertFalse(u1.canLogin());
        assertTrue(u2.canLogin());
    }
}
