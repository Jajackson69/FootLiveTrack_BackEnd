package com.footlivetrack.demo.dto;

import com.footlivetrack.demo.domain.Role;
import com.footlivetrack.demo.entity.IdentityDocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileResponseDTO {
    private Long id;
    
    // Basic information
    private List<String> names;
    private String username;
    private String email;
    private String hashedPassword;
    private Date registrationDate;
    private Boolean verified;
    private Role role;
    private double balance;
    
    // Personal information
    private LocalDate birthDate;
    private String country;
    private String city;
    
    // Contact information
    private String phoneCountryCode;
    private String phoneNumber;
    
    // Address information
    private String addressLine1;
    private String addressLine2;
    private String zipCode;
    private Boolean addressVerified;
    
    // Identity document
    private IdentityDocumentType identityDocumentType;
    private String identityDocumentNumber;
    
    // Helper methods for backward compatibility
    public String getFirstName() {
        if (names == null || names.isEmpty()) {
            return null;
        }
        return names.get(0);
    }
    
    public String getLastName() {
        if (names == null || names.size() < 2) {
            return null;
        }
        return names.get(names.size() - 1);
    }
}
