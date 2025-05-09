package com.footlivetrack.demo.service.mapper;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.UserResponseDTO;
import com.footlivetrack.demo.dto.UserRequestDTO;
import com.footlivetrack.demo.entity.UserEntity;

public class UserMapper {

    public static User toDomain(UserEntity entity) {
        if (entity == null) return null;
        return User.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .verified(entity.isVerified())
                .verificationToken(entity.getVerificationToken())
                .resetToken(entity.getResetToken())
                .password(entity.getPassword())
                .balance(entity.getBalance())
                .registrationDate(entity.getRegistrationDate())
                .role(entity.getRole())
                .build();
    }

    public static UserEntity toEntity(User domain) {
        if (domain == null) return null;
        return UserEntity.builder()
                .id(domain.getId())
                .firstName(domain.getFirstName())
                .lastName(domain.getLastName())
                .email(domain.getEmail())
                .password(domain.getPassword())
                .verified(domain.isVerified())
                .verificationToken(domain.getVerificationToken())
                .resetToken(domain.getResetToken())
                .balance(domain.getBalance())
                .registrationDate(domain.getRegistrationDate())
                .role(domain.getRole())
                .build();
    }

    public static UserResponseDTO toDTO(User domain) {
        if (domain == null) return null;
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(domain.getId());
        dto.setFirstName(domain.getFirstName());
        dto.setLastName(domain.getLastName());
        dto.setEmail(domain.getEmail());
        dto.setVerified(domain.isVerified());
        dto.setRole(domain.getRole());
        dto.setBalance(domain.getBalance());
        return dto;
    }

    public static User toDomain(UserRequestDTO dto) {
        if (dto == null) return null;
        return User.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .password(dto.getPassword()) // hashed in service
                .verified(false)
                .balance(0.0)
                .role(com.footlivetrack.demo.domain.Role.BETTER)
                .build();
    }

    public static UserRequestDTO toRequestDTO(User domain) {
        if (domain == null) return null;
        UserRequestDTO dto = new UserRequestDTO();
        dto.setFirstName(domain.getFirstName());
        dto.setLastName(domain.getLastName());
        dto.setEmail(domain.getEmail());
        dto.setPassword(domain.getPassword()); // probably hashed
        return dto;
    }
}
