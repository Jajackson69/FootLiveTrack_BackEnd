package com.footlivetrack.demo.repository;

import com.footlivetrack.demo.entity.Match;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

public class MatchRepositoryTest {

    private MatchRepository matchRepository;
    private Match match1;
    private Match match2;
    private Match match3;

    @BeforeEach
    public void setUp() {
        matchRepository = new MatchRepository();

        // Create test matches
        LocalDateTime now = LocalDateTime.now();
        match1 = new Match(0, "Barcelona", "Real Madrid", 2, 1, now, true);
        match2 = new Match(0, "Liverpool", "Manchester United", 0, 0, now.plusDays(1), false);
        match3 = new Match(0, "Bayern Munich", "Borussia Dortmund", 3, 2, now.plusDays(2), true);

        // Add matches to repository
        matchRepository.addMatch(match1);
        matchRepository.addMatch(match2);
        matchRepository.addMatch(match3);
    }

    @Test
    public void testAddMatch() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        Match newMatch = new Match(0, "Juventus", "Inter", 1, 1, now, false);

        // Act
        matchRepository.addMatch(newMatch);
        List<Match> matches = matchRepository.getAllMatches();

        // Assert
        assertEquals(4, matches.size());
        assertTrue(matches.contains(newMatch));
        assertEquals(4, newMatch.getId()); // Should be assigned ID 4
    }

    @Test
    public void testGetAllMatches() {
        // Act
        List<Match> matches = matchRepository.getAllMatches();

        // Assert
        assertEquals(3, matches.size());
        assertTrue(matches.contains(match1));
        assertTrue(matches.contains(match2));
        assertTrue(matches.contains(match3));
    }

    @Test
    public void testGetMatchById_ExistingMatch() {
        // Act
        Optional<Match> result1 = matchRepository.getMatchById(1);
        Optional<Match> result2 = matchRepository.getMatchById(2);
        Optional<Match> result3 = matchRepository.getMatchById(3);

        // Assert
        assertTrue(result1.isPresent());
        assertEquals(match1, result1.get());

        assertTrue(result2.isPresent());
        assertEquals(match2, result2.get());

        assertTrue(result3.isPresent());
        assertEquals(match3, result3.get());
    }

    @Test
    public void testGetMatchById_NonexistentMatch() {
        // Act
        Optional<Match> result = matchRepository.getMatchById(999);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetLiveMatches() {
        // Act
        List<Match> liveMatches = matchRepository.getLiveMatches();

        // Assert
        assertEquals(2, liveMatches.size());
        assertTrue(liveMatches.contains(match1));
        assertTrue(liveMatches.contains(match3));
        assertFalse(liveMatches.contains(match2));
    }

    @Test
    public void testDeleteMatch_ExistingMatch() {
        // Act
        boolean result = matchRepository.deleteMatch(2);
        List<Match> remainingMatches = matchRepository.getAllMatches();

        // Assert
        assertTrue(result);
        assertEquals(2, remainingMatches.size());
        assertTrue(remainingMatches.contains(match1));
        assertTrue(remainingMatches.contains(match3));
        assertFalse(remainingMatches.contains(match2));
    }

    @Test
    public void testDeleteMatch_NonexistentMatch() {
        // Act
        boolean result = matchRepository.deleteMatch(999);
        List<Match> remainingMatches = matchRepository.getAllMatches();

        // Assert
        assertFalse(result);
        assertEquals(3, remainingMatches.size());
    }

    @Test
    public void testIdAssignment() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        Match match4 = new Match(0, "PSG", "Lyon", 2, 0, now, false);
        Match match5 = new Match(0, "AC Milan", "Juventus", 1, 2, now, true);

        // Act
        matchRepository.addMatch(match4);
        matchRepository.addMatch(match5);

        // Assert
        assertEquals(4, match4.getId());
        assertEquals(5, match5.getId());
    }
}