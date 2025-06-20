package com.footlivetrack.demo.integration;

import com.footlivetrack.demo.repository.interfaces.LeaderboardPersistenceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
public class LeaderboardPersistenceRepositoryIntegrationTest {
    @Autowired
    LeaderboardPersistenceRepository leaderboardRepo;

    @Test
    void testFindTopWinners() {
        assertThat(leaderboardRepo.findTopWinners(5)).isNotNull();
    }
}