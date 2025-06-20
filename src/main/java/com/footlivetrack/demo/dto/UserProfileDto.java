package com.footlivetrack.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {
    private List<String> names;
    private String email;
    private LocalDate birthDate;
    private String country;
    private String city;
    private String phoneCountryCode;
    private String phoneNumber;
    private String addressLine1;
    private String addressLine2;
    private String zipCode;
    private String balance;
    private LocalDate registrationDate;
    private String role;
    
    public UserProfileDto(List<String> names, String email, LocalDate birthDate, String country, String city, String phoneCountryCode, String phoneNumber, String addressLine1, String addressLine2, String zipCode, Double balance, LocalDate registrationDate, String role) {
        this.names = names;
        this.email = email;
        this.birthDate = birthDate;
        this.country = country;
        this.city = city;
        this.phoneCountryCode = phoneCountryCode;
        this.phoneNumber = phoneNumber;
        this.addressLine1 = addressLine1;
        this.addressLine2 = addressLine2;
        this.zipCode = zipCode;
        this.balance = String.format("%.2f", balance != null ? balance : 0.0);
        this.registrationDate = registrationDate;
        this.role = role;
    }
    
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
}
