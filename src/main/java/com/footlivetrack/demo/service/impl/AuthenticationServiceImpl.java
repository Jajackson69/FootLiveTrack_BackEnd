package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.Role;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.LoginDTO;
import com.footlivetrack.demo.dto.TokenResponseDTO;
import com.footlivetrack.demo.dto.UserRequestDTO;
import com.footlivetrack.demo.dto.UserResponseDTO;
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
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final MailService mailService;

    @Override
    public UserResponseDTO registerUser(UserRequestDTO dto) throws MessagingException {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email is already taken.");
        }

        String token = TokenUtils.generateVerificationToken();

        User user = User.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .verified(false)
                .verificationToken(token)
                .registrationDate(new Date())
                .role(Role.BETTER)
                .balance(0)
                .build();

        UserEntity entity = UserMapper.toEntity(user);
        userRepository.save(entity);

        mailService.sendVerificationEmail(user);

        return UserMapper.toDTO(user);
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
    public TokenResponseDTO login(LoginDTO dto) {
        UserEntity entity = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        User user = UserMapper.toDomain(entity);

        if (!user.canLogin()) {
            throw new IllegalArgumentException("User not verified");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String jwt = jwtUtil.generateToken(entity);
        return new TokenResponseDTO(jwt);
    }
}


