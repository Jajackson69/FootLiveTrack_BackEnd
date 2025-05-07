// src/test/java/com/footlivetrack/demo/controller/UserControllerTest.java
package com.footlivetrack.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.domain.Role;
import com.footlivetrack.demo.dto.LoginDTO;
import com.footlivetrack.demo.dto.TokenResponseDTO;
import com.footlivetrack.demo.dto.UserRequestDTO;
import com.footlivetrack.demo.dto.UserResponseDTO;
import com.footlivetrack.demo.service.interfaces.AuthenticationService;
import com.footlivetrack.demo.service.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper mapper;
    @MockitoBean
    private AuthenticationService authService;

    @Test
    void register_Success() throws Exception {
        UserRequestDTO req = new UserRequestDTO();
        req.setFirstName("John");
        req.setLastName("Doe");
        req.setEmail("john@example.com");
        req.setPassword("password");

        when(authService.registerUser(any())).thenReturn(null);

        mvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("User registered successfully")));
    }

    @Test
    void register_Failure() throws Exception {
        UserRequestDTO req = new UserRequestDTO();
        req.setFirstName("J");
        req.setLastName("D");
        req.setEmail("bad");
        req.setPassword("123");

        mvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_Success() throws Exception {
        LoginDTO dto = new LoginDTO();
        dto.setEmail("john@example.com");
        dto.setPassword("pass");
        TokenResponseDTO token = new TokenResponseDTO("jwt-token");

        when(authService.login(any())).thenReturn(token);

        mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"));
    }

    @Test
    void login_Unauthorized() throws Exception {
        LoginDTO dto = new LoginDTO();
        dto.setEmail("john@example.com");
        dto.setPassword("wrong");

        when(authService.login(any()))
                .thenThrow(new IllegalArgumentException("Invalid credentials"));

        mvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.token").value(org.hamcrest.Matchers.containsString("Error:")));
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
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(5L);
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmail("john@e.com");
        dto.setVerified(true);

        // simulate principal
        Authentication auth = Mockito.mock(Authentication.class);
        Mockito.when(auth.getPrincipal())
                .thenReturn(UserMapper.toEntity(
                        User.builder()
                                .id(5L)
                                .firstName("John")
                                .lastName("Doe")
                                .email("john@e.com")
                                .verified(true)
                                .role(Role.BETTER)
                                .balance(0)
                                .registrationDate(new Date())
                                .build()
                ));

        mvc.perform(get("/users/me").principal(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));
    }
}
