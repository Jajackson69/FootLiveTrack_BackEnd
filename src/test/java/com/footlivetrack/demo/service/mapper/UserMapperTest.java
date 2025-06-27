package com.footlivetrack.demo.service.mapper;

import com.footlivetrack.demo.domain.IdentityDocumentType;
import com.footlivetrack.demo.domain.Role;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class UserMapperTest {

    private Date createDate(int year, int month, int day) {
        return new Date(year - 1900, month - 1, day);
    }

    @Test
    void toProfileResponseDTO_withNull_shouldReturnNull() {
        assertThat(UserMapper.toProfileResponseDTO(null)).isNull();
    }

    @Test
    void toProfileResponseDTO_shouldMapAllFields() {
        // Given
        User user = User.builder()
                .id(1L)
                .names(List.of("John", "Doe"))
                .email("john.doe@example.com")
                .password("hashedPassword")
                .verified(true)
                .role(Role.BETTER)
                .balance(1000.0)
                .registrationDate(createDate(2023, 1, 1))
                .birthDate(LocalDate.of(1990, 1, 1))
                .country("USA")
                .city("New York")
                .phoneCountryCode("+1")
                .phoneNumber("1234567890")
                .addressLine1("123 Main St")
                .addressLine2("Apt 4B")
                .zipCode("10001")
                .addressVerified(true)
                .identityDocumentType(IdentityDocumentType.PASSPORT)
                .identityDocumentNumber("AB1234567")
                .build();

        // When
        ProfileResponseDTO dto = UserMapper.toProfileResponseDTO(user);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getNames()).containsExactly("John", "Doe");
        assertThat(dto.getUsername()).isEqualTo("john.doe@example.com");
        assertThat(dto.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(dto.getHashedPassword()).isEqualTo("hashedPassword");
        assertThat(dto.getVerified()).isTrue();
        assertThat(dto.getRole()).isEqualTo(RoleDTO.BETTER);
        assertThat(dto.getBalance()).isEqualTo(1000.0);
        assertThat(dto.getBirthDate()).isEqualTo(LocalDate.of(1990, 1, 1));
        assertThat(dto.getCountry()).isEqualTo("USA");
        assertThat(dto.getCity()).isEqualTo("New York");
        assertThat(dto.getPhoneCountryCode()).isEqualTo("+1");
        assertThat(dto.getPhoneNumber()).isEqualTo("1234567890");
        assertThat(dto.getAddressLine1()).isEqualTo("123 Main St");
        assertThat(dto.getAddressLine2()).isEqualTo("Apt 4B");
        assertThat(dto.getZipCode()).isEqualTo("10001");
        assertThat(dto.getAddressVerified()).isTrue();
        assertThat(dto.getIdentityDocumentType()).isEqualTo(IdentityDocumentTypeDTO.PASSPORT);
        assertThat(dto.getIdentityDocumentNumber()).isEqualTo("AB1234567");
    }

    @Test
    void toDomain_withNull_shouldReturnNull() {
        assertThat(UserMapper.toDomain((UserRequestDTO) null)).isNull();
    }

    @Test
    void toDomain_shouldMapAllFields() {
        // Given
        UserRequestDTO dto = new UserRequestDTO();
        dto.setNames(List.of("John", "Doe"));
        dto.setEmail("john.doe@example.com");
        dto.setPassword("password123");
        dto.setRole(RoleDTO.BETTER);
        dto.setBirthDate(LocalDate.of(1990, 1, 1));
        dto.setCountry("USA");
        dto.setCity("New York");
        dto.setPhoneCountryCode("+1");
        dto.setPhoneNumber("1234567890");
        dto.setAddressLine1("123 Main St");
        dto.setAddressLine2("Apt 4B");
        dto.setZipCode("10001");
        dto.setIdentityDocumentType(IdentityDocumentTypeDTO.PASSPORT);
        dto.setIdentityDocumentNumber("AB1234567");

        // When
        User user = UserMapper.toDomain(dto);

        // Then
        assertThat(user).isNotNull();
        assertThat(user.getNames()).containsExactly("John", "Doe");
        assertThat(user.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(user.getPassword()).isEqualTo("password123");
        assertThat(user.getVerified()).isFalse();
        assertThat(user.getBalance()).isEqualTo(0.0);
        assertThat(user.getRole()).isEqualTo(Role.BETTER);
        assertThat(user.getBirthDate()).isEqualTo(LocalDate.of(1990, 1, 1));
        assertThat(user.getCountry()).isEqualTo("USA");
        assertThat(user.getCity()).isEqualTo("New York");
        assertThat(user.getPhoneCountryCode()).isEqualTo("+1");
        assertThat(user.getPhoneNumber()).isEqualTo("1234567890");
        assertThat(user.getAddressLine1()).isEqualTo("123 Main St");
        assertThat(user.getAddressLine2()).isEqualTo("Apt 4B");
        assertThat(user.getZipCode()).isEqualTo("10001");
        assertThat(user.getAddressVerified()).isFalse();
        assertThat(user.getIdentityDocumentType()).isEqualTo(IdentityDocumentType.PASSPORT);
        assertThat(user.getIdentityDocumentNumber()).isEqualTo("AB1234567");
        assertThat(user.getIdentityDocumentImagePath()).isNull();
    }

    @Test
    void toResponseDTO_withNull_shouldReturnNull() {
        assertThat(UserMapper.toResponseDTO((User) null)).isNull();
    }

    @Test
    void toResponseDTO_shouldMapAllFields() {
        // Given
        User user = User.builder()
                .id(1L)
                .names(List.of("John", "Doe"))
                .email("john.doe@example.com")
                .verified(true)
                .role(Role.BETTER)
                .balance(1000.0)
                .birthDate(LocalDate.of(1990, 1, 1))
                .country("USA")
                .city("New York")
                .phoneCountryCode("+1")
                .phoneNumber("1234567890")
                .addressLine1("123 Main St")
                .addressLine2("Apt 4B")
                .zipCode("10001")
                .addressVerified(true)
                .identityDocumentType(IdentityDocumentType.PASSPORT)
                .identityDocumentNumber("AB1234567")
                .build();

        // When
        UserResponseDTO dto = UserMapper.toResponseDTO(user);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getNames()).containsExactly("John", "Doe");
        assertThat(dto.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(dto.getVerified()).isTrue();
        assertThat(dto.getRole()).isEqualTo(RoleDTO.BETTER);
        assertThat(dto.getBalance()).isEqualTo(1000.0);
        assertThat(dto.getBirthDate()).isEqualTo(LocalDate.of(1990, 1, 1));
        assertThat(dto.getCountry()).isEqualTo("USA");
        assertThat(dto.getCity()).isEqualTo("New York");
        assertThat(dto.getPhoneCountryCode()).isEqualTo("+1");
        assertThat(dto.getPhoneNumber()).isEqualTo("1234567890");
        assertThat(dto.getAddressLine1()).isEqualTo("123 Main St");
        assertThat(dto.getAddressLine2()).isEqualTo("Apt 4B");
        assertThat(dto.getZipCode()).isEqualTo("10001");
        assertThat(dto.getAddressVerified()).isTrue();
        assertThat(dto.getIdentityDocumentType()).isEqualTo(IdentityDocumentTypeDTO.PASSPORT);
        assertThat(dto.getIdentityDocumentNumber()).isEqualTo("AB1234567");
    }

    @Test
    void toRequestDTO_withNull_shouldReturnNull() {
        assertThat(UserMapper.toRequestDTO(null)).isNull();
    }

    @Test
    void toRequestDTO_shouldMapAllFields() {
        // Given
        User user = User.builder()
                .names(List.of("John", "Doe"))
                .email("john.doe@example.com")
                .password("password123")
                .birthDate(LocalDate.of(1990, 1, 1))
                .country("USA")
                .city("New York")
                .phoneCountryCode("+1")
                .phoneNumber("1234567890")
                .addressLine1("123 Main St")
                .addressLine2("Apt 4B")
                .zipCode("10001")
                .identityDocumentType(IdentityDocumentType.PASSPORT)
                .identityDocumentNumber("AB1234567")
                .build();

        // When
        UserRequestDTO dto = UserMapper.toRequestDTO(user);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.getNames()).containsExactly("John", "Doe");
        assertThat(dto.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(dto.getPassword()).isEqualTo("password123");
        assertThat(dto.getBirthDate()).isEqualTo(LocalDate.of(1990, 1, 1));
        assertThat(dto.getCountry()).isEqualTo("USA");
        assertThat(dto.getCity()).isEqualTo("New York");
        assertThat(dto.getPhoneCountryCode()).isEqualTo("+1");
        assertThat(dto.getPhoneNumber()).isEqualTo("1234567890");
        assertThat(dto.getAddressLine1()).isEqualTo("123 Main St");
        assertThat(dto.getAddressLine2()).isEqualTo("Apt 4B");
        assertThat(dto.getZipCode()).isEqualTo("10001");
        assertThat(dto.getIdentityDocumentType()).isEqualTo(IdentityDocumentTypeDTO.PASSPORT);
        assertThat(dto.getIdentityDocumentNumber()).isEqualTo("AB1234567");
    }

    // Testing private methods through public methods
    @Test
    void toRoleDTO_shouldWorkThroughPublicMethods() {
        User user = User.builder()
                .role(Role.ADMIN)
                .build();
        assertThat(UserMapper.toProfileResponseDTO(user).getRole()).isEqualTo(RoleDTO.ADMIN);
    }

    // Testing private methods through public methods
    @Test
    void toIdentityDocumentTypeDTO_shouldWorkThroughPublicMethods() {
        User user = User.builder()
                .identityDocumentType(IdentityDocumentType.PASSPORT)
                .build();
        assertThat(UserMapper.toProfileResponseDTO(user).getIdentityDocumentType())
                .isEqualTo(IdentityDocumentTypeDTO.PASSPORT);
    }

    @Test
    void toDomainIdentityDocumentType_shouldWorkThroughPublicMethods() {
        UserRequestDTO dto = new UserRequestDTO();
        dto.setIdentityDocumentType(IdentityDocumentTypeDTO.PASSPORT);
        User user = UserMapper.toDomain(dto);
        assertThat(user.getIdentityDocumentType()).isEqualTo(IdentityDocumentType.PASSPORT);
    }
}
