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
        MatchResponseDTO matchDTO = new MatchResponseDTO(1L, "Barcelona", "Real Madrid", 2, 1, LocalDateTime.now(), true, null, "La Liga", 1.5, 3.2, 4.8);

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
        MatchResponseDTO matchDTO = new MatchResponseDTO();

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
        MatchResponseDTO matchDTO = MatchResponseDTO.builder()
                .id(3L)
                .homeTeam("Bayern Munich")
                .awayTeam("Borussia Dortmund")
                .homeScore(4)
                .awayScore(2)
                .matchTime(matchTime)
                .live(true)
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
        MatchResponseDTO matchDTO = new MatchResponseDTO();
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
        MatchResponseDTO matchDTO1 = new MatchResponseDTO(1L, "Barcelona", "Real Madrid", 2, 1, matchTime, true, null, "La Liga", 1.5, 3.2, 4.8);
        MatchResponseDTO matchDTO2 = new MatchResponseDTO(1L, "Barcelona", "Real Madrid", 2, 1, matchTime, true, null, "La Liga", 1.5, 3.2, 4.8);
        MatchResponseDTO matchDTO3 = new MatchResponseDTO(2L, "Liverpool", "Manchester City", 3, 2, matchTime.plusDays(1), false, null, "Premier League", 2.1, 3.4, 3.8);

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
        MatchResponseDTO matchDTO = new MatchResponseDTO(1L, "Barcelona", "Real Madrid", 2, 1, matchTime, true, null, "La Liga", 1.5, 3.2, 4.8);

        // Assert
        String expectedString = "MatchResponseDTO(id=1, homeTeam=Barcelona, awayTeam=Real Madrid, homeScore=2, awayScore=1, matchTime="
                + matchTime + ", live=true, imageUrl=null, league=La Liga, oddsHome=1.5, oddsDraw=3.2, oddsAway=4.8)";
        assertEquals(expectedString, matchDTO.toString());
    }
}