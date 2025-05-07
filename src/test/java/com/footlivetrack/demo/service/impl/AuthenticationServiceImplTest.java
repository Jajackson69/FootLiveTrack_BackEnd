package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.dto.LoginDTO;
import com.footlivetrack.demo.dto.UserRequestDTO;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.repository.UserRepository;
import com.footlivetrack.demo.service.interfaces.MailService;
import com.footlivetrack.demo.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import jakarta.mail.MessagingException;
import java.util.Date;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AuthenticationServiceImplTest {

    private AuthenticationServiceImpl service;
    private UserRepository userRepo;
    private BCryptPasswordEncoder encoder;
    private JwtUtil jwtUtil;
    private MailService mailService;

    @BeforeEach
    void setUp() {
        userRepo = mock(UserRepository.class);
        encoder = new BCryptPasswordEncoder();
        jwtUtil = mock(JwtUtil.class);
        mailService = mock(MailService.class);
        service = new AuthenticationServiceImpl(userRepo, encoder, jwtUtil, mailService);
    }

    @Test
    void registerUser_success_savesEntity_and_sendsMail() throws MessagingException {
        UserRequestDTO req = new UserRequestDTO();
        req.setFirstName("A"); req.setLastName("B"); req.setEmail("a@b.com"); req.setPassword("pass123");
        when(userRepo.existsByEmail(req.getEmail())).thenReturn(false);

        var dto = service.registerUser(req);

        ArgumentCaptor<UserEntity> cap = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepo).save(cap.capture());
        assertThat(cap.getValue().getEmail()).isEqualTo("a@b.com");
        verify(mailService).sendVerificationEmail(any());
        assertThat(dto.getEmail()).isEqualTo("a@b.com");
    }

    @Test
    void registerUser_emailTaken_throws() {
        UserRequestDTO req = new UserRequestDTO(); req.setEmail("x@x.com");
        when(userRepo.existsByEmail("x@x.com")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.registerUser(req));
    }

    @Test
    void login_success_returnsToken() {
        LoginDTO dto = new LoginDTO(); dto.setEmail("u@u.com"); dto.setPassword("pwd");
        UserEntity ent = UserEntity.builder().email("u@u.com").password(encoder.encode("pwd")).verified(true).build();
        when(userRepo.findByEmail("u@u.com")).thenReturn(Optional.of(ent));
        when(jwtUtil.generateToken(ent)).thenReturn("tok");

        var res = service.login(dto);
        assertThat(res.getToken()).isEqualTo("tok");
    }

    @Test
    void login_unverified_throws() {
        LoginDTO dto = new LoginDTO(); dto.setEmail("u"); dto.setPassword("p");
        UserEntity ent = UserEntity.builder().email("u").password(encoder.encode("p")).verified(false).build();
        when(userRepo.findByEmail("u")).thenReturn(Optional.of(ent));
        assertThrows(IllegalArgumentException.class, () -> service.login(dto));
    }

    @Test
    void login_badPassword_throws() {
        LoginDTO dto = new LoginDTO(); dto.setEmail("u"); dto.setPassword("wrong");
        UserEntity ent = UserEntity.builder().email("u").password(encoder.encode("right")).verified(true).build();
        when(userRepo.findByEmail("u")).thenReturn(Optional.of(ent));
        assertThrows(IllegalArgumentException.class, () -> service.login(dto));
    }
}