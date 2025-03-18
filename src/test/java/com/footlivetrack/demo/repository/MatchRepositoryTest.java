package com.footlivetrack.demo.repository;

import com.footlivetrack.demo.model.Match;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MatchRepositoryTest {

    private MatchRepository matchRepository;

    private Match match;

    @BeforeEach
    void setUp() {
        matchRepository = new MatchRepository();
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
    void testAddMatch() {
        matchRepository.addMatch(match);

        Optional<Match> result = matchRepository.getMatchById(1L);

        assertTrue(result.isPresent());
        assertEquals("Team A", result.get().getHomeTeam());
    }

    @Test
    void testGetMatchById() {
        matchRepository.addMatch(match);

        Optional<Match> result = matchRepository.getMatchById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void testDeleteMatch() {
        matchRepository.addMatch(match);
        boolean result = matchRepository.deleteMatch(1L);

        assertTrue(result);
        Optional<Match> deletedMatch = matchRepository.getMatchById(1L);
        assertFalse(deletedMatch.isPresent());
    }
}
