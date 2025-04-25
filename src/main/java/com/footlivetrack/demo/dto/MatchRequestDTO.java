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
    private String imageUrl;
    private String league;
    private double oddsHome;
    private double oddsDraw;
    private double oddsAway;
}
