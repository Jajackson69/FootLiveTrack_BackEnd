package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.domain.Match;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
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

}