package com.footlivetrack.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchResponseDTO {
    private Long id;
    private String homeTeam;
    private String awayTeam;
    private int homeScore;
    private int awayScore;
    private LocalDateTime matchTime;
    private boolean live;
    private String league;
    private double oddsHome;
    private double oddsDraw;
    private double oddsAway;
    private String totalGoalsOddsJson;
    private String totalGoalsPerTeamOddsJson;
    private String status;
    private int currentMinute;
}