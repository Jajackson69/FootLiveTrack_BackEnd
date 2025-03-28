package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.dto.MatchDTO;
import com.footlivetrack.demo.service.MatchService;
import org.junit.jupiter.api.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MatchControllerTest {

    @InjectMocks
    private MatchController matchController;

    @Mock
    private MatchService matchService;

    private MatchDTO matchDTO;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        matchDTO = MatchDTO.builder()
                .id(1L)
                .homeTeam("Team A")
                .awayTeam("Team B")
                .homeScore(2)
                .awayScore(1)
                .matchTime(LocalDateTime.now())
                .isLive(true)
                .build();
    }

    @AfterEach
    void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test
    void testCreateMatch() {
        // Arrange: Prepare MatchDTO for the test
        MatchDTO matchDTO = new MatchDTO();
        matchDTO.setHomeTeam("Team A");
        matchDTO.setAwayTeam("Team B");
        matchDTO.setHomeScore(2);
        matchDTO.setAwayScore(1);
        matchDTO.setMatchTime(LocalDateTime.now());
        matchDTO.setLive(true);

        // Mock the service method to do nothing (as it's void)
        doNothing().when(matchService).createMatch(any(MatchDTO.class));

        // Act: Call the controller method
        ResponseEntity<MatchDTO> response = matchController.createMatch(matchDTO);

        // Assert: Verify the response
        assertEquals(201, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Team A", response.getBody().getHomeTeam());

        // Verify that the service's createMatch method was called
        verify(matchService, times(1)).createMatch(any(MatchDTO.class));
    }


    @Test
    void testGetAllMatches() {
        when(matchService.getAllMatches()).thenReturn(List.of(matchDTO));

        List<MatchDTO> result = matchController.getAllMatches();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Team A", result.get(0).getHomeTeam());

        verify(matchService, times(1)).getAllMatches();
    }

    @Test
    void testGetMatchById_Found() {
        when(matchService.getMatchById(1L)).thenReturn(Optional.of(matchDTO));

        ResponseEntity<MatchDTO> response = matchController.getMatchById(1L);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Team A", response.getBody().getHomeTeam());

        verify(matchService, times(1)).getMatchById(1L);
    }

    @Test
    void testGetMatchById_NotFound() {
        when(matchService.getMatchById(2L)).thenReturn(Optional.empty());

        ResponseEntity<MatchDTO> response = matchController.getMatchById(2L);

        assertEquals(404, response.getStatusCode().value());
        assertNull(response.getBody());

        verify(matchService, times(1)).getMatchById(2L);
    }

    @Test
    void testGetLiveMatches() {
        when(matchService.getLiveMatches()).thenReturn(List.of(matchDTO));

        List<MatchDTO> result = matchController.getLiveMatches();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isLive());

        verify(matchService, times(1)).getLiveMatches();
    }

    @Test
    void testDeleteMatch_Success() {
        when(matchService.deleteMatch(1L)).thenReturn(true);

        ResponseEntity<String> response = matchController.deleteMatch(1L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Match deleted successfully.", response.getBody());

        verify(matchService, times(1)).deleteMatch(1L);
    }

    @Test
    void testDeleteMatch_NotFound() {
        when(matchService.deleteMatch(2L)).thenReturn(false);

        ResponseEntity<String> response = matchController.deleteMatch(2L);

        assertEquals(404, response.getStatusCode().value());
        assertEquals("Match not found.", response.getBody());

        verify(matchService, times(1)).deleteMatch(2L);
    }
}
