package com.footlivetrack.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @Column(columnDefinition = "TEXT")
    private String totalGoalsOddsJson; // JSON string for total goals odds

    @Column(columnDefinition = "TEXT")
    private String totalGoalsPerTeamOddsJson; // JSON string for per-team total goals odds

    private String homeTeamImageUrl;
    private String awayTeamImageUrl;

    @Column(nullable = false)
    private String status; // UPCOMING, LIVE, HALFTIME, FINISHED

    @Column(nullable = false)
    private int currentMinute;
}