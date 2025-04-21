package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.entity.Role;
import com.footlivetrack.demo.entity.User;
import com.footlivetrack.demo.repository.UserRepository;
import com.footlivetrack.demo.service.interfaces.AuthenticationService;
import com.footlivetrack.demo.service.interfaces.MailService;
import com.footlivetrack.demo.util.JwtUtil;
import com.footlivetrack.demo.util.TokenUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;

import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final MailService mailService;


    @Override
    public void registerUser(String firstName, String lastName, String email, String password) throws MessagingException {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already taken.");
        }

        String verificationToken = TokenUtils.generateVerificationToken();

        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(passwordEncoder.encode(password))
                .verified(false)
                .verificationToken(verificationToken)
                .registrationDate(new Date())
                .role(Role.BETTER)
                .balance(0)
                .build();

        userRepository.save(user);
        mailService.sendVerificationEmail(user);
    }


    @Override
    public void verifyUser(String token) {
        Optional<User> userOptional = userRepository.findByVerificationToken(token);
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("Invalid verification token.");
        }

        User user = userOptional.get();
        user.setVerified(true);
        user.setVerificationToken(null);
        userRepository.save(user);
    }

    @Override
    public String login(String email, String password) {
        System.out.println("Attempting to login with email: " + email);
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            System.out.println("User not found for email: " + email);
            throw new IllegalArgumentException("Invalid email or password.");
        }

        User user = userOptional.get();
        System.out.println("User found: " + user.getEmail());
        System.out.println("User verified status: " + user.isVerified());

        if (!passwordEncoder.matches(password, user.getPassword())) {
            System.out.println("Password mismatch for user: " + user.getEmail());
            throw new IllegalArgumentException("Invalid email or password.");
        }

        // needs to be verified before trying to log in
        if (!user.isVerified()) {
            System.out.println("User not verified: " + user.getEmail());
            throw new IllegalArgumentException("User account not verified. Please check your email.");
        }

        try {
            String token = jwtUtil.generateToken(user);
            System.out.println("Generated JWT Token for user: " + user.getEmail());
            return token;
        } catch (Exception e) {
            System.out.println("Error generating token: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Could not generate authentication token", e);
        }
    }
}
