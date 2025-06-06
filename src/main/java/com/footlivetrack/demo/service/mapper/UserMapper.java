package com.footlivetrack.demo.service.mapper;

import com.footlivetrack.demo.domain.Role;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.ProfileResponseDTO;
import com.footlivetrack.demo.dto.UserResponseDTO;
import com.footlivetrack.demo.dto.UserRequestDTO;
import com.footlivetrack.demo.entity.RoleEntity;
import com.footlivetrack.demo.entity.UserEntity;

public class UserMapper {
    
    public static ProfileResponseDTO toProfileResponseDTO(User domain) {
        if (domain == null) return null;
        return ProfileResponseDTO.builder()
                .id(domain.getId())
                .names(domain.getNames())
                .username(domain.getEmail()) // Using email as username
                .email(domain.getEmail())
                .hashedPassword(domain.getPassword()) // This is already hashed in the database
                .registrationDate(domain.getRegistrationDate())
                .verified(domain.getVerified())
                .role(domain.getRole())
                .balance(domain.getBalance())
                .birthDate(domain.getBirthDate())
                .country(domain.getCountry())
                .city(domain.getCity())
                .phoneCountryCode(domain.getPhoneCountryCode())
                .phoneNumber(domain.getPhoneNumber())
                .addressLine1(domain.getAddressLine1())
                .addressLine2(domain.getAddressLine2())
                .zipCode(domain.getZipCode())
                .addressVerified(domain.getAddressVerified())
                .identityDocumentType(domain.getIdentityDocumentType())
                .identityDocumentNumber(domain.getIdentityDocumentNumber())
                .build();
    }

    public static User toDomain(UserEntity entity) {
        if (entity == null) return null;
        return User.builder()
                .id(entity.getId())
                .names(entity.getNames())
                .email(entity.getEmail())
                .verified(entity.getVerified())
                .verificationToken(entity.getVerificationToken())
                .resetToken(entity.getResetToken())
                .password(entity.getPassword())
                .balance(entity.getBalance())
                .registrationDate(entity.getRegistrationDate())
                .role(toRole(entity.getRole()))
                .birthDate(entity.getBirthDate())
                .country(entity.getCountry())
                .city(entity.getCity())
                .phoneCountryCode(entity.getPhoneCountryCode())
                .phoneNumber(entity.getPhoneNumber())
                .addressLine1(entity.getAddressLine1())
                .addressLine2(entity.getAddressLine2())
                .zipCode(entity.getZipCode())
                .addressVerified(entity.getAddressVerified())
                .identityDocumentType(entity.getIdentityDocumentType())
                .identityDocumentNumber(entity.getIdentityDocumentNumber())
                .identityDocumentImagePath(entity.getIdentityDocumentImagePath())
                .build();
    }

    public static UserEntity toEntity(User domain) {
        if (domain == null) return null;
        
        // Get firstName and lastName from the names list for backward compatibility
        String firstName = domain.getFirstName();
        String lastName = domain.getLastName();
        
        UserEntity entity = UserEntity.builder()
                .id(domain.getId())
                .names(domain.getNames())
                .email(domain.getEmail())
                .password(domain.getPassword())
                .verified(domain.getVerified())
                .verificationToken(domain.getVerificationToken())
                .resetToken(domain.getResetToken())
                .balance(domain.getBalance())
                .registrationDate(domain.getRegistrationDate())
                .role(toRoleEntity(domain.getRole()))
                .birthDate(domain.getBirthDate())
                .country(domain.getCountry())
                .city(domain.getCity())
                .phoneCountryCode(domain.getPhoneCountryCode())
                .phoneNumber(domain.getPhoneNumber())
                .addressLine1(domain.getAddressLine1())
                .addressLine2(domain.getAddressLine2())
                .zipCode(domain.getZipCode())
                .addressVerified(domain.getAddressVerified())
                .identityDocumentType(domain.getIdentityDocumentType())
                .identityDocumentNumber(domain.getIdentityDocumentNumber())
                .identityDocumentImagePath(domain.getIdentityDocumentImagePath())
                .firstName(firstName)  // Set firstName explicitly
                .lastName(lastName)   // Set lastName explicitly
                .build();
        
        return entity;
    }

    public static UserResponseDTO toResponseDTO(User domain) {
        if (domain == null) return null;
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(domain.getId());
        dto.setNames(domain.getNames());
        dto.setEmail(domain.getEmail());
        dto.setVerified(domain.getVerified());
        dto.setRole(domain.getRole());
        dto.setBalance(domain.getBalance());
        dto.setBirthDate(domain.getBirthDate());
        dto.setCountry(domain.getCountry());
        dto.setCity(domain.getCity());
        dto.setPhoneCountryCode(domain.getPhoneCountryCode());
        dto.setPhoneNumber(domain.getPhoneNumber());
        dto.setAddressLine1(domain.getAddressLine1());
        dto.setAddressLine2(domain.getAddressLine2());
        dto.setZipCode(domain.getZipCode());
        dto.setAddressVerified(domain.getAddressVerified());
        dto.setIdentityDocumentType(domain.getIdentityDocumentType());
        dto.setIdentityDocumentNumber(domain.getIdentityDocumentNumber());
        return dto;
    }

    public static User toDomain(UserRequestDTO dto) {
        if (dto == null) return null;
        return User.builder()
                .names(dto.getNames())
                .email(dto.getEmail())
                .password(dto.getPassword())
                .verified(false)
                .balance(0.0)
                .role(Role.BETTER)
                .birthDate(dto.getBirthDate())
                .country(dto.getCountry())
                .city(dto.getCity())
                .phoneCountryCode(dto.getPhoneCountryCode())
                .phoneNumber(dto.getPhoneNumber())
                .addressLine1(dto.getAddressLine1())
                .addressLine2(dto.getAddressLine2())
                .zipCode(dto.getZipCode())
                .addressVerified(false)
                .identityDocumentType(dto.getIdentityDocumentType())
                .identityDocumentNumber(dto.getIdentityDocumentNumber())
                // Store the image path, not the base64 image itself
                .identityDocumentImagePath(null) // This will be set by a file service
                .build();
    }

    public static UserRequestDTO toRequestDTO(User domain) {
        if (domain == null) return null;
        UserRequestDTO dto = new UserRequestDTO();
        dto.setNames(domain.getNames());
        dto.setEmail(domain.getEmail());
        dto.setPassword(domain.getPassword());
        dto.setBirthDate(domain.getBirthDate());
        dto.setCountry(domain.getCountry());
        dto.setCity(domain.getCity());
        dto.setPhoneCountryCode(domain.getPhoneCountryCode());
        dto.setPhoneNumber(domain.getPhoneNumber());
        dto.setAddressLine1(domain.getAddressLine1());
        dto.setAddressLine2(domain.getAddressLine2());
        dto.setZipCode(domain.getZipCode());
        dto.setIdentityDocumentType(domain.getIdentityDocumentType());
        dto.setIdentityDocumentNumber(domain.getIdentityDocumentNumber());
        // Don't include the identity document image in the response
        return dto;
    }

    private static RoleEntity toRoleEntity(Role role) {
        if (role == null) return null;
        return switch (role) {
            case ADMIN -> RoleEntity.ADMIN;
            case BETTER -> RoleEntity.BETTER;
        };
    }

    private static Role toRole(RoleEntity roleEntity) {
        if (roleEntity == null) return null;
        return switch (roleEntity) {
            case ADMIN -> Role.ADMIN;
            case BETTER -> Role.BETTER;
        };
    }
}
