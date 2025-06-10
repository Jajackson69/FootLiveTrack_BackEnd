package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.domain.Role;
import com.footlivetrack.demo.exception.ValidationException;
import com.footlivetrack.demo.repository.interfaces.UserPersistenceRepository;
import com.footlivetrack.demo.service.interfaces.MailService;
import com.footlivetrack.demo.util.JwtUtil;

import com.footlivetrack.demo.validation.UserValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import jakarta.mail.MessagingException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationServiceImplTest {

    private AuthenticationServiceImpl service;
    private UserPersistenceRepository userRepo;
    private BCryptPasswordEncoder encoder;
    private JwtUtil jwtUtil;
    private MailService mailService;
    private UserValidator userValidator;

    @BeforeEach
    void setUp() {
        userRepo = mock(UserPersistenceRepository.class);
        encoder = new BCryptPasswordEncoder();
        jwtUtil = mock(JwtUtil.class);
        mailService = mock(MailService.class);
        userValidator = mock(UserValidator.class);
        service = new AuthenticationServiceImpl(userRepo, encoder, jwtUtil, mailService, userValidator);
    }

    @Test
    void registerUser_success_savesEntity_and_sendsMail() throws MessagingException {
        User user = User.builder()
                .names(List.of("John", "Doe"))
                .email("john@example.com")
                .password("password123")
                .birthDate(LocalDate.now())
                .country("US")
                .city("New York")
                .build();

        when(userRepo.existsByEmail(user.getEmail())).thenReturn(false);
        doAnswer(invocation -> null).when(userValidator).validateNewUser(any(User.class));
        doAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            return savedUser.toBuilder().id(1L).build();
        }).when(userRepo).save(any(User.class));

        User registeredUser = service.registerUser(user);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userValidator).validateNewUser(userCaptor.capture());
        verify(userRepo).save(userCaptor.capture());
        verify(mailService).sendVerificationEmail(userCaptor.capture());
        
        assertThat(registeredUser.getEmail()).isEqualTo("john@example.com");
        assertThat(registeredUser.getRole()).isEqualTo(Role.BETTER);
        assertThat(registeredUser.getBalance()).isZero();
        assertThat(registeredUser.getVerified()).isFalse();
        assertThat(registeredUser.getVerificationToken()).isNotNull();
    }

    @Test
    void login_success_returnsToken() throws Exception {
        User user = User.builder()
                .email("user@example.com")
                .password(encoder.encode("password123"))
                .verified(true)
                .build();

        when(userRepo.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(user)).thenReturn("test.jwt.token");

        String token = service.login("user@example.com", "password123");
        
        assertThat(token).isEqualTo("test.jwt.token");
    }

    @Test
    void login_unverified_throws() throws Exception {
        User user = User.builder()
                .email("user@example.com")
                .password(encoder.encode("password123"))
                .verified(false)
                .build();

        when(userRepo.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        ValidationException exception = assertThrows(ValidationException.class, 
            () -> service.login("user@example.com", "password123"));
            
        assertThat(exception.getMessage()).contains("Account not verified");
    }

    @Test
    void login_invalidPassword_throws() throws Exception {
        User user = User.builder()
                .email("user@example.com")
                .password(encoder.encode("correctPassword"))
                .verified(true)
                .build();

        when(userRepo.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        ValidationException exception = assertThrows(ValidationException.class, 
            () -> service.login("user@example.com", "wrongPassword"));
            
        assertThat(exception.getMessage()).contains("Invalid email or password");
    }
    
    @Test
    void verifyUser_success() throws Exception {
        String token = "valid-token";
        User user = User.builder()
                .verificationToken(token)
                .verified(false)
                .build();
                
        when(userRepo.findByVerificationToken(token)).thenReturn(Optional.of(user));
        doAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            return savedUser.toBuilder().verified(true).build();
        }).when(userRepo).save(any(User.class));
        
        service.verifyUser(token);
        
        verify(userRepo).save(any(User.class));
    }
}