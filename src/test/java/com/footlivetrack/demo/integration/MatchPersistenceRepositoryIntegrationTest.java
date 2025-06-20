package com.footlivetrack.demo.integration;

import com.footlivetrack.demo.repository.interfaces.MatchPersistenceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.assertThat;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class MatchPersistenceRepositoryIntegrationTest {
    @Autowired
    MatchPersistenceRepository matchRepo;

    @Test
    void testFindAll() {
        assertThat(matchRepo.findAll()).isNotNull();
    }

    @Test
    void testFindByLiveTrue() {
        assertThat(matchRepo.findByLiveTrue()).isNotNull();
    }
} 