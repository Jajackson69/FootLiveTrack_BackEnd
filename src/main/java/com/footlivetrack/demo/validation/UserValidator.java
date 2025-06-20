package com.footlivetrack.demo.validation;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.entity.IdentityDocumentTypeEntity;
import com.footlivetrack.demo.exception.ValidationException;
import com.footlivetrack.demo.repository.interfaces.UserPersistenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class UserValidator {
    private final UserPersistenceRepository userRepository;
    
    // Email regex pattern - basic validation
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    
    // Phone number regex pattern - digits only, 6-15 digits
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^[0-9]{6,15}$");
    
    // Phone country code regex pattern - + followed by 1-4 digits
    private static final Pattern PHONE_COUNTRY_CODE_PATTERN = 
        Pattern.compile("^\\+[0-9]{1,4}$");
    
    // Password regex pattern - at least one digit, one lowercase, one uppercase, one special character, no whitespace
    private static final Pattern PASSWORD_PATTERN = 
        Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$");
    
    // We're keeping validation simple for now, just checking length
    
    public void validateNewUser(User user) {
        validateNames(user.getNames());
        validateEmail(user.getEmail());
        validatePassword(user.getPassword());
        checkEmailAvailability(user.getEmail());
        
        // Validate personal information
        if (user.getBirthDate() != null) {
            validateBirthDate(user.getBirthDate());
        }
        
        if (user.getCountry() != null) {
            validateCountry(user.getCountry());
        }
        
        if (user.getCity() != null) {
            validateCity(user.getCity());
        }
        
        // Validate contact information
        if (user.getPhoneCountryCode() != null) {
            validatePhoneCountryCode(user.getPhoneCountryCode());
        }
        
        if (user.getPhoneNumber() != null) {
            validatePhoneNumber(user.getPhoneNumber());
        }
        
        // Validate address information
        if (user.getAddressLine1() != null) {
            validateAddressLine1(user.getAddressLine1());
        }
        
        if (user.getZipCode() != null) {
            validateZipCode(user.getZipCode());
        }
        
        // Validate identity document
        if (user.getIdentityDocumentType() != null) {
            validateIdentityDocumentType(user.getIdentityDocumentType());
        }
        
        if (user.getIdentityDocumentNumber() != null) {
            validateIdentityDocumentNumber(user.getIdentityDocumentNumber());
        }
    }
    
    public void validateNames(List<String> names) {
        if (names == null || names.isEmpty()) {
            throw new ValidationException("At least one name is required");
        }
        
        if (names.size() > 5) {
            throw new ValidationException("Maximum 5 names are allowed");
        }
        
        for (String name : names) {
            validateName(name, "Name");
        }
    }
    
    public void validateName(String name, String fieldName) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required");
        }
        
        if (name.trim().length() < 2) {
            throw new ValidationException(fieldName + " must be at least 2 characters long");
        }
    }
    
    public void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email is required");
        }
        
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Invalid email format");
        }
    }
    
    public void validateBirthDate(LocalDate birthDate) {
        if (birthDate == null) {
            throw new ValidationException("Birth date is required");
        }
        
        if (birthDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Birth date must be in the past");
        }
    }
    
    public void validateCountry(String country) {
        if (country == null || country.trim().isEmpty()) {
            throw new ValidationException("Country is required");
        }
    }
    
    public void validateCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new ValidationException("City is required");
        }
    }
    
    public void validatePhoneCountryCode(String phoneCountryCode) {
        if (phoneCountryCode == null || phoneCountryCode.trim().isEmpty()) {
            throw new ValidationException("Phone country code is required");
        }
        
        if (!PHONE_COUNTRY_CODE_PATTERN.matcher(phoneCountryCode).matches()) {
            throw new ValidationException("Phone country code must start with + followed by 1-4 digits");
        }
    }
    
    public void validatePhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new ValidationException("Phone number is required");
        }
        
        if (!PHONE_PATTERN.matcher(phoneNumber).matches()) {
            throw new ValidationException("Phone number must be between 6 and 15 digits");
        }
    }
    
    public void validateAddressLine1(String addressLine1) {
        if (addressLine1 == null || addressLine1.trim().isEmpty()) {
            throw new ValidationException("Address line 1 is required");
        }
        
        if (addressLine1.trim().length() < 5) {
            throw new ValidationException("Address line 1 must be at least 5 characters long");
        }
    }
    
    public void validateZipCode(String zipCode) {
        if (zipCode == null || zipCode.trim().isEmpty()) {
            throw new ValidationException("ZIP code is required");
        }
    }
    
    public void validateIdentityDocumentType(com.footlivetrack.demo.domain.IdentityDocumentType identityDocumentType) {
        if (identityDocumentType == null) {
            throw new ValidationException("Identity document type is required");
        }
    }
    
    public void validateIdentityDocumentNumber(String identityDocumentNumber) {
        if (identityDocumentNumber == null || identityDocumentNumber.trim().isEmpty()) {
            throw new ValidationException("Identity document number is required");
        }
        
        if (identityDocumentNumber.trim().length() < 3) {
            throw new ValidationException("Identity document number must be at least 3 characters long");
        }
    }
    
    public void validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Password is required");
        }
        
        if (password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters long");
        }
        
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            throw new ValidationException("Password must contain at least one digit, one lowercase letter, " + 
                    "one uppercase letter, one special character, and no whitespace");
        }
    }
    
    public void checkEmailAvailability(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new ValidationException("Email is already registered");
        }
    }
}
