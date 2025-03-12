package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.model.Match;
import com.footlivetrack.demo.service.MatchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class MatchControllerTest {

    private MatchController matchController;
    private MatchService matchService;
    private Match match;

    @BeforeEach
    void setUp() {
        matchService = mock(MatchService.class);
        matchController = new MatchController(matchService);

        match = new Match();
        match.setId(1L);
        match.setHomeTeam("Team A");
        match.setAwayTeam("Team B");
        match.setHomeScore(2);
        match.setAwayScore(1);
        match.setMatchTime(LocalDateTime.parse("2023-02-25T15:00:00"));
        match.setLive(true);
    }

    @Test
    void testGetAllMatches() {
        List<Match> matches = Arrays.asList(match);
        when(matchService.getAllMatches()).thenReturn(matches);

        List<Match> result = matchController.getAllMatches();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Team A", result.get(0).getHomeTeam());
    }

    @Test
    void testGetMatchById() {
        when(matchService.getMatchById(1L)).thenReturn(match);

        Match result = matchController.getMatchById(1L);
        assertNotNull(result);
        assertEquals("Team A", result.getHomeTeam());
    }

    @Test
    void testCreateMatch() {
        when(matchService.createMatch(any(Match.class))).thenReturn(match);

        Match result = matchController.createMatch(match);
        assertNotNull(result);
        assertEquals("Team A", result.getHomeTeam());
    }

    @Test
    void testUpdateMatch() {
        when(matchService.updateMatch(eq(1L), any(Match.class))).thenReturn(match);

        Match result = matchController.updateMatch(1L, match);
        assertNotNull(result);
        assertEquals("Team A", result.getHomeTeam());
    }

    @Test
    void testDeleteMatch() {
        doNothing().when(matchService).deleteMatch(1L);

        matchController.deleteMatch(1L);

        verify(matchService, times(1)).deleteMatch(1L);
    }

    @Test
    void testGetLiveMatches() {
        List<Match> liveMatches = Arrays.asList(match);
        when(matchService.getLiveMatches()).thenReturn(liveMatches);

        List<Match> result = matchController.getLiveMatches();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Team A", result.get(0).getHomeTeam());
    }
}
