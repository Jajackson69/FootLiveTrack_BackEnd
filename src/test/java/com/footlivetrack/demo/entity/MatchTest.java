package com.footlivetrack.demo.entity;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class MatchTest {

    @Test
    public void testMatchCreation() {
        // Arrange
        LocalDateTime matchTime = LocalDateTime.now();

        // Act
        Match match = new Match(1L, "Barcelona", "Real Madrid", 2, 1, matchTime, true, null, "La Liga", 1.5, 3.2, 4.8);

        // Assert
        assertEquals(1L, match.getId());
        assertEquals("Barcelona", match.getHomeTeam());
        assertEquals("Real Madrid", match.getAwayTeam());
        assertEquals(2, match.getHomeScore());
        assertEquals(1, match.getAwayScore());
        assertEquals(matchTime, match.getMatchTime());
        assertTrue(match.isLive());
        assertNull(match.getImageUrl());
        assertEquals("La Liga", match.getLeague());
        assertEquals(1.5, match.getOddsHome());
        assertEquals(3.2, match.getOddsDraw());
        assertEquals(4.8, match.getOddsAway());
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
        assertNull(match.getImageUrl());
        assertNull(match.getLeague());
        assertEquals(0.0, match.getOddsHome());
        assertEquals(0.0, match.getOddsDraw());
        assertEquals(0.0, match.getOddsAway());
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
        match.setImageUrl("image_url");
        match.setLeague("Premier League");
        match.setOddsHome(2.1);
        match.setOddsDraw(3.5);
        match.setOddsAway(4.0);

        // Assert
        assertEquals(5L, match.getId());
        assertEquals("Liverpool", match.getHomeTeam());
        assertEquals("Manchester City", match.getAwayTeam());
        assertEquals(3, match.getHomeScore());
        assertEquals(3, match.getAwayScore());
        assertEquals(matchTime, match.getMatchTime());
        assertTrue(match.isLive());
        assertEquals("image_url", match.getImageUrl());
        assertEquals("Premier League", match.getLeague());
        assertEquals(2.1, match.getOddsHome());
        assertEquals(3.5, match.getOddsDraw());
        assertEquals(4.0, match.getOddsAway());
    }

    @Test
    public void testEqualsAndHashCode() {
        // Arrange
        LocalDateTime matchTime = LocalDateTime.now();
        Match match1 = new Match(1L, "Team A", "Team B", 1, 0, matchTime, true, null, "La Liga", 1.5, 3.2, 4.8);
        Match match2 = new Match(1L, "Team A", "Team B", 1, 0, matchTime, true, null, "La Liga", 1.5, 3.2, 4.8);
        Match match3 = new Match(2L, "Team C", "Team D", 2, 2, matchTime, false, null, "Premier League", 2.1, 3.4, 3.8);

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
        Match match = new Match(1L, "Team A", "Team B", 1, 0, matchTime, true, null, "La Liga", 1.5, 3.2, 4.8);

        // Act
        String toString = match.toString();

        // Assert
        assertTrue(toString.contains("id=1"));
        assertTrue(toString.contains("homeTeam=Team A"));
        assertTrue(toString.contains("awayTeam=Team B"));
        assertTrue(toString.contains("homeScore=1"));
        assertTrue(toString.contains("awayScore=0"));
        assertTrue(toString.contains("isLive=true"));
        assertTrue(toString.contains("league=La Liga"));
        assertTrue(toString.contains("oddsHome=1.5"));
        assertTrue(toString.contains("oddsDraw=3.2"));
        assertTrue(toString.contains("oddsAway=4.8"));
    }
}
