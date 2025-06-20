package com.footlivetrack.demo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchRequestDTO {
    private String homeTeam;
    private String awayTeam;
    private LocalDateTime matchTime;
    private String league;
    private double oddsHome;
    private double oddsDraw;
    private double oddsAway;
    private String totalGoalsOddsJson; // JSON string for total goals odds
    private String totalGoalsPerTeamOddsJson; // JSON string for per-team total goals odds
    private String status;
    private int currentMinute;
    private Integer homeScore;
    private Integer awayScore;
}
