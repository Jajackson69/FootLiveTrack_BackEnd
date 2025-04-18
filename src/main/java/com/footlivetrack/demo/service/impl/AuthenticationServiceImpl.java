package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.entity.User;
import com.footlivetrack.demo.repository.UserRepository;
import com.footlivetrack.demo.service.interfaces.AuthenticationService;
import com.footlivetrack.demo.service.interfaces.MailService;
import com.footlivetrack.demo.util.TokenUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public void registerUser(String firstName, String lastName, String email, String password) throws MessagingException {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already taken.");
        }

        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(passwordEncoder.encode(password))
                .isVerified(false)
                .registrationDate(new java.util.Date())
                .build();

        String verificationToken = TokenUtils.generateVerificationToken();
        user.setVerificationToken(verificationToken);

        userRepository.save(user);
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
        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        User user = userOptional.get();
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        return TokenUtils.generateVerificationToken(); // Generating JWT token
    }
}
