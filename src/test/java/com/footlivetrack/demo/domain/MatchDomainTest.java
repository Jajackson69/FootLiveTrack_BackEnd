package com.footlivetrack.demo.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class MatchDomainTest {

    @Test
    void start_setsLiveTrue_and_immutable() {
        Match original = Match.builder()
                .id(1L)
                .homeTeam("A")
                .awayTeam("B")
                .homeScore(0)
                .awayScore(0)
                .matchTime(LocalDateTime.now())
                .live(false)
                .imageUrl(null)
                .league("L1")
                .oddsHome(1.0)
                .oddsDraw(2.0)
                .oddsAway(3.0)
                .build();

        Match started = original.start();

        assertTrue(started.isLive(), "started match should be live");
        assertFalse(original.isLive(), "original match should remain not live");
        assertNotSame(original, started, "start() should return a new instance");
    }

    @Test
    void withScore_updatesScores_and_immutable() {
        Match original = Match.builder()
                .id(2L)
                .homeTeam("X")
                .awayTeam("Y")
                .homeScore(1)
                .awayScore(1)
                .matchTime(LocalDateTime.now())
                .live(true)
                .imageUrl(null)
                .league("L2")
                .oddsHome(1.5)
                .oddsDraw(2.5)
                .oddsAway(3.5)
                .build();

        Match updated = original.withScore(3, 4);

        assertEquals(3, updated.getHomeScore());
        assertEquals(4, updated.getAwayScore());
        // original unchanged
        assertEquals(1, original.getHomeScore());
        assertEquals(1, original.getAwayScore());
        assertNotSame(original, updated, "withScore() should return a new instance");
    }
}

