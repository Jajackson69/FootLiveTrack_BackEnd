package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.Role;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.repository.interfaces.UserPersistenceRepository;
import com.footlivetrack.demo.service.interfaces.AuthenticationService;
import com.footlivetrack.demo.service.interfaces.MailService;
import com.footlivetrack.demo.util.JwtUtil;
import com.footlivetrack.demo.util.TokenUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserPersistenceRepository userPersistenceRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final MailService mailService;

    @Override
    public User registerUser(User user) throws MessagingException {
        if (userPersistenceRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email is already taken.");
        }

        User withToken = user.toBuilder()
                .password(passwordEncoder.encode(user.getPassword()))
                .verificationToken(TokenUtils.generateVerificationToken())
                .verified(false)
                .registrationDate(new Date())
                .role(Role.BETTER)
                .balance(0)
                .build();

        userPersistenceRepository.save(withToken);
        mailService.sendVerificationEmail(withToken);
        return withToken;
    }

    @Override
    public void verifyUser(String token) {
        User user = userPersistenceRepository.findByVerificationToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid token"));

        User verified = user.verify();
        userPersistenceRepository.save(verified);
    }

    @Override
    public String login(String email, String password) {
        User user = userPersistenceRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!user.canLogin()) {
            throw new IllegalArgumentException("User not verified");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return jwtUtil.generateToken(user);
    }
}