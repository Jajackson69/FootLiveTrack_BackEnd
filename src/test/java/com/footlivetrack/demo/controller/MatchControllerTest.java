package com.footlivetrack.demo.controller;

import java.util.List;
import com.footlivetrack.demo.model.Match;
import com.footlivetrack.demo.service.MatchService;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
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
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);  // Initialize mocks
        // Set up other test data
        match = new Match();
        match.setId(1L);
        match.setHomeTeam("Team A");
        match.setAwayTeam("Team B");
        match.setHomeScore(2);
        match.setAwayScore(1);
        match.setMatchTime(LocalDateTime.now());
        match.setLive(true);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();  // Close mocks after each test
        }
    }

    @Test
    void testCreateMatch() {
        // Arrange
        Match matchToCreate = new Match();
        matchToCreate.setHomeTeam("Team A");
        matchToCreate.setAwayTeam("Team B");
        matchToCreate.setHomeScore(2);
        matchToCreate.setAwayScore(1);
        matchToCreate.setMatchTime(LocalDateTime.now());
        matchToCreate.setLive(true);

        // Act
        matchController.createMatch(matchToCreate);

        // Verify service interaction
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
    void testDeleteMatch() {
        // Arrange
        when(matchService.deleteMatch(1L)).thenReturn(true);

        // Act
        String result = matchController.deleteMatch(1L);

        // Assert
        assertEquals("Match deleted successfully.", result);
        verify(matchService, times(1)).deleteMatch(1L);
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
}
