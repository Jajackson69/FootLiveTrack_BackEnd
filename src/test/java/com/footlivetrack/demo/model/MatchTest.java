package com.footlivetrack.demo.model;

import com.footlivetrack.demo.entity.Match;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class MatchTest {

    @Test
    public void testMatchCreation() {
        // Arrange
        LocalDateTime matchTime = LocalDateTime.now();

        // Act
        Match match = new Match(1L, "Barcelona", "Real Madrid", 2, 1, matchTime, true);

        // Assert
        assertEquals(1L, match.getId());
        assertEquals("Barcelona", match.getHomeTeam());
        assertEquals("Real Madrid", match.getAwayTeam());
        assertEquals(2, match.getHomeScore());
        assertEquals(1, match.getAwayScore());
        assertEquals(matchTime, match.getMatchTime());
        assertTrue(match.isLive());
    }

    @Test
    public void testNoArgsConstructor() {
        // Act
        Match match = new Match();

        // Assert
        assertEquals(0L, match.getId());
        assertNull(match.getHomeTeam());
        assertNull(match.getAwayTeam());
        assertEquals(0, match.getHomeScore());
        assertEquals(0, match.getAwayScore());
        assertNull(match.getMatchTime());
        assertFalse(match.isLive());
    }

    @Test
    public void testSetters() {
        // Arrange
        Match match = new Match();
        LocalDateTime matchTime = LocalDateTime.now();

        // Act
        match.setId(5L);
        match.setHomeTeam("Liverpool");
        match.setAwayTeam("Manchester City");
        match.setHomeScore(3);
        match.setAwayScore(3);
        match.setMatchTime(matchTime);
        match.setLive(true);

        // Assert
        assertEquals(5L, match.getId());
        assertEquals("Liverpool", match.getHomeTeam());
        assertEquals("Manchester City", match.getAwayTeam());
        assertEquals(3, match.getHomeScore());
        assertEquals(3, match.getAwayScore());
        assertEquals(matchTime, match.getMatchTime());
        assertTrue(match.isLive());
    }

    @Test
    public void testEqualsAndHashCode() {
        // Arrange
        LocalDateTime matchTime = LocalDateTime.now();
        Match match1 = new Match(1L, "Team A", "Team B", 1, 0, matchTime, true);
        Match match2 = new Match(1L, "Team A", "Team B", 1, 0, matchTime, true);
        Match match3 = new Match(2L, "Team C", "Team D", 2, 2, matchTime, false);

        // Assert
        assertEquals(match1, match2);
        assertEquals(match1.hashCode(), match2.hashCode());
        assertNotEquals(match1, match3);
        assertNotEquals(match1.hashCode(), match3.hashCode());
    }

    @Test
    public void testToString() {
        // Arrange
        LocalDateTime matchTime = LocalDateTime.now();
        Match match = new Match(1L, "Team A", "Team B", 1, 0, matchTime, true);

        // Act
        String toString = match.toString();

        // Assert
        assertTrue(toString.contains("id=1"));
        assertTrue(toString.contains("homeTeam=Team A"));
        assertTrue(toString.contains("awayTeam=Team B"));
        assertTrue(toString.contains("homeScore=1"));
        assertTrue(toString.contains("awayScore=0"));
        assertTrue(toString.contains("isLive=true"));
    }
}