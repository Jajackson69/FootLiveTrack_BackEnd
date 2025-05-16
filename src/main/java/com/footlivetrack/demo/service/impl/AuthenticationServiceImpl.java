package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.Role;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.exception.ValidationException;
import com.footlivetrack.demo.repository.interfaces.UserPersistenceRepository;
import com.footlivetrack.demo.service.interfaces.AuthenticationService;
import com.footlivetrack.demo.service.interfaces.MailService;
import com.footlivetrack.demo.util.JwtUtil;
import com.footlivetrack.demo.util.TokenUtils;
import com.footlivetrack.demo.validation.UserValidator;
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
    private final UserValidator userValidator;

    @Override
    public User registerUser(User user) throws MessagingException {
        // Validate the user data
        userValidator.validateNewUser(user);
        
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
        if (token == null || token.trim().isEmpty()) {
            throw new ValidationException("Verification token is required");
        }
        
        User user = userPersistenceRepository.findByVerificationToken(token)
                .orElseThrow(() -> new ValidationException("Invalid or expired verification token"));

        User verified = user.verify();
        userPersistenceRepository.save(verified);
    }

    @Override
    public String login(String email, String password) {
        // Validate inputs
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email is required");
        }
        
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Password is required");
        }
        
        // Find user by email
        User user = userPersistenceRepository.findByEmail(email)
                .orElseThrow(() -> new ValidationException("Invalid email or password"));

        // Check if user is verified
        if (!user.canLogin()) {
            throw new ValidationException("Account not verified. Please check your email for verification link");
        }

        // Validate password
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ValidationException("Invalid email or password");
        }

        return jwtUtil.generateToken(user);
    }
}