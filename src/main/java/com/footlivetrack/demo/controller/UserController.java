package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.dto.LoginDTO;
import com.footlivetrack.demo.dto.TokenResponseDTO;
import com.footlivetrack.demo.dto.UserDTO;
import com.footlivetrack.demo.dto.UserResponseDTO;
import com.footlivetrack.demo.entity.User;
import com.footlivetrack.demo.service.interfaces.MailService;
import com.footlivetrack.demo.service.interfaces.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
    public ResponseEntity<TokenResponseDTO> loginUser(@Valid @RequestBody LoginDTO loginDTO) {
        System.out.println("Login attempt with email: " + loginDTO.getEmail());  // logs for debugging

        try {
            String jwt = authenticationService.login(loginDTO.getEmail(), loginDTO.getPassword());
            System.out.println("Login successful, JWT Token generated: " + jwt);  // Log successful login
            return ResponseEntity.ok(new TokenResponseDTO(jwt));
        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());  // Log exception in case of failure
            e.printStackTrace(); // Affiche la stack trace complète
            return ResponseEntity.status(500).body(new TokenResponseDTO("Error: " + e.getMessage()));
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

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getCurrentUser(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        UserResponseDTO responseDTO = convertToResponseDTO(user);
        return ResponseEntity.ok(responseDTO);
    }

    private UserResponseDTO convertToResponseDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setVerified(user.isVerified());
        dto.setRole(user.getRole());
        dto.setBalance(user.getBalance());
        return dto;
    }


}