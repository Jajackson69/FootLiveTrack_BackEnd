package com.footlivetrack.demo.service;

import com.footlivetrack.demo.model.Match;
import com.footlivetrack.demo.repository.MatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // Ensure Mockito extension is used
class MatchServiceImplTest {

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
        // Arrange
        Match matchToCreate = new Match();
        matchToCreate.setHomeTeam("Team A");
        matchToCreate.setAwayTeam("Team B");
        matchToCreate.setHomeScore(2);
        matchToCreate.setAwayScore(1);
        matchToCreate.setMatchTime(LocalDateTime.now());
        matchToCreate.setLive(true);

        // Act
        matchService.createMatch("Team A", "Team B", 2, 1, LocalDateTime.now(), true);

        // Assert
        verify(matchRepository, times(1)).addMatch(any(Match.class)); // Verify addMatch call
    }

    @Test
    void testGetMatchById() {
        when(matchRepository.getMatchById(1L)).thenReturn(Optional.of(match));

        Optional<Match> result = matchService.getMatchById(1L);

        assertTrue(result.isPresent(), "Match should be found");
        assertEquals("Team A", result.get().getHomeTeam());
    }

    @Test
    void testDeleteMatch() {
        // Arrange: Mock the repository to return a match when queried by ID
        when(matchRepository.getMatchById(1L)).thenReturn(Optional.of(match)); // Mock successful match retrieval
        doNothing().when(matchRepository).deleteMatch(1L);  // Mock that deleteMatch does nothing

        // Act: Invoke the service method to delete the match
        boolean result = matchService.deleteMatch(1L);

        // Assert: Ensure the result is true (indicating successful deletion)
        assertTrue(result, "Match should be deleted successfully");


        verify(matchRepository, times(1)).deleteMatch(1L);
    }

    @Test
    void testDeleteMatch_NotFound() {
        when(matchRepository.getMatchById(2L)).thenReturn(Optional.empty());

        boolean result = matchService.deleteMatch(2L);

        assertFalse(result, "Match should not be found");
        verify(matchRepository, never()).deleteMatch(anyLong()); // Verify delete not called
    }

}
