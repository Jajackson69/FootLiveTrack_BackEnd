package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.dto.LoginDTO;
import com.footlivetrack.demo.dto.UserRequestDTO;
import com.footlivetrack.demo.service.interfaces.AuthenticationService;
import com.footlivetrack.demo.service.interfaces.MailService;
import com.footlivetrack.demo.dto.TokenResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class UserControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private MailService mailService;

    @InjectMocks
    private UserController userController;

    private UserRequestDTO userDTO;
    private LoginDTO loginDTO;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        userDTO = new UserRequestDTO();
        userDTO.setFirstName("John");
        userDTO.setLastName("Doe");
        userDTO.setEmail("john.doooooe@example.com");
        userDTO.setPassword("securePass123");

        loginDTO = new LoginDTO();
        loginDTO.setEmail("john.doooooe@example.com");
        loginDTO.setPassword("securePass123");
    }

    @Test
    public void testRegisterUser_Success() throws Exception {
        ResponseEntity<String> response = userController.registerUser(userDTO);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("User registered successfully. Please check your email for verification.", response.getBody());
        verify(authenticationService, times(1)).registerUser("John", "Doe", "john.doooooe@example.com", "securePass123");
    }

    @Test
    public void testRegisterUser_Failure_EmailTaken() throws Exception {
        doThrow(new IllegalArgumentException("Email is already taken."))
                .when(authenticationService)
                .registerUser(anyString(), anyString(), anyString(), anyString());

        ResponseEntity<String> response = userController.registerUser(userDTO);
        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Registration failed: Email is already taken.", response.getBody());
    }

    @Test
    public void testLoginUser_Success() {
        when(authenticationService.login(loginDTO.getEmail(), loginDTO.getPassword())).thenReturn("token");

        ResponseEntity<TokenResponseDTO> response = userController.loginUser(loginDTO);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("token", response.getBody().getToken());
        verify(authenticationService, times(1)).login(loginDTO.getEmail(), loginDTO.getPassword());
    }

    @Test
    public void testLoginUser_Failure_InvalidCredentials() {
        doThrow(new IllegalArgumentException("Invalid email or password."))
                .when(authenticationService)
                .login(anyString(), anyString());

        ResponseEntity<TokenResponseDTO> response = userController.loginUser(loginDTO);

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Error: Invalid email or password.", response.getBody().getToken());
    }

    @Test
    public void testVerifyUser_Success() {
        ResponseEntity<String> response = userController.verifyUser("valid-token");
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("User verified successfully.", response.getBody());
        verify(authenticationService, times(1)).verifyUser("valid-token");
    }

    @Test
    public void testVerifyUser_Failure_InvalidToken() {
        doThrow(new IllegalArgumentException("Invalid verification token."))
                .when(authenticationService)
                .verifyUser("invalid-token");

        ResponseEntity<String> response = userController.verifyUser("invalid-token");
        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Verification failed: Invalid verification token.", response.getBody());
    }
}
