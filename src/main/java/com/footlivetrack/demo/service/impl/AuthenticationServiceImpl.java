package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.Role;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.repository.UserRepository;
import com.footlivetrack.demo.service.interfaces.AuthenticationService;
import com.footlivetrack.demo.service.interfaces.MailService;
import com.footlivetrack.demo.util.JwtUtil;
import com.footlivetrack.demo.util.TokenUtils;
import com.footlivetrack.demo.service.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final MailService mailService;

    @Override
    public User registerUser(User user) throws MessagingException {
        if (userRepository.existsByEmail(user.getEmail())) {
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

        userRepository.save(UserMapper.toEntity(withToken));
        mailService.sendVerificationEmail(withToken);
        return withToken;
    }

    @Override
    public void verifyUser(String token) {
        UserEntity entity = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid token"));
        User user    = UserMapper.toDomain(entity);
        User verified = user.verify();
        UserEntity updated = UserMapper.toEntity(verified);
        userRepository.save(updated);

    }
    @Override
    public String login(String email, String password) {
        UserEntity entity = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        User user = UserMapper.toDomain(entity);

        if (!user.canLogin()) {
            throw new IllegalArgumentException("User not verified");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return jwtUtil.generateToken(entity);
    }
}


