package com.footlivetrack.demo.service;

import com.footlivetrack.demo.entity.Match;
import com.footlivetrack.demo.repository.MatchRepository;
import com.footlivetrack.demo.service.impl.MatchServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MatchServiceImplTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    private MatchServiceImpl matchServiceImpl;
    private Match match1;
    private Match match2;

    @BeforeEach
    public void setUp() {
        matchServiceImpl = new MatchServiceImpl(matchRepository, messagingTemplate);

        LocalDateTime now = LocalDateTime.now();
        match1 = new Match(1L, "Barcelona", "Real Madrid", 2, 1, now, true, null, "La Liga", 1.5, 3.2, 4.8);
        match2 = new Match(2L, "Liverpool", "Manchester United", 0, 0, now.plusDays(1), false, null, "Premier League", 2.1, 3.5, 4.2);
    }


    @Test
    public void testGetAllMatches() {
        // Arrange
        List<Match> expectedMatches = Arrays.asList(match1, match2);
        when(matchRepository.getAllMatches()).thenReturn(expectedMatches);

        // Act
        List<Match> actualMatches = matchServiceImpl.getAllMatches();

        // Assert
        assertEquals(expectedMatches, actualMatches);
        verify(matchRepository, times(1)).getAllMatches();
    }

    @Test
    public void testCreateMatch() {
        // Arrange
        doNothing().when(matchRepository).addMatch(match1);

        // Act
        matchServiceImpl.createMatch(match1);

        // Assert
        verify(matchRepository, times(1)).addMatch(match1);
        verify(messagingTemplate, times(1)).convertAndSend("/topic/matches", match1);
    }

    @Test
    public void testGetMatchById_ExistingMatch() {
        // Arrange
        when(matchRepository.getMatchById(1L)).thenReturn(Optional.of(match1));

        // Act
        Optional<Match> result = matchServiceImpl.getMatchById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(match1, result.get());
        verify(matchRepository, times(1)).getMatchById(1L);
    }

    @Test
    public void testGetMatchById_NonexistentMatch() {
        // Arrange
        when(matchRepository.getMatchById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Match> result = matchServiceImpl.getMatchById(999L);

        // Assert
        assertFalse(result.isPresent());
        verify(matchRepository, times(1)).getMatchById(999L);
    }

    @Test
    public void testGetLiveMatches() {
        // Arrange
        List<Match> expectedLiveMatches = Arrays.asList(match1);
        when(matchRepository.getLiveMatches()).thenReturn(expectedLiveMatches);

        // Act
        List<Match> actualLiveMatches = matchServiceImpl.getLiveMatches();

        // Assert
        assertEquals(expectedLiveMatches, actualLiveMatches);
        verify(matchRepository, times(1)).getLiveMatches();
    }

    @Test
    public void testDeleteMatch_ExistingMatch() {
        // Arrange
        when(matchRepository.deleteMatch(1L)).thenReturn(true);

        // Act
        boolean result = matchServiceImpl.deleteMatch(1L);

        // Assert
        assertTrue(result);
        verify(matchRepository, times(1)).deleteMatch(1L);
        verify(messagingTemplate, times(1)).convertAndSend(eq("/topic/matches"), contains("Match with ID 1 deleted"));
    }

    @Test
    public void testDeleteMatch_NonexistentMatch() {
        // Arrange
        when(matchRepository.deleteMatch(999L)).thenReturn(false);

        // Act
        boolean result = matchServiceImpl.deleteMatch(999L);

        // Assert
        assertFalse(result);
        verify(matchRepository, times(1)).deleteMatch(999L);
        verify(messagingTemplate, never()).convertAndSend(anyString(), anyString());
    }
}