// src/test/java/com/footlivetrack/demo/controller/MatchControllerTest.java
package com.footlivetrack.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.dto.MatchRequestDTO;
import com.footlivetrack.demo.service.interfaces.MatchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import com.footlivetrack.demo.configuration.SecurityConfig;
import com.footlivetrack.demo.validation.MatchValidator;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MatchController.class)
@AutoConfigureMockMvc(addFilters = false)
class MatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MatchService matchService;
    
    @MockitoBean
    private MatchValidator matchValidator;
    
    @MockitoBean
    private SecurityConfig securityConfig;
    
    @MockitoBean
    private JavaMailSender mailSender;

    private Match sampleMatch;
    private final MatchRequestDTO sampleRequestDto;

    public MatchControllerTest() {
        sampleMatch = Match.builder()
                .id(1L)
                .homeTeam("Team A")
                .awayTeam("Team B")
                .homeScore(0)
                .awayScore(0)
                .matchTime(LocalDateTime.of(2025, 5, 6, 20, 0))
                .live(false)
                .imageUrl("http://example.com/image.png")
                .league("Premier League")
                .oddsHome(1.5)
                .oddsDraw(3.2)
                .oddsAway(2.8)
                .build();
        this.sampleRequestDto = MatchRequestDTO.builder()
                .homeTeam(sampleMatch.getHomeTeam())
                .awayTeam(sampleMatch.getAwayTeam())
                .matchTime(sampleMatch.getMatchTime())
                .imageUrl(sampleMatch.getImageUrl())
                .league(sampleMatch.getLeague())
                .oddsHome(sampleMatch.getOddsHome())
                .oddsDraw(sampleMatch.getOddsDraw())
                .oddsAway(sampleMatch.getOddsAway())
                .build();
    }

    @Test
    void create_ShouldReturnCreatedWithLocationHeaderAndBody() throws Exception {
        when(matchService.createMatch(any(Match.class))).thenReturn(sampleMatch);

        ResultActions result = mockMvc.perform(post("/api/matches")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleRequestDto)));

        result.andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/matches/1"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.homeTeam").value("Team A"));
    }

    @Test
    void getAll_ShouldReturnListOfMatches() throws Exception {
        List<Match> matches = Arrays.asList(sampleMatch);
        when(matchService.getAllMatches()).thenReturn(matches);

        mockMvc.perform(get("/api/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].homeTeam").value("Team A"));
    }

    @Test
    void getById_Found_ShouldReturnMatch() throws Exception {
        when(matchService.getMatchById(1L)).thenReturn(Optional.of(sampleMatch));

        mockMvc.perform(get("/api/matches/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.awayTeam").value("Team B"));
    }

    @Test
    void getById_NotFound_ShouldReturn404() throws Exception {
        when(matchService.getMatchById(2L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/matches/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getLive_ShouldReturnLiveMatches() throws Exception {
        Match liveMatch = sampleMatch.start();
        when(matchService.getLiveMatches()).thenReturn(List.of(liveMatch));

        mockMvc.perform(get("/api/matches/live"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].live").value(true));
    }

    @Test
    void update_ShouldReturnUpdatedMatch() throws Exception {
        Match updatedMatch = sampleMatch.withScore(2, 1);
        when(matchService.updateMatch(any(Match.class))).thenReturn(updatedMatch);

        mockMvc.perform(put("/api/matches/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.homeScore").value(2))
                .andExpect(jsonPath("$.awayScore").value(1));
    }

    @Test
    void delete_ShouldReturnNoContent() throws Exception {
        doNothing().when(matchService).deleteMatch(1L);

        mockMvc.perform(delete("/api/matches/1"))
                .andExpect(status().isNoContent());
    }
}
