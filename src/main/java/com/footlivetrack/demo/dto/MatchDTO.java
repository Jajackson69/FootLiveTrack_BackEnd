package com.footlivetrack.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MatchDTO {

    private long id;
    private String homeTeam;
    private String awayTeam;
    private int homeScore;
    private int awayScore;
    private LocalDateTime matchTime;
    private boolean isLive;

    private String imageUrl;
    private String league;

    private double oddsHome;
    private double oddsDraw;
    private double oddsAway;
}
