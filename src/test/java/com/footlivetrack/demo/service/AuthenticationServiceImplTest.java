package com.footlivetrack.demo.service;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.repository.interfaces.UserPersistenceRepository;
import com.footlivetrack.demo.service.impl.AuthenticationServiceImpl;
import com.footlivetrack.demo.service.interfaces.MailService;
import com.footlivetrack.demo.validation.UserValidator;
import com.footlivetrack.demo.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;

public class AuthenticationServiceImplTest {
    private UserPersistenceRepository userRepo;
    private BCryptPasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;
    private MailService mailService;
    private UserValidator userValidator;
    private AuthenticationServiceImpl service;

    @BeforeEach
    void setUp() {
        userRepo = mock(UserPersistenceRepository.class);
        passwordEncoder = mock(BCryptPasswordEncoder.class);
        jwtUtil = mock(JwtUtil.class);
        mailService = mock(MailService.class);
        userValidator = mock(UserValidator.class);
        service = new AuthenticationServiceImpl(userRepo, passwordEncoder, jwtUtil, mailService, userValidator);
    }

    @Test
    void loginReturnsToken() {
        User user = User.builder().id(1L).email("test@example.com").password("password").verified(true).build();
        when(userRepo.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtUtil.generateToken(any())).thenReturn("token");
        String token = service.login("test@example.com", "password");
        assertNotNull(token);
    }
}