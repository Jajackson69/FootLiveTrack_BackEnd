package com.footlivetrack.demo.integration;

import com.footlivetrack.demo.repository.interfaces.UserPersistenceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.assertThat;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class UserPersistenceRepositoryIntegrationTest {
    @Autowired
    UserPersistenceRepository userRepo;

    @Test
    void testFindByIdNotFound() {
        assertThat(userRepo.findById(-1L)).isEmpty();
    }
} 