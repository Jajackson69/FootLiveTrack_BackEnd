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
    private Double balance;
    private LocalDate registrationDate;
    private String role;
    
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
