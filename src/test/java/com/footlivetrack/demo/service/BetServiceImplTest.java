package com.footlivetrack.demo.service;

import com.footlivetrack.demo.domain.Bet;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.PlaceBetRequest;
import com.footlivetrack.demo.dto.BetTypeDTO;
import com.footlivetrack.demo.repository.interfaces.BetPersistenceRepository;
import com.footlivetrack.demo.repository.interfaces.UserPersistenceRepository;
import com.footlivetrack.demo.repository.interfaces.MatchRepository;
import com.footlivetrack.demo.entity.MatchEntity;
import com.footlivetrack.demo.service.impl.BetServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BetServiceImplTest {
    private BetPersistenceRepository betRepo;
    private UserPersistenceRepository userRepo;
    private MatchRepository matchRepo;
    private SimpMessagingTemplate messagingTemplate;
    private BetServiceImpl service;

    @BeforeEach
    void setUp() {
        betRepo = mock(BetPersistenceRepository.class);
        userRepo = mock(UserPersistenceRepository.class);
        matchRepo = mock(MatchRepository.class);
        messagingTemplate = mock(SimpMessagingTemplate.class);
        service = new BetServiceImpl(betRepo, userRepo, matchRepo, messagingTemplate);
    }

    @Test
    void placeBetReturnsResponse() {
        User user = User.builder().id(1L).balance(100.0).build();
        MatchEntity match = new MatchEntity();
        match.setId(1L);
        match.setOddsHome(2.0);
        match.setOddsAway(3.0);
        match.setOddsDraw(3.5);
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(matchRepo.findById(1L)).thenReturn(Optional.of(match));
        PlaceBetRequest req = new PlaceBetRequest();
        req.setMatchId(1L);
        req.setBetType(BetTypeDTO.HOME_WIN);
        req.setAmount(10.0);
        when(betRepo.save(any())).thenAnswer(i -> i.getArguments()[0]);
        var res = service.placeBet(1L, req);
        assertEquals(10.0, res.getAmount());
        assertEquals(BetTypeDTO.HOME_WIN, res.getBetType());
    }
} 