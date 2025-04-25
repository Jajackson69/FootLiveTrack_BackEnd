package com.footlivetrack.demo.util;

import com.footlivetrack.demo.entity.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private final Key jwtSecret = Keys.secretKeyFor(SignatureAlgorithm.HS512);  // Generate secure 512-bit key, the one previously used was 80 so not long enough
    private final long jwtExpirationMs = 86400000; // 1 day

    public String generateToken(UserEntity user) {
        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("role", user.getRole().toString())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(jwtSecret)  // Sign with generated secure key
                .compact();
    }

    public Claims getClaims(String token) {
        return Jwts.parserBuilder()  // Updated to the newer API
                .setSigningKey(jwtSecret)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
