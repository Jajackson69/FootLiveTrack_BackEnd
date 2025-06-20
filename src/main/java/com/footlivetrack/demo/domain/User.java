package com.footlivetrack.demo.domain;

import com.footlivetrack.demo.entity.IdentityDocumentTypeEntity;
import lombok.Builder;
import lombok.Getter;
import lombok.With;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Getter
@Builder(toBuilder = true)
public class User {
    private final Long id;
    
    // Basic information
    private final List<String> names;
    private final String email;
    @With
    private final Boolean verified;
    @With private final String verificationToken;
    private final String resetToken;
    private final String password;
    private final double balance;
    private final Date registrationDate;
    private final Role role;
    
    // Personal information
    private final LocalDate birthDate;
    private final String country;
    private final String city;
    
    // Contact information
    private final String phoneCountryCode;
    private final String phoneNumber;
    
    // Address information
    private final String addressLine1;
    private final String addressLine2;
    private final String zipCode;
    private final Boolean addressVerified;
    
    // Identity document
    private final IdentityDocumentType identityDocumentType;
    private final String identityDocumentNumber;
    private final String identityDocumentImagePath;

    public User verify() {
        if (verified != null && verified) throw new IllegalStateException("Already verified");
        return this.toBuilder()
                .verified(true)
                .verificationToken(null)
                .build();
    }

    public boolean canLogin() {
        return verified != null && verified;
    }

    public User addFunds(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        return this.toBuilder()
                .balance(this.balance + amount)
                .build();
    }

    public User withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (amount > this.balance) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        return this.toBuilder()
                .balance(this.balance - amount)
                .build();
    }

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

    public String getFullName() {
        if (names == null || names.isEmpty()) {
            return "";
        }
        return String.join(" ", names);
    }
}
