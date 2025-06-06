package com.footlivetrack.demo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Basic information
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_names", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "name")
    private List<String> names = new ArrayList<>(); // Multiple names with a limit of 5 names

    private String email;
    private String password;
    
    // Personal information
    private LocalDate birthDate;
    
    @Column(name = "country")
    private String country;
    
    @Column(name = "city")
    private String city;
    
    // Contact information
    @Column(name = "phone_country_code")
    private String phoneCountryCode;
    
    @Column(name = "phone_number")
    private String phoneNumber;
    
    // Address information
    @Column(name = "address_line1")
    private String addressLine1;
    
    @Column(name = "address_line2")
    private String addressLine2;
    
    @Column(name = "zip_code")
    private String zipCode;
    
    @Column(name = "address_verified")
    private Boolean addressVerified;
    
    // Identity document
    @Column(name = "identity_document_type")
    @Enumerated(EnumType.STRING)
    private IdentityDocumentType identityDocumentType;
    
    @Column(name = "identity_document_number")
    private String identityDocumentNumber;
    
    @Column(name = "identity_document_image_path")
    private String identityDocumentImagePath;
    
    // Account status
    private Boolean verified;
    private String verificationToken;
    private String resetToken;
    
    private double balance;
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date registrationDate;
    
    @Enumerated(EnumType.STRING)
    private RoleEntity role;
    
    // Helper methods
    public String getFullName() {
        if (names == null || names.isEmpty()) {
            return "";
        }
        return String.join(" ", names);
    }
    
    public String getFirstName() {
        if (names == null || names.isEmpty()) {
            return "";
        }
        return names.get(0);
    }
    
    public String getLastName() {
        if (names == null || names.size() < 2) {
            return "";
        }
        return names.get(names.size() - 1);
    }
    
    // Add database columns for backward compatibility
    @Column(name = "first_name")
    private String firstName;
    
    @Column(name = "last_name")
    private String lastName;
    
    // Setter methods to maintain backward compatibility
    public void setFirstName(String firstName) {
        this.firstName = firstName;
        
        // Also update the names list for consistency
        if (names == null) {
            names = new java.util.ArrayList<>();
        }
        
        if (names.isEmpty()) {
            names.add(firstName);
        } else {
            names.set(0, firstName);
        }
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
        
        // Also update the names list for consistency
        if (names == null) {
            names = new java.util.ArrayList<>();
            names.add(""); // Add empty first name
            names.add(lastName);
        } else if (names.size() == 1) {
            names.add(lastName);
        } else {
            names.set(names.size() - 1, lastName);
        }
    }
}
