package com.footlivetrack.demo.service.mapper;

import com.footlivetrack.demo.dto.UserProfileDto;
import com.footlivetrack.demo.entity.UserEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Component
public class UserProfileMapper {
    
    public UserProfileDto toDto(UserEntity user) {
        if (user == null) {
            return null;
        }
        
        return UserProfileDto.builder()
                .names(user.getNames())
                .email(user.getEmail())
                .birthDate(user.getBirthDate())
                .country(user.getCountry())
                .city(user.getCity())
                .phoneCountryCode(user.getPhoneCountryCode())
                .phoneNumber(user.getPhoneNumber())
                .addressLine1(user.getAddressLine1())
                .addressLine2(user.getAddressLine2())
                .zipCode(user.getZipCode())
                .balance(user.getBalance())
                .registrationDate(convertToLocalDate(user.getRegistrationDate()))
                .role(user.getRole() != null ? user.getRole().name() : "USER")
                .build();
    }
    
    private LocalDate convertToLocalDate(Date dateToConvert) {
        if (dateToConvert == null) {
            return null;
        }
        return dateToConvert.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }
}
