package com.footlivetrack.demo.service;

import com.footlivetrack.demo.model.Match;
import com.footlivetrack.demo.repository.MatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class MatchServiceImplTest {

    @Mock
    private MatchRepository matchRepository;

    @InjectMocks
    private MatchServiceImpl matchService;

    private Match testMatch1, testMatch2, testMatch3, testMatch4, testMatch5;

    // Logger instance for logging
    private static final Logger logger = LoggerFactory.getLogger(MatchServiceImplTest.class);

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Creating 5 test matches with different teams and scores
        testMatch1 = new Match();
        testMatch1.setId(1L);
        testMatch1.setHomeTeam("Barcelona");
        testMatch1.setAwayTeam("Real Madrid");
        testMatch1.setHomeScore(2);
        testMatch1.setAwayScore(1);
        testMatch1.setMatchTime(LocalDateTime.now());
        testMatch1.setLive(true);

        testMatch2 = new Match();
        testMatch2.setId(2L);
        testMatch2.setHomeTeam("Liverpool");
        testMatch2.setAwayTeam("Chelsea");
        testMatch2.setHomeScore(3);
        testMatch2.setAwayScore(2);
        testMatch2.setMatchTime(LocalDateTime.now());
        testMatch2.setLive(false);

        testMatch3 = new Match();
        testMatch3.setId(3L);
        testMatch3.setHomeTeam("Manchester United");
        testMatch3.setAwayTeam("Arsenal");
        testMatch3.setHomeScore(1);
        testMatch3.setAwayScore(1);
        testMatch3.setMatchTime(LocalDateTime.now());
        testMatch3.setLive(true);

        testMatch4 = new Match();
        testMatch4.setId(4L);
        testMatch4.setHomeTeam("Juventus");
        testMatch4.setAwayTeam("AC Milan");
        testMatch4.setHomeScore(2);
        testMatch4.setAwayScore(2);
        testMatch4.setMatchTime(LocalDateTime.now());
        testMatch4.setLive(false);

        testMatch5 = new Match();
        testMatch5.setId(5L);
        testMatch5.setHomeTeam("PSG");
        testMatch5.setAwayTeam("Bayern Munich");
        testMatch5.setHomeScore(1);
        testMatch5.setAwayScore(3);
        testMatch5.setMatchTime(LocalDateTime.now());
        testMatch5.setLive(true);
    }

    @Test
    void getAllMatches_ShouldReturnAllMatches() {
        List<Match> matches = Arrays.asList(testMatch1, testMatch2, testMatch3, testMatch4, testMatch5);
        when(matchRepository.findAll()).thenReturn(matches);

        List<Match> result = matchService.getAllMatches();

        // Log match details in the desired format
        logger.info("Executing getAllMatches test...");
        logger.info("Number of Matches: {}", result.size());
        for (int i = 0; i < result.size(); i++) {
            Match match = result.get(i);
            logger.info("Match {}: {} vs {}, Home Score: {}, Away Score: {}", i + 1, match.getHomeTeam(), match.getAwayTeam(), match.getHomeScore(), match.getAwayScore());
        }
        assertEquals(5, result.size());
        verify(matchRepository, times(1)).findAll();
        logger.info("Test passed for getAllMatches.");
    }

    @Test
    void getMatchById_ShouldReturnMatch_WhenMatchExists() {
        when(matchRepository.findById(1L)).thenReturn(Optional.of(testMatch1));

        Match result = matchService.getMatchById(1L);

        // Log match details
        logger.info("Executing getMatchById test...");
        logger.info("Match Details - Home Team: {}, Away Team: {}, Home Score: {}, Away Score: {}", result.getHomeTeam(), result.getAwayTeam(), result.getHomeScore(), result.getAwayScore());
        assertNotNull(result);
        assertEquals("Barcelona", result.getHomeTeam());
        verify(matchRepository, times(1)).findById(1L);
        logger.info("Test passed for getMatchById.");
    }

    @Test

    void getMatchById_ShouldThrowException_WhenMatchDoesNotExist() {
        logger.info("Executing getMatchById_ShouldThrowException_WhenMatchDoesNotExist test...");
        when(matchRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> matchService.getMatchById(99L));

        logger.info("Test passed for getMatchById_ShouldThrowException_WhenMatchDoesNotExist.");
    }

    @Test
    void createMatch_ShouldCreateAndReturnMatch() {
        // Simulate saving the match
        Match newMatch = new Match();
        newMatch.setHomeTeam("Tottenham");
        newMatch.setAwayTeam("Everton");
        newMatch.setHomeScore(2);
        newMatch.setAwayScore(1);
        newMatch.setMatchTime(LocalDateTime.now());
        newMatch.setLive(true);

        // Mock the repository save to return the same match that was saved
        when(matchRepository.save(any(Match.class))).thenReturn(newMatch);

        // Call the createMatch method with the new match
        Match result = matchService.createMatch(newMatch);

        // Log match details for the newly created match
        logger.info("Executing createMatch test...");
        logger.info("Match Details - Home Team: {}, Away Team: {}, Home Score: {}, Away Score: {}", result.getHomeTeam(), result.getAwayTeam(), result.getHomeScore(), result.getAwayScore());

        // Verify the result and assert the correct values
        assertNotNull(result);
        assertEquals("Tottenham", result.getHomeTeam());
        assertEquals("Everton", result.getAwayTeam());
        assertEquals(2, result.getHomeScore());
        assertEquals(1, result.getAwayScore());

        // Verify that save was called once on the matchRepository
        verify(matchRepository, times(1)).save(newMatch);

        logger.info("Test passed for createMatch.");
    }

    @Test
    void getLiveMatches_ShouldReturnLiveMatches() {
        List<Match> liveMatches = Arrays.asList(testMatch1, testMatch3, testMatch5);
        when(matchRepository.findLiveMatches()).thenReturn(liveMatches);

        List<Match> result = matchService.getLiveMatches();

        logger.info("Executing getLiveMatches test...");
        logger.info("Number of Live Matches: {}", result.size());
        for (int i = 0; i < result.size(); i++) {
            Match match = result.get(i);
            logger.info("Live Match {}: {} vs {}", i + 1, match.getHomeTeam(), match.getAwayTeam());
        }

        assertEquals(3, result.size());
        verify(matchRepository, times(1)).findLiveMatches();
        logger.info("Test passed for getLiveMatches.");
    }
}
