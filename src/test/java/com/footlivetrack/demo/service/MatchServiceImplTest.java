package com.footlivetrack.demo.service;

import com.footlivetrack.demo.model.Match;
import com.footlivetrack.demo.repository.MatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MatchServiceTest {

    @InjectMocks
    private MatchService matchService;

    @Mock
    private MatchRepository matchRepository;

    private Match match;

    @BeforeEach
    void setUp() {
        match = new Match();
        match.setId(1L);
        match.setHomeTeam("Team A");
        match.setAwayTeam("Team B");
        match.setHomeScore(2);
        match.setAwayScore(1);
        match.setMatchTime(LocalDateTime.now());
        match.setLive(true);
    }

    @Test
    void testCreateMatch() {
        doNothing().when(matchRepository).addMatch(any(Match.class));

        matchService.createMatch("Team A", "Team B", 2, 1, LocalDateTime.now(), true);

        verify(matchRepository, times(1)).addMatch(any(Match.class));
    }

    @Test
    void testGetMatchById() {
        when(matchRepository.getMatchById(1L)).thenReturn(Optional.of(match));

        Optional<Match> result = matchService.getMatchById(1L);

        assertTrue(result.isPresent());
        assertEquals("Team A", result.get().getHomeTeam());
    }

    @Test
    void testDeleteMatch() {
        when(matchRepository.getMatchById(1L)).thenReturn(Optional.of(match));
        doNothing().when(matchRepository).deleteMatch(1L);

        boolean result = matchService.deleteMatch(1L);

        assertTrue(result);
        verify(matchRepository, times(1)).deleteMatch(1L);
    }
}
