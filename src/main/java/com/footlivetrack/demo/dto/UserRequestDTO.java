package com.footlivetrack.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.List;

import com.footlivetrack.demo.dto.RoleDTO;

@Data
public class UserRequestDTO {

    @Size(min = 1, max = 5, message = "Between 1 and 5 names are required")
    private List<@NotEmpty @Size(min = 2, message = "Each name must be at least 2 characters long") String> names;
    
    @NotEmpty(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;
    
    @NotEmpty(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$", 
             message = "Password must contain at least one digit, one lowercase letter, one uppercase letter, " + 
                      "one special character, and no whitespace")
    private String password;


    @Past(message = "Birth date must be in the past")
    private LocalDate birthDate;
    
    @NotEmpty(message = "Country is required")
    private String country;
    
    @NotEmpty(message = "City is required")
    private String city;
    
    @NotEmpty(message = "Phone country code is required")
    @Pattern(regexp = "^\\+[0-9]{1,4}$", message = "Phone country code must start with + followed by 1-4 digits")
    private String phoneCountryCode;
    
    @NotEmpty(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{6,15}$", message = "Phone number must be between 6 and 15 digits")
    private String phoneNumber;
    
    @NotEmpty(message = "Address line 1 is required")
    private String addressLine1;
    
    private String addressLine2;
    
    @NotEmpty(message = "ZIP code is required")
    private String zipCode;
    
    private IdentityDocumentTypeDTO identityDocumentType;
    
    private String identityDocumentNumber;
    
    // Base64 encoded image string for the identity document
    private String identityDocumentImage;
    
    private RoleDTO role;
    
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
    
    public void setFirstName(String firstName) {
        // This is for backward compatibility
        // It will be ignored if names is already set
    }
    
    public void setLastName(String lastName) {
        // This is for backward compatibility
        // It will be ignored if names is already set
    }
}
