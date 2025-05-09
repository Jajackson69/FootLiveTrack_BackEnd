package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.LoginDTO;
import com.footlivetrack.demo.dto.TokenResponseDTO;
import com.footlivetrack.demo.dto.UserRequestDTO;
import com.footlivetrack.demo.dto.UserResponseDTO;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.service.interfaces.AuthenticationService;
import com.footlivetrack.demo.service.mapper.UserMapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/users")
public class UserController {

    private final AuthenticationService authService;
    @Autowired
    public UserController(AuthenticationService authService) { this.authService = authService; }

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody UserRequestDTO dto) {
        try {
            User domainUser = UserMapper.toDomain(dto);
            User registered = authService.registerUser(domainUser);
            return ResponseEntity.ok("User registered successfully. Please check your email for verification.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Registration failed: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody LoginDTO dto) {
        try {
            String jwt = authService.login(dto.getEmail(), dto.getPassword());
            return ResponseEntity.ok(new TokenResponseDTO(jwt));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).body(new TokenResponseDTO("Error: " + e.getMessage()));
        }
    }


    @GetMapping("/verify/{token}")
    public ResponseEntity<String> verify(@PathVariable String token) {
        try {
            authService.verifyUser(token);
            return ResponseEntity.ok("User verified successfully.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Verification failed: " + e.getMessage());
        }
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> me(Authentication auth) {
        UserEntity entity = (UserEntity) auth.getPrincipal();
        User domain = UserMapper.toDomain(entity);
        return ResponseEntity.ok(UserMapper.toDTO(domain));
    }
}
