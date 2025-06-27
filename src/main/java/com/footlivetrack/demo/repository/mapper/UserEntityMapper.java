package com.footlivetrack.demo.repository.mapper;

import com.footlivetrack.demo.domain.Role;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.domain.IdentityDocumentType;
import com.footlivetrack.demo.entity.RoleEntity;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.entity.IdentityDocumentTypeEntity;

public class UserEntityMapper {

    private UserEntityMapper() {
        throw new IllegalStateException("Utility class");
    }

    // Convert User to UserEntity
    public static UserEntity toEntity(User user) {
        // Get firstName and lastName from the names list for backward compatibility
        String firstName = user.getFirstName();
        String lastName = user.getLastName();
        
        UserEntity.UserEntityBuilder builder = UserEntity.builder()
                .id(user.getId())
                .names(user.getNames())
                .email(user.getEmail())
                .password(user.getPassword())
                .verified(user.getVerified())
                .verificationToken(user.getVerificationToken())
                .resetToken(user.getResetToken())
                .balance(user.getBalance())
                .registrationDate(user.getRegistrationDate())
                .birthDate(user.getBirthDate())
                .country(user.getCountry())
                .city(user.getCity())
                .phoneCountryCode(user.getPhoneCountryCode())
                .phoneNumber(user.getPhoneNumber())
                .addressLine1(user.getAddressLine1())
                .addressLine2(user.getAddressLine2())
                .zipCode(user.getZipCode())
                .addressVerified(user.getAddressVerified())
                .identityDocumentTypeEntity(toEntityIdentityDocumentType(user.getIdentityDocumentType()))
                .identityDocumentNumber(user.getIdentityDocumentNumber())
                .identityDocumentImagePath(user.getIdentityDocumentImagePath())
                .firstName(firstName)  // Set firstName explicitly
                .lastName(lastName)   // Set lastName explicitly
                .role(toRoleEntity(user.getRole())); // Convert Role to RoleEntity
        
        return builder.build();
    }

    // Convert UserEntity to User
    public static User toDomain(UserEntity entity) {
        User.UserBuilder builder = User.builder()
                .id(entity.getId())
                .names(entity.getNames())
                .email(entity.getEmail())
                .password(entity.getPassword())
                .verified(entity.getVerified())
                .verificationToken(entity.getVerificationToken())
                .resetToken(entity.getResetToken())
                .balance(entity.getBalance())
                .registrationDate(entity.getRegistrationDate())
                .birthDate(entity.getBirthDate())
                .country(entity.getCountry())
                .city(entity.getCity())
                .phoneCountryCode(entity.getPhoneCountryCode())
                .phoneNumber(entity.getPhoneNumber())
                .addressLine1(entity.getAddressLine1())
                .addressLine2(entity.getAddressLine2())
                .zipCode(entity.getZipCode())
                .addressVerified(entity.getAddressVerified())
                .identityDocumentType(toDomainIdentityDocumentType(entity.getIdentityDocumentTypeEntity()))
                .identityDocumentNumber(entity.getIdentityDocumentNumber())
                .identityDocumentImagePath(entity.getIdentityDocumentImagePath())
                .role(toRole(entity.getRole())); // Convert RoleEntity to Role
                
        return builder.build();
    }

    // Convert RoleEntity to Role
    private static Role toRole(RoleEntity roleEntity) {
        if (roleEntity == null) {
            return null;
        }
        switch (roleEntity) {
            case ADMIN:
                return Role.ADMIN;
            case BETTER:
                return Role.BETTER;
            default:
                throw new IllegalArgumentException("Unknown RoleEntity: " + roleEntity);
        }
    }

    // Convert Role to RoleEntity
    private static RoleEntity toRoleEntity(Role role) {
        if (role == null) {
            return null;
        }
        switch (role) {
            case ADMIN:
                return RoleEntity.ADMIN;
            case BETTER:
                return RoleEntity.BETTER;
            default:
                throw new IllegalArgumentException("Unknown Role: " + role);
        }
    }

    // --- IdentityDocumentType <-> IdentityDocumentTypeEntity ---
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

    private static IdentityDocumentType toDomainIdentityDocumentType(IdentityDocumentTypeEntity entity) {
        if (entity == null) return null;
        return switch (entity) {
            case PASSPORT -> IdentityDocumentType.PASSPORT;
            case NATIONAL_ID -> IdentityDocumentType.NATIONAL_ID;
            case DRIVERS_LICENSE -> IdentityDocumentType.DRIVERS_LICENSE;
            case RESIDENCE_PERMIT -> IdentityDocumentType.RESIDENCE_PERMIT;
            case BIRTH_CERTIFICATE -> IdentityDocumentType.BIRTH_CERTIFICATE;
            case OTHER -> IdentityDocumentType.OTHER;
            case NOT_GIVEN -> IdentityDocumentType.NOT_GIVEN;
        };
    }
}
