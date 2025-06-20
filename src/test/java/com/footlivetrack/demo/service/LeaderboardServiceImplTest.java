package com.footlivetrack.demo.service;

import com.footlivetrack.demo.dto.LeaderboardEntryDTO;
import com.footlivetrack.demo.repository.interfaces.LeaderboardPersistenceRepository;
import com.footlivetrack.demo.service.impl.LeaderboardServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LeaderboardServiceImplTest {
    private LeaderboardPersistenceRepository leaderboardRepo;
    private SimpMessagingTemplate messagingTemplate;
    private LeaderboardServiceImpl service;

    @BeforeEach
    void setUp() {
        leaderboardRepo = mock(LeaderboardPersistenceRepository.class);
        messagingTemplate = mock(SimpMessagingTemplate.class);
        service = new LeaderboardServiceImpl(leaderboardRepo, messagingTemplate);
    }

    @Test
    void getTopWinnersReturnsList() {
        when(leaderboardRepo.findTopWinners(5)).thenReturn(Collections.emptyList());
        assertNotNull(service.getTopWinners(5));
    }
}