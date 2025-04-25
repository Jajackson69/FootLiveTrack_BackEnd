package com.footlivetrack.demo.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.With;
import java.time.LocalDateTime;

@Getter
@Builder(toBuilder = true)
public class Match {
    private final Long id;
    private final String homeTeam;
    private final String awayTeam;
    private final int homeScore;
    private final int awayScore;
    private final LocalDateTime matchTime;
    private final boolean live;
    private final String imageUrl;
    private final String league;
    private final double oddsHome;
    private final double oddsDraw;
    private final double oddsAway;

    public Match start() {
        return this.toBuilder().live(true).build();
    }

    public Match withScore(int newHomeScore, int newAwayScore) {
        return this.toBuilder()
                .homeScore(newHomeScore)
                .awayScore(newAwayScore)
                .build();
    }
}