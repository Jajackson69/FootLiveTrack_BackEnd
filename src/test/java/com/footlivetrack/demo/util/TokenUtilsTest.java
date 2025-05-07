package com.footlivetrack.demo.util;

import org.junit.jupiter.api.Test;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

class TokenUtilsTest {

    private static final Pattern UUID_REGEX =
            Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}");

    @Test
    void generateVerificationToken_returnsNonNullUniqueValues() {
        String t1 = TokenUtils.generateVerificationToken();
        String t2 = TokenUtils.generateVerificationToken();

        assertNotNull(t1);
        assertNotNull(t2);
        assertNotEquals(t1, t2, "Each token should be unique");
        assertTrue(UUID_REGEX.matcher(t1).matches(), "Token should match UUID pattern");
        assertTrue(UUID_REGEX.matcher(t2).matches(), "Token should match UUID pattern");
    }
}
