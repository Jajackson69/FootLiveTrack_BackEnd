package com.footlivetrack.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.footlivetrack.demo.configuration.CustomUserDetails;
import com.footlivetrack.demo.dto.BetResponse;
import com.footlivetrack.demo.dto.PlaceBetRequest;
import com.footlivetrack.demo.entity.Bet;
import com.footlivetrack.demo.entity.MatchEntity;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.repository.interfaces.MatchRepository;
import com.footlivetrack.demo.repository.interfaces.UserRepository;
import com.footlivetrack.demo.exception.InsufficientBalanceException;
import com.footlivetrack.demo.service.BetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BetController.class)
@ActiveProfiles("test")
@Import(BetControllerTest.TestConfig.class)
class BetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BetService betService;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MatchRepository matchRepository;

    @TestConfiguration
    static class TestConfig {
        @Bean
        public BetService betService() {
            return mock(BetService.class);
        }
        
        @Bean
        public UserRepository userRepository() {
            return mock(UserRepository.class);
        }
        
        @Bean
        public MatchRepository matchRepository() {
            return mock(MatchRepository.class);
        }
    }

    @Autowired
    private ObjectMapper objectMapper;

    private UserEntity testUser;
    private MatchEntity testMatch;
    private Bet testBet;

    @BeforeEach
    void setUp() {
        // Reset mocks
        reset(betService, userRepository, matchRepository);
        
        testUser = new UserEntity();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setBalance(1000.0);

        testMatch = new MatchEntity();
        testMatch.setId(1L);
        testMatch.setHomeTeam("Team A");
        testMatch.setAwayTeam("Team B");
        testMatch.setMatchTime(LocalDateTime.now().plusDays(1));

        testBet = new Bet();
        testBet.setId(1L);
        testBet.setUser(testUser);
        testBet.setMatch(testMatch);
        testBet.setAmount(100.0);
        testBet.setOdds(2.0);
        testBet.setPotentialWinnings(200.0);
        testBet.setStatus(Bet.BetStatus.PENDING);
        testBet.setPlacedAt(LocalDateTime.now());

        // Setup security context
        CustomUserDetails userDetails = new CustomUserDetails(testUser);
        Authentication auth = new UsernamePasswordAuthenticationToken(
            userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);

        // Mock repository responses
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(matchRepository.findById(1L)).thenReturn(Optional.of(testMatch));
    }

    @Test
    void placeBet_Success() throws Exception {
        // Given
        PlaceBetRequest request = new PlaceBetRequest();
        request.setMatchId(1L);
        request.setAmount(100.0);
        request.setOdds(2.0);
        request.setBetType(Bet.BetType.HOME_WIN);

        when(betService.placeBet(anyLong(), any(PlaceBetRequest.class)))
            .thenAnswer(invocation -> {
                PlaceBetRequest req = invocation.getArgument(1);
                return BetResponse.builder()
                    .id(1L)
                    .matchId(req.getMatchId())
                    .matchName("Team A vs Team B")
                    .amount(req.getAmount())
                    .odds(req.getOdds())
                    .potentialWinnings(req.getAmount() * req.getOdds())
                    .betType(req.getBetType())
                    .status(Bet.BetStatus.PENDING)
                    .placedAt(LocalDateTime.now())
                    .build();
            });

        // When & Then
        mockMvc.perform(post("/api/bets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.matchId").value(1))
                .andExpect(jsonPath("$.amount").value(100.0))
                .andExpect(jsonPath("$.odds").value(2.0))
                .andExpect(jsonPath("$.potentialWinnings").value(200.0))
                .andExpect(jsonPath("$.betType").value("HOME_WIN"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void placeBet_InsufficientBalance() throws Exception {
        // Given
        PlaceBetRequest request = new PlaceBetRequest();
        request.setMatchId(1L);
        request.setAmount(2000.0); // More than user's balance
        request.setOdds(2.0);
        request.setBetType(Bet.BetType.HOME_WIN);

        when(betService.placeBet(anyLong(), any(PlaceBetRequest.class)))
            .thenThrow(new InsufficientBalanceException("Insufficient balance to place this bet"));

        // When & Then
        mockMvc.perform(post("/api/bets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Insufficient balance to place this bet"));
    }
}
