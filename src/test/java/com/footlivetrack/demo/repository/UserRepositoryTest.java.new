package com.footlivetrack.demo.repository;

import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.entity.RoleEntity;
import com.footlivetrack.demo.repository.interfaces.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import jakarta.persistence.EntityManager;
import java.util.Date;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager em;

    @Test
    void findByEmail_and_existsByEmail() {
        UserEntity u = UserEntity.builder()
                .names(java.util.Arrays.asList("X", "Y"))
                .email("x@y.com")
                .password("pwd")
                .verified(false)
                .verificationToken("tok")
                .resetToken(null)
                .balance(0)
                .registrationDate(new Date())
                .role(RoleEntity.BETTER)
                .build();
        em.persist(u); //entity manager here is used to persist the data
        em.flush();
        em.clear();

        Optional<UserEntity> found = userRepository.findByEmail("x@y.com");
        assertThat(found).isPresent();
        assertThat(found.get().getNames().get(0)).isEqualTo("X");
        assertThat(userRepository.existsByEmail("x@y.com")).isTrue();
    }


    @Test
    void findByVerificationToken() {
        UserEntity u = UserEntity.builder()
                .names(java.util.Arrays.asList("A", "B"))
                .email("a@b.com")
                .password("pwd")
                .verified(false)
                .verificationToken("ver123")
                .resetToken("r")
                .balance(0)
                .registrationDate(new Date())
                .role(RoleEntity.BETTER)
                .build();
        em.persist(u);
        em.flush();

        Optional<UserEntity> byToken = userRepository.findByVerificationToken("ver123");
        assertThat(byToken).isPresent()
                .get()
                .extracting(UserEntity::getEmail)
                .isEqualTo("a@b.com");
    }
}
