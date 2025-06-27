package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.dto.MatchRequestDTO;
import com.footlivetrack.demo.dto.MatchResponseDTO;
import com.footlivetrack.demo.exception.ErrorResponse;
import com.footlivetrack.demo.exception.ResourceNotFoundException;
import com.footlivetrack.demo.exception.ValidationException;
import com.footlivetrack.demo.service.interfaces.MatchService;
import com.footlivetrack.demo.service.interfaces.BetService;
import com.footlivetrack.demo.validation.MatchValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchControllerTest {

    @Mock
    private MatchService matchService;

    @Mock
    private BetService betService;

    @Mock
    private MatchValidator matchValidator;

    @InjectMocks
    private MatchController matchController;

    private Match testMatch;

    @BeforeEach
    void setUp() {
        testMatch = Match.builder()
                .id(1L)
                .homeTeam("Team A")
                .awayTeam("Team B")
                .homeScore(0)
                .awayScore(0)
                .matchTime(LocalDateTime.now().plusDays(1))
                .live(false)
                .league("Premier League")
                .oddsHome(1.8)
                .oddsDraw(3.5)
                .oddsAway(4.2)
                .totalGoalsOddsJson("{}")
                .totalGoalsPerTeamOddsJson("{}")
                .status(Match.Status.UPCOMING)
                .currentMinute(0)
                .build();
    }

    @Test
    void getMatchById_returnsMatch_whenFound() {
        when(matchService.getMatchById(1L)).thenReturn(Optional.of(testMatch));
        
        ResponseEntity<?> response = matchController.getById(1L);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(matchService).getMatchById(1L);
    }

    @Test
    void getMatchById_returnsNotFound_whenMatchNotExist() {
        when(matchService.getMatchById(999L)).thenReturn(Optional.empty());
        
        ResponseEntity<?> response = matchController.getById(999L);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void getLiveMatches_returnsLiveMatches() {
        Match liveMatch = testMatch.toBuilder().live(true).status(Match.Status.LIVE).build();
        when(matchService.getLiveMatches()).thenReturn(List.of(liveMatch));
        
        ResponseEntity<?> response = matchController.live();
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(matchService).getLiveMatches();
    }

    @Test
    void deleteMatch_deletesMatch_whenExists() {
        when(matchService.getMatchById(1L)).thenReturn(Optional.of(testMatch));
        
        ResponseEntity<?> response = matchController.delete(1L);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(matchService).deleteMatch(1L);
    }

    @Test
    void deleteMatch_returnsNotFound_whenMatchNotExist() {
        when(matchService.getMatchById(999L)).thenReturn(Optional.empty());
        
        ResponseEntity<?> response = matchController.delete(999L);
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(matchService, never()).deleteMatch(anyLong());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createMatch_returnsCreatedMatch() {
        // Arrange
        MatchRequestDTO dto = new MatchRequestDTO();
        dto.setHomeTeam("Team C");
        dto.setAwayTeam("Team D");
        dto.setMatchTime(LocalDateTime.now().plusDays(2));
        dto.setLeague("La Liga");
        dto.setOddsHome(1.9);
        dto.setOddsDraw(3.4);
        dto.setOddsAway(4.1);
        
        when(matchService.createMatch(any(Match.class))).thenReturn(testMatch);
        
        // Act
        ResponseEntity<?> response = matchController.create(dto);
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("/api/matches/1"));
        verify(matchValidator).validateMatch(any(Match.class));
        verify(matchService).createMatch(any(Match.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createMatch_returnsBadRequest_whenValidationFails() {
        // Arrange
        MatchRequestDTO dto = new MatchRequestDTO();
        when(matchService.createMatch(any(Match.class)))
            .thenThrow(new ValidationException("Invalid match data"));
        
        // Act
        ResponseEntity<?> response = matchController.create(dto);
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(((ErrorResponse) response.getBody()).getMessage()).contains("Invalid match data");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createMatch_returnsInternalServerError_whenExceptionOccurs() {
        // Arrange
        MatchRequestDTO dto = new MatchRequestDTO();
        when(matchService.createMatch(any(Match.class)))
            .thenThrow(new RuntimeException("Database error"));
        
        // Act
        ResponseEntity<?> response = matchController.create(dto);
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(((ErrorResponse) response.getBody()).getMessage()).contains("Failed to create match");
    }

    @Test
    void getAllMatches_returnsMatches() {
        // Arrange
        when(matchService.getAllMatches()).thenReturn(List.of(testMatch));
        
        // Act
        ResponseEntity<?> response = matchController.all();
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((List<?>) response.getBody()).hasSize(1);
    }

    @Test
    void getAllMatches_returnsInternalServerError_whenExceptionOccurs() {
        // Arrange
        when(matchService.getAllMatches()).thenThrow(new RuntimeException("Database error"));
        
        // Act
        ResponseEntity<?> response = matchController.all();
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(((ErrorResponse) response.getBody()).getMessage()).contains("Failed to retrieve matches");
    }

    @Test
    void getMatchById_returnsInternalServerError_whenExceptionOccurs() {
        // Arrange
        when(matchService.getMatchById(anyLong())).thenThrow(new RuntimeException("Database error"));
        
        // Act
        ResponseEntity<?> response = matchController.getById(1L);
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(((ErrorResponse) response.getBody()).getMessage()).contains("Failed to retrieve match");
    }

    @Test
    void getLiveMatches_returnsInternalServerError_whenExceptionOccurs() {
        // Arrange
        when(matchService.getLiveMatches()).thenThrow(new RuntimeException("Database error"));
        
        // Act
        ResponseEntity<?> response = matchController.live();
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(((ErrorResponse) response.getBody()).getMessage()).contains("Failed to retrieve live matches");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateMatch_returnsUpdatedMatch() {
        // Arrange
        MatchRequestDTO dto = new MatchRequestDTO();
        dto.setHomeTeam("Updated Team A");
        when(matchService.updateMatch(any(Match.class))).thenReturn(testMatch);
        when(matchService.getMatchById(1L)).thenReturn(Optional.of(testMatch));
        
        // Act
        ResponseEntity<?> response = matchController.update(1L, dto);
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(((MatchResponseDTO) response.getBody()).getHomeTeam()).isEqualTo("Team A");
        verify(matchValidator).validateMatchUpdate(any(Match.class), any(Match.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateMatch_returnsNotFound_whenMatchNotExist() {
        // Arrange
        MatchRequestDTO dto = new MatchRequestDTO();
        when(matchService.getMatchById(999L)).thenReturn(Optional.empty());
        
        // Act
        ResponseEntity<?> response = matchController.update(999L, dto);
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateMatch_returnsBadRequest_whenValidationFails() {
        // Arrange
        MatchRequestDTO dto = new MatchRequestDTO();
        when(matchService.getMatchById(1L)).thenReturn(Optional.of(testMatch));
        doThrow(new ValidationException("Invalid update"))
            .when(matchValidator).validateMatchUpdate(any(Match.class), any(Match.class));
        
        // Act
        ResponseEntity<?> response = matchController.update(1L, dto);
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(((ErrorResponse) response.getBody()).getMessage()).isEqualTo("Invalid update");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateMatch_returnsInternalServerError_whenExceptionOccurs() {
        // Arrange
        MatchRequestDTO dto = new MatchRequestDTO();
        when(matchService.getMatchById(1L)).thenReturn(Optional.of(testMatch));
        when(matchService.updateMatch(any(Match.class))).thenThrow(new RuntimeException("Database error"));
        
        // Act
        ResponseEntity<?> response = matchController.update(1L, dto);
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(((ErrorResponse) response.getBody()).getMessage()).contains("Failed to update match");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteMatch_returnsInternalServerError_whenExceptionOccurs() {
        // Arrange
        when(matchService.getMatchById(1L)).thenReturn(Optional.of(testMatch));
        doThrow(new RuntimeException("Database error")).when(matchService).deleteMatch(1L);
        
        // Act
        ResponseEntity<?> response = matchController.delete(1L);
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(((ErrorResponse) response.getBody()).getMessage()).contains("Failed to delete match");
    }
}