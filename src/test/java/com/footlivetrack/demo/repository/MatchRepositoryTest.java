package com.footlivetrack.demo.repository;

import com.footlivetrack.demo.entity.Match;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class MatchRepositoryTest {

    @Autowired
    private MatchRepository matchRepository;

    private Match match1;
    private Match match2;
    private Match match3;

    @BeforeEach
    public void setUp() {
        // Nettoyer la base de données avant chaque test
        matchRepository.deleteAll();

        // Créer des matchs de test
        LocalDateTime now = LocalDateTime.now();
        match1 = new Match(0, "Barcelona", "Real Madrid", 2, 1, now, true, null, null, 0.0, 0.0, 0.0);
        match2 = new Match(0, "Liverpool", "Manchester United", 0, 0, now.plusDays(1), false, null, null, 0.0, 0.0, 0.0);
        match3 = new Match(0, "Bayern Munich", "Borussia Dortmund", 3, 2, now.plusDays(2), true, null, null, 0.0, 0.0, 0.0);

        // Sauvegarder les matchs
        match1 = matchRepository.save(match1);
        match2 = matchRepository.save(match2);
        match3 = matchRepository.save(match3);
    }

    @Test
    public void testSaveMatch() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        Match newMatch = new Match(0, "Juventus", "Inter", 1, 1, now, false, null, null, 0.0, 0.0, 0.0);

        // Act
        matchRepository.save(newMatch);
        List<Match> matches = matchRepository.findAll();

        // Assert
        assertEquals(4, matches.size());
        assertTrue(matches.stream().anyMatch(m ->
                m.getHomeTeam().equals("Juventus") && m.getAwayTeam().equals("Inter")));
    }

    @Test
    public void testFindAll() {
        // Act
        List<Match> matches = matchRepository.findAll();

        // Assert
        assertEquals(3, matches.size());
        assertTrue(matches.stream().anyMatch(m -> m.getId() == match1.getId()));
        assertTrue(matches.stream().anyMatch(m -> m.getId() == match2.getId()));
        assertTrue(matches.stream().anyMatch(m -> m.getId() == match3.getId()));
    }

    @Test
    public void testFindById_ExistingMatch() {
        // Act
        Optional<Match> result1 = matchRepository.findById(match1.getId());
        Optional<Match> result2 = matchRepository.findById(match2.getId());
        Optional<Match> result3 = matchRepository.findById(match3.getId());

        // Assert
        assertTrue(result1.isPresent());
        assertEquals(match1.getId(), result1.get().getId());

        assertTrue(result2.isPresent());
        assertEquals(match2.getId(), result2.get().getId());

        assertTrue(result3.isPresent());
        assertEquals(match3.getId(), result3.get().getId());
    }

    @Test
    public void testFindById_NonexistentMatch() {
        // Act
        Optional<Match> result = matchRepository.findById(999L);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testFindByIsLiveTrue() {
        // Act
        List<Match> liveMatches = matchRepository.findByIsLiveTrue();

        // Assert
        assertEquals(2, liveMatches.size());
        assertTrue(liveMatches.stream().anyMatch(m -> m.getId() == match1.getId()));
        assertTrue(liveMatches.stream().anyMatch(m -> m.getId() == match3.getId()));
        assertFalse(liveMatches.stream().anyMatch(m -> m.getId() == match2.getId()));
    }

    @Test
    public void testDeleteById_ExistingMatch() {
        // Act
        matchRepository.deleteById(match2.getId());
        List<Match> remainingMatches = matchRepository.findAll();

        // Assert
        assertEquals(2, remainingMatches.size());
        assertTrue(remainingMatches.stream().anyMatch(m -> m.getId() == match1.getId()));
        assertTrue(remainingMatches.stream().anyMatch(m -> m.getId() == match3.getId()));
        assertFalse(remainingMatches.stream().anyMatch(m -> m.getId() == match2.getId()));
    }

    @Test
    public void testDeleteById_NonexistentMatch() {
        // Act & Assert
        assertThrows(Exception.class, () -> {
            matchRepository.deleteById(999L);
        });
    }
}