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
        return new UserProfileDto(
            user.getNames(),
            user.getEmail(),
            user.getBirthDate(),
            user.getCountry(),
            user.getCity(),
            user.getPhoneCountryCode(),
            user.getPhoneNumber(),
            user.getAddressLine1(),
            user.getAddressLine2(),
            user.getZipCode(),
            user.getBalance(),
            convertToLocalDate(user.getRegistrationDate()),
            user.getRole() != null ? user.getRole().name() : "USER"
        );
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
