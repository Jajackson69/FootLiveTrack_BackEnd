package com.footlivetrack.demo.service.mapper;

import com.footlivetrack.demo.domain.Role;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.domain.IdentityDocumentType;
import com.footlivetrack.demo.dto.ProfileResponseDTO;
import com.footlivetrack.demo.dto.UserResponseDTO;
import com.footlivetrack.demo.dto.UserRequestDTO;
import com.footlivetrack.demo.dto.RoleDTO;
import com.footlivetrack.demo.dto.IdentityDocumentTypeDTO;
import com.footlivetrack.demo.entity.IdentityDocumentTypeEntity;

public class UserMapper {

    public static ProfileResponseDTO toProfileResponseDTO(User domain) {
        if (domain == null) return null;
        return ProfileResponseDTO.builder()
                .id(domain.getId())
                .names(domain.getNames())
                .username(domain.getEmail()) // Using email as username
                .email(domain.getEmail())
                .hashedPassword(domain.getPassword()) // Already hashed in DB
                .registrationDate(domain.getRegistrationDate())
                .verified(domain.getVerified())
                .role(toRoleDTO(domain.getRole()))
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
                .identityDocumentType(toIdentityDocumentTypeDTO(domain.getIdentityDocumentType()))
                .identityDocumentNumber(domain.getIdentityDocumentNumber())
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
                .role(toRole(dto.getRole()))
                .birthDate(dto.getBirthDate())
                .country(dto.getCountry())
                .city(dto.getCity())
                .phoneCountryCode(dto.getPhoneCountryCode())
                .phoneNumber(dto.getPhoneNumber())
                .addressLine1(dto.getAddressLine1())
                .addressLine2(dto.getAddressLine2())
                .zipCode(dto.getZipCode())
                .addressVerified(false)
                .identityDocumentType(toDomainIdentityDocumentType(dto.getIdentityDocumentType()))
                .identityDocumentNumber(dto.getIdentityDocumentNumber())
                .identityDocumentImagePath(null) // set by file service
                .build();
    }

    public static UserResponseDTO toResponseDTO(User domain) {
        if (domain == null) return null;
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(domain.getId());
        dto.setNames(domain.getNames());
        dto.setEmail(domain.getEmail());
        dto.setVerified(domain.getVerified());
        dto.setRole(toRoleDTO(domain.getRole()));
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
        dto.setIdentityDocumentType(toIdentityDocumentTypeDTO(domain.getIdentityDocumentType()));
        dto.setIdentityDocumentNumber(domain.getIdentityDocumentNumber());
        return dto;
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
        dto.setIdentityDocumentType(toIdentityDocumentTypeDTO(domain.getIdentityDocumentType()));
        dto.setIdentityDocumentNumber(domain.getIdentityDocumentNumber());
        return dto;
    }

    private static RoleDTO toRoleDTO(Role role) {
        if (role == null) return null;
        return switch (role) {
            case ADMIN -> RoleDTO.ADMIN;
            case BETTER -> RoleDTO.BETTER;
        };
    }

    private static Role toRole(RoleDTO roleDTO) {
        if (roleDTO == null) return null;
        return switch (roleDTO) {
            case ADMIN -> Role.ADMIN;
            case BETTER -> Role.BETTER;
        };
    }

    private static IdentityDocumentTypeDTO toIdentityDocumentTypeDTO(IdentityDocumentType type) {
        if (type == null) return null;
        return switch (type) {
            case PASSPORT -> IdentityDocumentTypeDTO.PASSPORT;
            case NATIONAL_ID -> IdentityDocumentTypeDTO.NATIONAL_ID;
            case DRIVERS_LICENSE -> IdentityDocumentTypeDTO.DRIVERS_LICENSE;
            case RESIDENCE_PERMIT -> IdentityDocumentTypeDTO.RESIDENCE_PERMIT;
            case BIRTH_CERTIFICATE -> IdentityDocumentTypeDTO.BIRTH_CERTIFICATE;
            case OTHER -> IdentityDocumentTypeDTO.OTHER;
            case NOT_GIVEN -> IdentityDocumentTypeDTO.NOT_GIVEN;
        };
    }

    private static IdentityDocumentType toIdentityDocumentType(IdentityDocumentTypeDTO dto) {
        if (dto == null) return null;
        return switch (dto) {
            case PASSPORT -> IdentityDocumentType.PASSPORT;
            case NATIONAL_ID -> IdentityDocumentType.NATIONAL_ID;
            case DRIVERS_LICENSE -> IdentityDocumentType.DRIVERS_LICENSE;
            case RESIDENCE_PERMIT -> IdentityDocumentType.RESIDENCE_PERMIT;
            case BIRTH_CERTIFICATE -> IdentityDocumentType.BIRTH_CERTIFICATE;
            case OTHER -> IdentityDocumentType.OTHER;
            case NOT_GIVEN -> IdentityDocumentType.NOT_GIVEN;
        };
    }

    private static IdentityDocumentType toDomainIdentityDocumentType(IdentityDocumentTypeDTO dto) {
        if (dto == null) return null;
        return switch (dto) {
            case PASSPORT -> IdentityDocumentType.PASSPORT;
            case NATIONAL_ID -> IdentityDocumentType.NATIONAL_ID;
            case DRIVERS_LICENSE -> IdentityDocumentType.DRIVERS_LICENSE;
            case RESIDENCE_PERMIT -> IdentityDocumentType.RESIDENCE_PERMIT;
            case BIRTH_CERTIFICATE -> IdentityDocumentType.BIRTH_CERTIFICATE;
            case OTHER -> IdentityDocumentType.OTHER;
            case NOT_GIVEN -> IdentityDocumentType.NOT_GIVEN;
        };
    }

    private static IdentityDocumentTypeEntity toEntityIdentityDocumentType(IdentityDocumentType type) {
        if (type == null) return null;
        return switch (type) {
            case PASSPORT -> IdentityDocumentTypeEntity.PASSPORT;
            case NATIONAL_ID -> IdentityDocumentTypeEntity.NATIONAL_ID;
            case DRIVERS_LICENSE -> IdentityDocumentTypeEntity.DRIVERS_LICENSE;
            case RESIDENCE_PERMIT -> IdentityDocumentTypeEntity.RESIDENCE_PERMIT;
            case BIRTH_CERTIFICATE -> IdentityDocumentTypeEntity.BIRTH_CERTIFICATE;
            case OTHER -> IdentityDocumentTypeEntity.OTHER;
            case NOT_GIVEN -> IdentityDocumentTypeEntity.NOT_GIVEN;
        };
    }
}
