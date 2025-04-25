package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.dto.MatchResponseDTO;
import com.footlivetrack.demo.entity.Match;
import com.footlivetrack.demo.service.impl.MatchServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MatchControllerTest {

    @Mock
    private MatchServiceImpl matchServiceImpl;

    @InjectMocks
    private MatchController matchController;

    private Match match1;
    private Match match2;
    private MatchResponseDTO matchDTO1;
    private MatchResponseDTO matchDTO2;
    private LocalDateTime now;

    @BeforeEach
    public void setUp() {
        now = LocalDateTime.now();

        // Create test matches with all required parameters
        match1 = new Match(1L, "Barcelona", "Real Madrid", 2, 1, now, true, null, "La Liga", 1.5, 3.2, 4.8);
        match2 = new Match(2L, "Liverpool", "Manchester United", 0, 0, now.plusDays(1), false, null, "Premier League", 2.1, 3.0, 2.7);

        // Create corresponding DTOs (assuming MatchDTO has the same fields as before)
        matchDTO1 = new MatchResponseDTO(1L, "Barcelona", "Real Madrid", 2, 1, now, true, null, "La Liga", 1.5, 3.2, 4.8);
        matchDTO2 = new MatchResponseDTO(2L, "Liverpool", "Manchester United", 0, 0, now.plusDays(1), false, null, "Premier League", 2.1, 3.0, 2.7);
    }

    @Test
    public void testCreateMatch() {
        // Arrange
        doNothing().when(matchServiceImpl).createMatch(match1);

        // Act
        ResponseEntity<MatchResponseDTO> response = matchController.createMatch(match1);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(matchDTO1.getId(), response.getBody().getId());
        assertEquals(matchDTO1.getHomeTeam(), response.getBody().getHomeTeam());
        assertEquals(matchDTO1.getAwayTeam(), response.getBody().getAwayTeam());
        assertEquals(matchDTO1.getHomeScore(), response.getBody().getHomeScore());
        assertEquals(matchDTO1.getAwayScore(), response.getBody().getAwayScore());
        assertEquals(matchDTO1.getMatchTime(), response.getBody().getMatchTime());
        assertEquals(matchDTO1.isLive(), response.getBody().isLive());

        verify(matchServiceImpl, times(1)).createMatch(match1);
    }

    @Test
    public void testGetAllMatches() {
        // Arrange
        List<Match> matches = Arrays.asList(match1, match2);
        when(matchServiceImpl.getAllMatches()).thenReturn(matches);

        // Act
        List<MatchResponseDTO> result = matchController.getAllMatches();

        // Assert
        assertEquals(2, result.size());
        assertEquals(matchDTO1.getId(), result.get(0).getId());
        assertEquals(matchDTO1.getHomeTeam(), result.get(0).getHomeTeam());
        assertEquals(matchDTO2.getId(), result.get(1).getId());
        assertEquals(matchDTO2.getHomeTeam(), result.get(1).getHomeTeam());

        verify(matchServiceImpl, times(1)).getAllMatches();
    }

    @Test
    public void testGetMatchById_ExistingMatch() {
        // Arrange
        when(matchServiceImpl.getMatchById(1L)).thenReturn(Optional.of(match1));

        // Act
        ResponseEntity<MatchResponseDTO> response = matchController.getMatchById(1L);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(matchDTO1.getId(), response.getBody().getId());
        assertEquals(matchDTO1.getHomeTeam(), response.getBody().getHomeTeam());

        verify(matchServiceImpl, times(1)).getMatchById(1L);
    }

    @Test
    public void testGetMatchById_NonexistentMatch() {
        // Arrange
        when(matchServiceImpl.getMatchById(999L)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<MatchResponseDTO> response = matchController.getMatchById(999L);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());

        verify(matchServiceImpl, times(1)).getMatchById(999L);
    }

    @Test
    public void testGetLiveMatches() {
        // Arrange
        List<Match> liveMatches = Arrays.asList(match1);
        when(matchServiceImpl.getLiveMatches()).thenReturn(liveMatches);

        // Act
        List<MatchResponseDTO> result = matchController.getLiveMatches();

        // Assert
        assertEquals(1, result.size());
        assertEquals(matchDTO1.getId(), result.get(0).getId());
        assertEquals(matchDTO1.getHomeTeam(), result.get(0).getHomeTeam());
        assertTrue(result.get(0).isLive());

        verify(matchServiceImpl, times(1)).getLiveMatches();
    }

    @Test
    public void testDeleteMatch_ExistingMatch() {
        // Arrange
        when(matchServiceImpl.deleteMatch(1L)).thenReturn(true);

        // Act
        ResponseEntity<String> response = matchController.deleteMatch(1L);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Match deleted successfully.", response.getBody());

        verify(matchServiceImpl, times(1)).deleteMatch(1L);
    }

    @Test
    public void testDeleteMatch_NonexistentMatch() {
        // Arrange
        when(matchServiceImpl.deleteMatch(999L)).thenReturn(false);

        // Act
        ResponseEntity<String> response = matchController.deleteMatch(999L);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Match not found.", response.getBody());

        verify(matchServiceImpl, times(1)).deleteMatch(999L);
    }

    @Test
    public void testConvertToDTO() {
        // Create a new match with all required parameters to test the conversion
        Match testMatch = new Match(3L, "PSG", "Lyon", 3, 1, now, true, "image.jpg", "Ligue 1", 1.8, 3.4, 4.2);

        // Use reflection to access the private method
        java.lang.reflect.Method method;
        MatchResponseDTO result = null;

        try {
            method = MatchController.class.getDeclaredMethod("convertToDTO", Match.class);
            method.setAccessible(true);
            result = (MatchResponseDTO) method.invoke(matchController, testMatch);
        } catch (Exception e) {
            fail("Exception while testing convertToDTO: " + e.getMessage());
        }

        // Verify the conversion was correct
        assertNotNull(result);
        assertEquals(testMatch.getId(), result.getId());
        assertEquals(testMatch.getHomeTeam(), result.getHomeTeam());
        assertEquals(testMatch.getAwayTeam(), result.getAwayTeam());
        assertEquals(testMatch.getHomeScore(), result.getHomeScore());
        assertEquals(testMatch.getAwayScore(), result.getAwayScore());
        assertEquals(testMatch.getMatchTime(), result.getMatchTime());
        assertEquals(testMatch.isLive(), result.isLive());
    }
}