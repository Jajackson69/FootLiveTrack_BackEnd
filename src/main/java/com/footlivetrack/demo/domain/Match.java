package com.footlivetrack.demo.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Builder(toBuilder = true)
@Setter
public class Match {
    private final Long id;
    private final String homeTeam;
    private final String awayTeam;
    private final int homeScore;
    private final int awayScore;
    private final LocalDateTime matchTime;
    private final boolean live;
    private final String league;
    private final double oddsHome;
    private final double oddsDraw;
    private final double oddsAway;
    private final String totalGoalsOddsJson; // JSON string for total goals odds
    private final String totalGoalsPerTeamOddsJson; // JSON string for per-team total goals odds
    private final Status status;
    private final int currentMinute;

    public enum Status {
        UPCOMING, LIVE, HALFTIME, FINISHED
    }

    public Match start() {
        return this.toBuilder().live(true).status(Status.LIVE).currentMinute(0).build();
    }

    public Match withScore(int newHomeScore, int newAwayScore) {
        return this.toBuilder()
                .homeScore(newHomeScore)
                .awayScore(newAwayScore)
                .build();
    }
}