package com.footlivetrack.demo.service.mapper;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.UserRequestDTO;
import com.footlivetrack.demo.dto.UserResponseDTO;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.domain.Role;
import com.footlivetrack.demo.entity.RoleEntity;
import com.footlivetrack.demo.dto.RoleDTO;
import com.footlivetrack.demo.domain.IdentityDocumentType;
import com.footlivetrack.demo.entity.IdentityDocumentTypeEntity;
import com.footlivetrack.demo.dto.IdentityDocumentTypeDTO;

class UserMapperTest {
    
    // Helper methods for Role conversion
    private static Role toRole(RoleEntity roleEntity) {
        if (roleEntity == null) return null;
        return Role.valueOf(roleEntity.name());
    }
    
    private static RoleEntity toRoleEntity(Role role) {
        if (role == null) return null;
        return RoleEntity.valueOf(role.name());
    }

    private static IdentityDocumentType toDomainDocType(IdentityDocumentTypeEntity entityType) {
        if (entityType == null) return null;
        return IdentityDocumentType.valueOf(entityType.name());
    }
    private static IdentityDocumentTypeEntity toEntityDocType(IdentityDocumentType domainType) {
        if (domainType == null) return null;
        return IdentityDocumentTypeEntity.valueOf(domainType.name());
    }
    private static IdentityDocumentType toDomainDocTypeDTO(IdentityDocumentTypeDTO dtoType) {
        if (dtoType == null) return null;
        return IdentityDocumentType.valueOf(dtoType.name());
    }
    private static IdentityDocumentTypeDTO toDtoDocType(IdentityDocumentType domainType) {
        if (domainType == null) return null;
        return IdentityDocumentTypeDTO.valueOf(domainType.name());
    }

    public static User toDomain(UserEntity entity) {
        if (entity == null) return null;

        return User.builder()
                .id(entity.getId())
                .names(entity.getNames())
                .email(entity.getEmail())
                .password(entity.getPassword())
                .verified(entity.getVerified())
                .verificationToken(entity.getVerificationToken())
                .resetToken(entity.getResetToken())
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
                .identityDocumentType(toDomainDocType(entity.getIdentityDocumentTypeEntity()))
                .identityDocumentNumber(entity.getIdentityDocumentNumber())
                .identityDocumentImagePath(entity.getIdentityDocumentImagePath())
                .build();
    }

    public static UserEntity toEntity(User domain) {
        if (domain == null) return null;

        return UserEntity.builder()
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
                .identityDocumentTypeEntity(toEntityDocType(domain.getIdentityDocumentType()))
                .identityDocumentNumber(domain.getIdentityDocumentNumber())
                .identityDocumentImagePath(domain.getIdentityDocumentImagePath())
                .build();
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
                .identityDocumentType(toDomainDocTypeDTO(dto.getIdentityDocumentType()))
                .identityDocumentNumber(dto.getIdentityDocumentNumber())
                .build();
    }

    public static UserResponseDTO toResponseDTO(User domain) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(domain.getId());
        dto.setNames(domain.getNames());
        dto.setEmail(domain.getEmail());
        dto.setVerified(domain.getVerified());
        dto.setRole(domain.getRole() != null ? RoleDTO.valueOf(domain.getRole().name()) : null);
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
        dto.setIdentityDocumentType(domain.getIdentityDocumentType() != null ? toDtoDocType(domain.getIdentityDocumentType()) : null);
        dto.setIdentityDocumentNumber(domain.getIdentityDocumentNumber());
        return dto;
    }
}
