package com.footlivetrack.demo.dto;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class MatchDTOTest {

    @Test
    public void testMatchDTOCreation() {
        // Arrange
        LocalDateTime matchTime = LocalDateTime.now();

        // Act
        MatchDTO matchDTO = new MatchDTO(1L, "Barcelona", "Real Madrid", 2, 1, matchTime, true);

        // Assert
        assertEquals(1L, matchDTO.getId());
        assertEquals("Barcelona", matchDTO.getHomeTeam());
        assertEquals("Real Madrid", matchDTO.getAwayTeam());
        assertEquals(2, matchDTO.getHomeScore());
        assertEquals(1, matchDTO.getAwayScore());
        assertEquals(matchTime, matchDTO.getMatchTime());
        assertTrue(matchDTO.isLive());
    }

    @Test
    public void testNoArgsConstructor() {
        // Act
        MatchDTO matchDTO = new MatchDTO();

        // Assert
        assertEquals(0L, matchDTO.getId());
        assertNull(matchDTO.getHomeTeam());
        assertNull(matchDTO.getAwayTeam());
        assertEquals(0, matchDTO.getHomeScore());
        assertEquals(0, matchDTO.getAwayScore());
        assertNull(matchDTO.getMatchTime());
        assertFalse(matchDTO.isLive());
    }

    @Test
    public void testBuilder() {
        // Arrange
        LocalDateTime matchTime = LocalDateTime.now();

        // Act
        MatchDTO matchDTO = MatchDTO.builder()
                .id(3L)
                .homeTeam("Bayern Munich")
                .awayTeam("Borussia Dortmund")
                .homeScore(4)
                .awayScore(2)
                .matchTime(matchTime)
                .isLive(true)
                .build();

        // Assert
        assertEquals(3L, matchDTO.getId());
        assertEquals("Bayern Munich", matchDTO.getHomeTeam());
        assertEquals("Borussia Dortmund", matchDTO.getAwayTeam());
        assertEquals(4, matchDTO.getHomeScore());
        assertEquals(2, matchDTO.getAwayScore());
        assertEquals(matchTime, matchDTO.getMatchTime());
        assertTrue(matchDTO.isLive());
    }

    @Test
    public void testSetters() {
        // Arrange
        MatchDTO matchDTO = new MatchDTO();
        LocalDateTime matchTime = LocalDateTime.now();

        // Act
        matchDTO.setId(5L);
        matchDTO.setHomeTeam("PSG");
        matchDTO.setAwayTeam("Marseille");
        matchDTO.setHomeScore(3);
        matchDTO.setAwayScore(1);
        matchDTO.setMatchTime(matchTime);
        matchDTO.setLive(true);

        // Assert
        assertEquals(5L, matchDTO.getId());
        assertEquals("PSG", matchDTO.getHomeTeam());
        assertEquals("Marseille", matchDTO.getAwayTeam());
        assertEquals(3, matchDTO.getHomeScore());
        assertEquals(1, matchDTO.getAwayScore());
        assertEquals(matchTime, matchDTO.getMatchTime());
        assertTrue(matchDTO.isLive());
    }

    @Test
    public void testEqualsAndHashCode() {
        // Arrange
        LocalDateTime matchTime = LocalDateTime.now();
        MatchDTO matchDTO1 = new MatchDTO(1L, "Team A", "Team B", 1, 0, matchTime, true);
        MatchDTO matchDTO2 = new MatchDTO(1L, "Team A", "Team B", 1, 0, matchTime, true);
        MatchDTO matchDTO3 = new MatchDTO(2L, "Team C", "Team D", 2, 2, matchTime, false);

        // Assert
        assertEquals(matchDTO1, matchDTO2);
        assertEquals(matchDTO1.hashCode(), matchDTO2.hashCode());
        assertNotEquals(matchDTO1, matchDTO3);
        assertNotEquals(matchDTO1.hashCode(), matchDTO3.hashCode());
    }

    @Test
    public void testToString() {
        // Arrange
        LocalDateTime matchTime = LocalDateTime.now();
        MatchDTO matchDTO = new MatchDTO(1L, "Team A", "Team B", 1, 0, matchTime, true);

        // Act
        String toString = matchDTO.toString();

        // Assert
        assertTrue(toString.contains("id=1"));
        assertTrue(toString.contains("homeTeam=Team A"));
        assertTrue(toString.contains("awayTeam=Team B"));
        assertTrue(toString.contains("homeScore=1"));
        assertTrue(toString.contains("awayScore=0"));
        assertTrue(toString.contains("isLive=true"));
    }
}