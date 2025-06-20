package com.footlivetrack.demo.integration;

import com.footlivetrack.demo.repository.interfaces.BetPersistenceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class BetPersistenceRepositoryIntegrationTest {
    @Autowired
    BetPersistenceRepository betRepo;

    @Test
    void testFindAll() {
        assertThat(betRepo.findAll()).isNotNull();
    }
} 