package com.footlivetrack.demo.util;

import java.util.UUID;

public class TokenUtils {

    public static String generateVerificationToken() {
        return UUID.randomUUID().toString();
    }
}
