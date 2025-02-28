package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.model.Match;
import com.footlivetrack.demo.service.MatchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MatchControllerTest {

    @InjectMocks
    private MatchController matchController;

    @Mock
    private MatchService matchService;

    private MockMvc mockMvc;
    private Match match;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        match = new Match();
        match.setId(1L);
        match.setHomeTeam("Team A");
        match.setAwayTeam("Team B");
        match.setHomeScore(2);
        match.setAwayScore(1);
        match.setMatchTime(LocalDateTime.parse("2023-02-25T15:00:00"));
        match.setLive(true);

        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();

        mockMvc = MockMvcBuilders.standaloneSetup(matchController).build();
    }

    @Test
    void testGetAllMatches() throws Exception {
        List<Match> matches = Arrays.asList(match);
        when(matchService.getAllMatches()).thenReturn(matches);

        mockMvc.perform(get("/api/matches"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].homeTeam").value("Team A"))
                .andExpect(jsonPath("$[0].awayTeam").value("Team B"));
    }

    @Test
    void testGetMatchById() throws Exception {
        when(matchService.getMatchById(1L)).thenReturn(match);

        mockMvc.perform(get("/api/matches/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.homeTeam").value("Team A"))
                .andExpect(jsonPath("$.awayTeam").value("Team B"));
    }

    @Test
    void testCreateMatch() throws Exception {
        when(matchService.createMatch(any(Match.class))).thenReturn(match);

        mockMvc.perform(post("/api/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(match)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.homeTeam").value("Team A"))
                .andExpect(jsonPath("$.awayTeam").value("Team B"));
    }

    @Test
    void testUpdateMatch() throws Exception {
        when(matchService.updateMatch(eq(1L), any(Match.class))).thenReturn(match);

        mockMvc.perform(put("/api/matches/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(match)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.homeTeam").value("Team A"))
                .andExpect(jsonPath("$.awayTeam").value("Team B"));
    }

    @Test
    void testDeleteMatch() throws Exception {
        doNothing().when(matchService).deleteMatch(1L);

        mockMvc.perform(delete("/api/matches/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testGetLiveMatches() throws Exception {
        List<Match> liveMatches = Arrays.asList(match);
        when(matchService.getLiveMatches()).thenReturn(liveMatches);

        mockMvc.perform(get("/api/matches/live"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].homeTeam").value("Team A"))
                .andExpect(jsonPath("$[0].awayTeam").value("Team B"));
    }
}
