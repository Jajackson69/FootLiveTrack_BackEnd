package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.dto.UserDTO;
import com.footlivetrack.demo.service.interfaces.MailService;
import com.footlivetrack.demo.service.interfaces.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final AuthenticationService authenticationService;
    private final MailService mailService;

    @Autowired
    public UserController(AuthenticationService authenticationService, MailService mailService) {
        this.authenticationService = authenticationService;
        this.mailService = mailService;
    }

    // Endpoint to register
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody UserDTO userDTO) {
        try {
            authenticationService.registerUser(userDTO.getFirstName(), userDTO.getLastName(), userDTO.getEmail(), userDTO.getPassword());

            return ResponseEntity.ok("User registered successfully. Please check your email for verification.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Registration failed: " + e.getMessage());
        }
    }

    // Endpoint for login
    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@Valid @RequestBody UserDTO userDTO) {
        try {
            authenticationService.login(userDTO.getEmail(), userDTO.getPassword());
            return ResponseEntity.ok("User logged in successfully.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Login failed: " + e.getMessage());
        }
    }

    // Endpoint to verify user
    @GetMapping("/verify/{token}")
    public ResponseEntity<String> verifyUser(@PathVariable String token) {
        try {
            // Verify user based on token
            authenticationService.verifyUser(token);
            return ResponseEntity.ok("User verified successfully.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Verification failed: " + e.getMessage());
        }
    }
}