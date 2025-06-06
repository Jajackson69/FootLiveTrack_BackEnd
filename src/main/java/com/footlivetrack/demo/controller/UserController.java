package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.configuration.CustomUserDetails;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.LoginDTO;
import com.footlivetrack.demo.dto.TokenResponseDTO;
import com.footlivetrack.demo.dto.UserRequestDTO;
import com.footlivetrack.demo.dto.UserResponseDTO;
import com.footlivetrack.demo.dto.UserProfileDto;
import com.footlivetrack.demo.service.mapper.UserProfileMapper;
import com.footlivetrack.demo.exception.ErrorResponse;
import com.footlivetrack.demo.exception.FileStorageException;
import com.footlivetrack.demo.exception.ValidationException;
import com.footlivetrack.demo.service.interfaces.AuthenticationService;
import com.footlivetrack.demo.service.interfaces.FileService;
import com.footlivetrack.demo.service.mapper.UserMapper;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final AuthenticationService authService;
    private final FileService fileService;
    private final UserProfileMapper userProfileMapper;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserRequestDTO dto) {
        try {
            // Convert DTO to domain model
            User domainUser = UserMapper.toDomain(dto);
            
            // Process identity document image if provided
            if (dto.getIdentityDocumentImage() != null && !dto.getIdentityDocumentImage().isEmpty()) {
                try {
                    // Validate the base64 string format
                    if (!isValidBase64Format(dto.getIdentityDocumentImage())) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), 
                                "Invalid identity document image format. Please provide a valid base64 encoded image."));
                    }
                    
                    // Store the image and get the file path
                    // We're using a placeholder userId (0L) since the user hasn't been created yet
                    // The actual file will be moved to the correct user folder after registration
                    String fileName = "identity_document" + getFileExtensionFromBase64(dto.getIdentityDocumentImage());
                    String filePath = fileService.saveBase64File(
                        dto.getIdentityDocumentImage(), 
                        fileName,
                        0L, // Temporary user ID
                        "identity"
                    );
                    
                    // Update the domain model with the file path
                    domainUser = domainUser.toBuilder()
                        .identityDocumentImagePath(filePath)
                        .build();
                } catch (Exception e) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), 
                            "Failed to process identity document image: " + e.getMessage()));
                }
            }
            
            // Register the user
            User registeredUser = authService.registerUser(domainUser);
            
            // Return a success message with the registered email
            return ResponseEntity.ok("User registered successfully with email: " + registeredUser.getEmail() + ". Please check your email for verification.");
        } catch (ValidationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (FileStorageException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Failed to process identity document: " + e.getMessage()));
        } catch (MessagingException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Failed to send verification email. Please try again later."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO dto) {
        try {
            String jwt = authService.login(dto.getEmail(), dto.getPassword());
            return ResponseEntity.ok(new TokenResponseDTO(jwt));
        } catch (ValidationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse(HttpStatus.UNAUTHORIZED.value(), e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Login failed: " + e.getMessage()));
        }
    }

    @GetMapping("/verify/{token}")
    public ResponseEntity<?> verify(@PathVariable String token) {
        try {
            authService.verifyUser(token);
            return ResponseEntity.ok("User verified successfully.");
        } catch (ValidationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Verification failed: " + e.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        try {
            // Validate authentication object
            if (auth == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse(HttpStatus.UNAUTHORIZED.value(), "Authentication is required"));
            }
            
            // Get user details from authentication with validation
            Object principal = auth.getPrincipal();
            if (!(principal instanceof CustomUserDetails)) {
                System.err.println("Principal is not an instance of CustomUserDetails: " + principal.getClass().getName());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), 
                        "Invalid authentication principal type: " + principal.getClass().getName()));
            }
            
            CustomUserDetails userDetails = (CustomUserDetails) principal;
            
            // Convert entity to domain model with validation
            User domainUser;
            try {
                domainUser = userDetails.toDomain();
                if (domainUser == null) {
                    throw new IllegalStateException("Domain user conversion returned null");
                }
            } catch (Exception e) {
                System.err.println("Error converting to domain user: " + e.getMessage());
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), 
                        "Error in domain conversion: " + e.getMessage()));
            }
            
            // Convert domain model to response DTO with validation
            UserResponseDTO dto;
            try {
                dto = UserMapper.toResponseDTO(domainUser);
                if (dto == null) {
                    throw new IllegalStateException("DTO conversion returned null");
                }
            } catch (Exception e) {
                System.err.println("Error converting to DTO: " + e.getMessage());
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), 
                        "Error in DTO conversion: " + e.getMessage()));
            }
            
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            // Log the full stack trace for debugging
            System.err.println("Error in /users/me endpoint: " + e.getMessage());
            e.printStackTrace();
            
            // Get the root cause for better error reporting
            Throwable rootCause = e;
            while (rootCause.getCause() != null) {
                rootCause = rootCause.getCause();
            }
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), 
                    "Failed to retrieve user information. Root cause: " + rootCause.getMessage()));
        }
    }
    
    /**
     * Récupère les informations de profil de l'utilisateur connecté
     * @param auth L'objet d'authentification Spring Security
     * @return Les informations de profil de l'utilisateur
     */
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication auth) {
        try {
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse(HttpStatus.UNAUTHORIZED.value(), 
                        "Authentification requise"));
            }
            
            Object principal = auth.getPrincipal();
            if (!(principal instanceof CustomUserDetails)) {
                String errorMsg = "Type d'authentification non supporté: " + principal.getClass().getName();
                System.err.println(errorMsg);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), 
                        errorMsg));
            }
            
            CustomUserDetails userDetails = (CustomUserDetails) principal;
            UserProfileDto profileDto = userProfileMapper.toDto(userDetails.getUserEntity());
            
            if (profileDto == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(),
                        "Profil utilisateur non trouvé"));
            }
            
            return ResponseEntity.ok(profileDto);
            
        } catch (Exception e) {
            String errorMsg = "Erreur lors de la récupération du profil: " + e.getMessage();
            System.err.println(errorMsg);
            e.printStackTrace();
            
            Throwable rootCause = e;
            while (rootCause.getCause() != null) {
                rootCause = rootCause.getCause();
            }
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), 
                    "Erreur serveur: " + rootCause.getMessage()));
        }
    }
    

    private String getFileExtensionFromBase64(String base64Image) {
        // Check if the base64 string contains metadata
        if (base64Image.contains("data:") && base64Image.contains(";base64,")) {
            String mimeType = base64Image.split("data:")[1].split(";")[0];
            switch (mimeType) {
                case "image/jpeg":
                    return ".jpg";
                case "image/png":
                    return ".png";
                case "image/gif":
                    return ".gif";
                case "application/pdf":
                    return ".pdf";
                default:
                    return ".jpg"; // Default extension
            }
        }
        // Default to jpg if no metadata is found
        return ".jpg";
    }
    

    private boolean isValidBase64Format(String base64String) {
        // Check if the string is null or empty
        if (base64String == null || base64String.isEmpty()) {
            return false;
        }
        
        // Extract the actual base64 data if it has a data URL prefix
        String base64Data = base64String;
        if (base64String.contains(";base64,")) {
            base64Data = base64String.split(";base64,")[1];
        } else if (base64String.contains(",")) {
            base64Data = base64String.split(",")[1];
        }
        
        // Check if the string contains only valid base64 characters
        // Valid characters are: A-Z, a-z, 0-9, +, /, and = (for padding)
        if (!base64Data.matches("^[A-Za-z0-9+/=]+$")) {
            return false;
        }
        
        // Check if the length is a multiple of 4 (base64 requirement)
        if (base64Data.length() % 4 != 0) {
            return false;
        }
        
        // Try to decode a small portion to validate it's actually decodable
        try {
            // Just try to decode the first few characters to see if it's valid
            // This is more efficient than decoding the entire string
            int sampleSize = Math.min(base64Data.length(), 100);
            String sample = base64Data.substring(0, sampleSize);
            java.util.Base64.getDecoder().decode(sample);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
