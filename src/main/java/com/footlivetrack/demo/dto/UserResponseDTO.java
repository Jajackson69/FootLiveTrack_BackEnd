package com.footlivetrack.demo.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class UserResponseDTO {
    private Long id;
    
    // Basic information
    private List<String> names;
    private String email;
    private Boolean verified;
    private RoleDTO role;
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
    private IdentityDocumentTypeDTO identityDocumentType;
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
