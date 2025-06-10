package com.footlivetrack.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.footlivetrack.demo.configuration.CustomUserDetails;
import com.footlivetrack.demo.configuration.RoleToAuthorityConverter;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.UserRequestDTO;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.entity.RoleEntity;
import com.footlivetrack.demo.service.interfaces.AuthenticationService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import com.footlivetrack.demo.configuration.JwtAuthenticationFilter;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class UserControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper mapper;
    @MockitoBean
    private AuthenticationService authService;
    
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void register_Success() throws Exception {
        UserRequestDTO req = new UserRequestDTO();
        req.setEmail("john@example.com");
        req.setPassword("Password123!");
        req.setNames(List.of("John", "Doe"));

        User registeredUser = User.builder()
                .email("john@example.com")
                .build();

        when(authService.registerUser(any())).thenReturn(registeredUser);

        mvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("User registered successfully with email: john@example.com")));
    }

    @Test
    void register_Failure() throws Exception {
        UserRequestDTO req = new UserRequestDTO();
        req.setEmail("bad");
        req.setPassword("123");
        req.setNames(List.of("J", "D"));

        mvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_Success() throws Exception {
        String email = "john@example.com";
        String password = "Password123!";
        String token = "jwt-token";
        
        when(authService.login(email, password)).thenReturn(token);

        mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(token));
    }

    @Test
    void login_Unauthorized() throws Exception {
        String email = "john@example.com";
        String password = "wrong";

        when(authService.login(email, password))
                .thenThrow(new IllegalArgumentException("Invalid credentials"));

        mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }

    @Test
    void verify_Success() throws Exception {
        mvc.perform(get("/users/verify/abc123"))
                .andExpect(status().isOk())
                .andExpect(content().string("User verified successfully."));
    }

    @Test
    void verify_Failure() throws Exception {
        doThrow(new IllegalArgumentException("Invalid token"))
                .when(authService).verifyUser("bad");

        mvc.perform(get("/users/verify/bad"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Verification failed")));
    }

    @Test
    void me_ReturnsUser() throws Exception {
        UserEntity userEntity = UserEntity.builder()
            .id(5L)
            .email("john@e.com")
            .password("$2a$10$someEncodedPassword1234567890123456789012345678901234567890123456")
            .role(RoleEntity.BETTER)
            .verified(true)
            .names(new java.util.ArrayList<>(List.of("John", "Doe")))
            .balance(0.0)
            .registrationDate(new java.util.Date())
            .addressVerified(false)
            .build();
        
        CustomUserDetails userDetails = new CustomUserDetails(userEntity, new RoleToAuthorityConverter());
        
        Authentication auth = Mockito.mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(userDetails);
        when(auth.isAuthenticated()).thenReturn(true);

        mvc.perform(get("/users/me")
                .principal(auth)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("john@e.com"));
    }
}
