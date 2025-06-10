package com.footlivetrack.demo.repository;

import com.footlivetrack.demo.entity.IdentityDocumentType;
import com.footlivetrack.demo.entity.RoleEntity;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.repository.interfaces.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TestEntityManager entityManager;

    private UserEntity createTestUser(String email, String verificationToken, List<String> names) {
        UserEntity user = new UserEntity();
        user.setEmail(email);
        user.setNames(names);
        user.setPassword("$2a$10$XptfskLsT1l/bRTLRiiCgejHqOpgxbFlGBZd7oJjxxxZEXwxagqeW");
        user.setVerified(false);
        user.setVerificationToken(verificationToken);
        user.setBalance(0.0);
        user.setRegistrationDate(new Date());
        user.setRole(RoleEntity.BETTER);
        user.setBirthDate(LocalDate.of(1990, 1, 1));
        user.setCountry("US");
        user.setCity("Test City");
        user.setPhoneCountryCode("+1");
        user.setPhoneNumber("1234567890");
        user.setAddressLine1("123 Test St");
        user.setAddressLine2("Apt 4B");
        user.setZipCode("12345");
        user.setAddressVerified(false);
        user.setIdentityDocumentType(IdentityDocumentType.PASSPORT);
        user.setIdentityDocumentNumber("AB123456");
        user.setIdentityDocumentImagePath("/path/to/id.jpg");
        return user;
    }

    @BeforeEach
    void setUp() {
        entityManager.clear();
    }

    @Test
    void findByEmail_shouldReturnUser_whenUserExists() {
        UserEntity user = createTestUser("test@example.com", "token123", List.of("John", "Doe"));
        entityManager.persist(user);
        entityManager.flush();
        
        Optional<UserEntity> found = userRepository.findByEmail("test@example.com");
        
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("test@example.com");
    }

    @Test
    void existsByEmail_shouldReturnTrue_whenUserExists() {
        UserEntity user = createTestUser("exists@example.com", "token456", List.of("Jane", "Smith"));
        entityManager.persist(user);
        entityManager.flush();
        
        boolean exists = userRepository.existsByEmail("exists@example.com");
        
        assertThat(exists).isTrue();
    }

    @Test
    void findByVerificationToken_shouldReturnUser_whenTokenExists() {
        UserEntity user = createTestUser("token@example.com", "test-token-123", List.of("Alice", "Johnson"));
        entityManager.persist(user);
        entityManager.flush();
        
        Optional<UserEntity> found = userRepository.findByVerificationToken("test-token-123");
        
        assertThat(found).isPresent();
        assertThat(found.get().getVerificationToken()).isEqualTo("test-token-123");
    }
}
