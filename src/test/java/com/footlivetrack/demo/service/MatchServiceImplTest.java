package com.footlivetrack.demo.service;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.repository.interfaces.MatchPersistenceRepository;
import com.footlivetrack.demo.service.impl.MatchServiceImpl;
import com.footlivetrack.demo.service.interfaces.BetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class MatchServiceImplTest {
    private MatchPersistenceRepository matchRepo;
    private SimpMessagingTemplate messaging;
    private BetService betService;
    private MatchServiceImpl service;

    @BeforeEach
    void setUp() {
        matchRepo = mock(MatchPersistenceRepository.class);
        messaging = mock(SimpMessagingTemplate.class);
        betService = mock(BetService.class);
        service = new MatchServiceImpl(matchRepo, messaging, betService);
    }

    @Test
    void createMatchReturnsMatch() {
        Match match = Match.builder().build();
        when(matchRepo.save(any())).thenReturn(match);
        Match res = service.createMatch(match);
        assertNotNull(res);
    }
} 