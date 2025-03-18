package com.footlivetrack.demo.controller;

import java.util.List;
import com.footlivetrack.demo.model.Match;
import com.footlivetrack.demo.service.MatchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MatchControllerTest {

    @InjectMocks
    private MatchController matchController;

    @Mock
    private MatchService matchService;

    private Match match;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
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
        // Call the method to test the controller logic
        matchController.createMatch(match);

        // Verify that the createMatch method in the service is called exactly once
        verify(matchService, times(1)).createMatch(
                anyString(),
                anyString(),
                anyInt(),
                anyInt(),
                any(),
                anyBoolean()
        );
    }


    @Test
    void testGetAllMatches() {
        when(matchService.getAllMatches()).thenReturn(List.of(match));

        var result = matchController.getAllMatches();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Team A", result.get(0).getHomeTeam());
    }

    @Test
    void testGetMatchById() {
        when(matchService.getMatchById(1L)).thenReturn(Optional.of(match));

        var result = matchController.getMatchById(1L);

        assertTrue(result.isPresent());
        assertEquals("Team A", result.get().getHomeTeam());
    }

    @Test
    void testDeleteMatch() {
        when(matchService.deleteMatch(1L)).thenReturn(true);

        String result = matchController.deleteMatch(1L);

        assertEquals("Match deleted successfully.", result);
        verify(matchService, times(1)).deleteMatch(1L);
    }
}
